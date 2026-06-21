package com.ultramega.justenoughrecipesharing.neoforge;

import com.ultramega.justenoughrecipesharing.Constants;
import com.ultramega.justenoughrecipesharing.emi.EmiTooltipRenderer;
import dev.emi.emi.api.widget.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

import java.lang.reflect.Method;
import java.util.List;

public final class NeoForgeEmiTooltipRenderer implements EmiTooltipRenderer {
    private Method tooltipMethod;
    private boolean initialized;

    private void init() {
        if (initialized) return;
        initialized = true;

        try {
            tooltipMethod = GuiGraphics.class.getDeclaredMethod(
                    "renderTooltipInternal",
                    net.minecraft.client.gui.Font.class,
                    List.class,
                    int.class,
                    int.class,
                    net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner.class
            );
            tooltipMethod.setAccessible(true);
            Constants.LOG.info("[JERS/EMI] Neo init found tooltip method={}", tooltipMethod);
        } catch (Exception e) {
            Constants.LOG.error("[JERS/EMI] Failed to initialize NeoForge EMI tooltip renderer", e);
        }
    }

    @Override
    public boolean render(Object graphicsContext, Widget widget, int localMouseX, int localMouseY, int mouseX, int mouseY) {
        if (!(graphicsContext instanceof GuiGraphics graphics)) {
            Constants.LOG.error("[JERS/EMI] Expected GuiGraphics on NeoForge, got {}", graphicsContext);
            return false;
        }

        List<ClientTooltipComponent> tooltip;
        try {
            tooltip = widget.getTooltip(localMouseX, localMouseY);
        } catch (Throwable t) {
            Constants.LOG.error(
                    "[JERS/EMI] widget.getTooltip crashed widget={} mouse=({}, {})",
                    widget.getClass().getName(),
                    localMouseX,
                    localMouseY,
                    t
            );
            return false;
        }

        if (tooltip == null || tooltip.isEmpty()) {
            return false;
        }

        init();

        try {
            tooltipMethod.invoke(
                    graphics,
                    Minecraft.getInstance().font,
                    tooltip,
                    mouseX,
                    mouseY,
                    net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE
            );
            return true;
        } catch (Throwable e) {
            Constants.LOG.error(
                    "[JERS/EMI] Failed rendering tooltip widget={} tooltipSize={}",
                    widget.getClass().getName(),
                    tooltip.size(),
                    e
            );
            return false;
        }
    }
}
