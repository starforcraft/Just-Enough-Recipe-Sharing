package com.ultramega.justenoughrecipesharing.mixin;

import com.ultramega.justenoughrecipesharing.client.ClientDrawRecipeInChat;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin2 {
    @Redirect(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)I")
    )
    private int jers$drawRecipes(GuiGraphics guiGraphics, Font font,
                                 FormattedCharSequence text, int x, int textTop, int color,
                                 @Local GuiMessage.Line line) {
        ClientDrawRecipeInChat.renderRecipeForLine(line, textTop, 1.0f);
        return guiGraphics.drawString(font, text, x, textTop, color);
    }
}
