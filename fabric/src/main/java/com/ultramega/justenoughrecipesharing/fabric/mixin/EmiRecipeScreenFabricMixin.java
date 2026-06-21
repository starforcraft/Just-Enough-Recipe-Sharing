package com.ultramega.justenoughrecipesharing.fabric.mixin;

import com.ultramega.justenoughrecipesharing.emi.EmiRecipeScreenHooks;
import dev.emi.emi.screen.RecipeScreen;
import dev.emi.emi.screen.WidgetGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(RecipeScreen.class)
public abstract class EmiRecipeScreenFabricMixin {
    @Shadow @Final
    private List<WidgetGroup> currentPage;

    @Inject(method = "method_25394", at = @At("TAIL"), require = 1)
    private void jers$onRender(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        EmiRecipeScreenHooks.renderCommon(this.currentPage, mouseX, mouseY, new EmiRecipeScreenHooks.EmiButtonRenderer() {
            @Override
            public void drawButton(int btnX, int btnY, boolean hovered) {
                int vOffset = hovered ? 12 : 0;
                graphics.blit(EmiRecipeScreenHooks.EMI_BUTTONS, btnX, btnY, 0, vOffset, 12, 12, 256, 256);
                graphics.blit(EmiRecipeScreenHooks.SHARE_TEXTURE, btnX + 1, btnY + 1, 0, 0, 9, 9, 9, 9);
            }

            @Override
            public void drawTooltip(int mx, int my, Component text) {
                graphics.renderTooltip(
                        Minecraft.getInstance().font,
                        List.of(text),
                        java.util.Optional.empty(),
                        mx,
                        my
                );
            }
        });
    }

    @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true, require = 1)
    private void jers$onMouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (EmiRecipeScreenHooks.handleClick(this.currentPage, mouseX, mouseY, button)) {
            cir.setReturnValue(true);
        }
    }
}