package com.ultramega.justenoughrecipesharing.mixin;

import com.ultramega.justenoughrecipesharing.JeiRecipeSharingPlugin;
import com.ultramega.justenoughrecipesharing.client.ClientChatRecipeInteraction;
import com.ultramega.justenoughrecipesharing.client.ClientRecipeShareManager;

import java.util.UUID;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Unique
    private static final float JERS_COMMAND_SUGGESTIONS_Z = 400.0F;

    @WrapOperation(method = "render",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/CommandSuggestions;render(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private void jers$renderCommandSuggestionsAboveRecipes(final CommandSuggestions suggestions,
                                                            final GuiGraphics graphics,
                                                            final int mouseX,
                                                            final int mouseY,
                                                            final Operation<Void> original) {
        // JEI widgets render at positive Z offsets (up to 300), which leaves items above the command suggestions even though they are drawn later.
        // Therefore, render the whole suggestions tab at the tooltip layer.
        // This won't be required in 26.1.2
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, JERS_COMMAND_SUGGESTIONS_Z);
        try {
            original.call(suggestions, graphics, mouseX, mouseY);
        } finally {
            graphics.pose().popPose();
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void mouseClicked(final double mouseX, final double mouseY, final int button, final CallbackInfoReturnable<Boolean> cir) {
        if (button != 0) {
            return;
        }

        final Minecraft mc = Minecraft.getInstance();

        final double localX = mouseX / mc.options.chatScale().get() - 4.0;
        final double localY = mouseY / mc.options.chatScale().get();

        final UUID recipeId = ClientChatRecipeInteraction.findRecipeAt(localX, localY);
        if (recipeId == null) {
            return;
        }
        final ClientRecipeShareManager.SharedRecipeDrawable<?> shared = ClientRecipeShareManager.get(recipeId);
        if (shared == null) {
            return;
        }

        JeiRecipeSharingPlugin.openSharedRecipe(shared);
        cir.setReturnValue(true);
    }
}
