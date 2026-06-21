package com.ultramega.justenoughrecipesharing.emi;

import com.ultramega.justenoughrecipesharing.Constants;
import com.ultramega.justenoughrecipesharing.network.ShareRecipePacket;
import com.ultramega.justenoughrecipesharing.platform.Services;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

public final class EmiRecipeScreenHooks {
    public static final ResourceLocation EMI_BUTTONS = ResourceLocation.parse("emi:textures/gui/buttons.png");
    public static final ResourceLocation SHARE_TEXTURE = Constants.modLoc("textures/gui/icons/share.png");
    public static final int BTN_SIZE = 12;
    public static final int ICON_SIZE = 9;

    private EmiRecipeScreenHooks() {
    }

    public static boolean handleClick(List<?> currentPage, double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }

        for (Object obj : currentPage) {
            try {
                if (!(obj instanceof JersWidgetGroupAccess group)) {
                    continue;
                }

                EmiRecipe recipe = group.jers$getRecipe();
                if (recipe == null) {
                    continue;
                }

                ButtonPos pos = getButtonPos(group);
                int btnX = pos.x();
                int btnY = pos.y();

                if (mouseX >= btnX && mouseX < btnX + BTN_SIZE && mouseY >= btnY && mouseY < btnY + BTN_SIZE) {
                    if (sendSharePacket(recipe)) {
                        Minecraft.getInstance().getSoundManager()
                                .play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    }
                    return true;
                }
            } catch (Exception e) {
                Constants.LOG.error("EMI share button click error", e);
            }
        }

        return false;
    }

    public static void renderCommon(List<?> currentPage, int mouseX, int mouseY, EmiButtonRenderer renderer) {
        for (Object obj : currentPage) {
            try {
                if (!(obj instanceof JersWidgetGroupAccess group)) {
                    continue;
                }

                EmiRecipe recipe = group.jers$getRecipe();
                if (recipe == null) {
                    continue;
                }

                ButtonPos pos = getButtonPos(group);
                int btnX = pos.x();
                int btnY = pos.y();

                boolean hovered = mouseX >= btnX && mouseX < btnX + BTN_SIZE
                        && mouseY >= btnY && mouseY < btnY + BTN_SIZE;

                renderer.drawButton(btnX, btnY, hovered);

                if (hovered) {
                    renderer.drawTooltip(mouseX, mouseY, Component.translatable("tooltip.justenoughrecipesharing.share"));
                }
            } catch (Exception e) {
                Constants.LOG.error("EMI share button render error", e);
            }
        }
    }

    private static boolean sendSharePacket(EmiRecipe recipe) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }

        ResourceLocation recipeId = recipe.getId();
        if (recipeId == null) {
            Constants.LOG.warn("EMI recipe has no ID, cannot share");
            player.displayClientMessage(Component.translatable("misc.justenoughrecipesharing.cannot_share_runtime"), false);
            return false;
        }

        ShareRecipePacket packet = ShareRecipePacket.encodeById(recipe.getCategory().getId(), recipeId, player);

        Services.PLATFORM.sendPacketToServer(packet);
        return true;
    }

    public static ButtonPos getButtonPos(final JersWidgetGroupAccess group) {
        Bounds defaultButton = null;
        int contentLeft = Integer.MAX_VALUE;

        for (final Widget widget : group.jers$getWidgets()) {
            final String name = widget.getClass().getName();
            final Bounds b = widget.getBounds();

            if (b == null || b.empty()) {
                continue;
            }

            if (name.equals("dev.emi.emi.widget.RecipeDefaultButtonWidget")) {
                defaultButton = b;
                continue;
            }

            if (name.equals("dev.emi.emi.widget.RecipeTreeButtonWidget") || name.equals("dev.emi.emi.widget.RecipeFillButtonWidget")) {
                continue;
            }

            if (b.x() <= -4 && b.y() <= -4
                    && b.width() >= group.jers$getWidth()
                    && b.height() >= group.jers$getHeight()) {
                continue;
            }

            contentLeft = Math.min(contentLeft, b.left());
        }

        int btnX;
        int btnY;

        if (defaultButton != null && contentLeft != Integer.MAX_VALUE) {
            btnX = group.jers$getX() + contentLeft - BTN_SIZE - 2;
            btnY = group.jers$getY() + defaultButton.y();
        } else if (defaultButton != null) {
            btnX = group.jers$getX() + defaultButton.x() - BTN_SIZE - 2;
            btnY = group.jers$getY() + defaultButton.y();
        } else {
            btnX = group.jers$getX() + group.jers$getWidth() - BTN_SIZE - 2;
            btnY = group.jers$getY() + 2;
        }

        int tries = 0;
        while (intersectsAnySlot(group, btnX, btnY) && tries++ < 8) {
            btnX += BTN_SIZE + 2;
        }

        return new ButtonPos(btnX, btnY);
    }

    private static boolean intersects(int ax, int ay, int aw, int ah, int bx, int by, int bw, int bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    private static boolean intersectsAnySlot(final JersWidgetGroupAccess group, final int btnX, final int btnY) {
        for (final Widget widget : group.jers$getWidgets()) {
            if (!(widget instanceof SlotWidget)) {
                continue;
            }

            final Bounds b = widget.getBounds();
            if (b == null || b.empty()) {
                continue;
            }

            final int slotX = group.jers$getX() + b.x();
            final int slotY = group.jers$getY() + b.y();

            if (intersects(btnX, btnY, BTN_SIZE, BTN_SIZE, slotX, slotY, b.width(), b.height())) {
                return true;
            }
        }
        return false;
    }

    public interface EmiButtonRenderer {
        void drawButton(int btnX, int btnY, boolean hovered);
        void drawTooltip(int mouseX, int mouseY, Component text);
    }
}