package com.ultramega.justenoughrecipesharing.fabric;

import com.ultramega.justenoughrecipesharing.Constants;
import com.ultramega.justenoughrecipesharing.emi.EmiTooltipRenderer;
import dev.emi.emi.api.widget.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

public final class FabricEmiTooltipRenderer implements EmiTooltipRenderer {
    private Method tooltipMethod;
    private boolean initialized;

    private void init() {
        if (initialized) return;
        initialized = true;

        try {
            for (Method method : GuiGraphics.class.getDeclaredMethods()) {
                Class<?>[] params = method.getParameterTypes();

                if (params.length != 5) continue;
                if (params[0] != net.minecraft.client.gui.Font.class) continue;
                if (params[1] != List.class) continue;
                if (params[2] != int.class) continue;
                if (params[3] != int.class) continue;
                if (params[4] != ClientTooltipPositioner.class) continue;
                if (Modifier.isStatic(method.getModifiers())) continue;

                method.setAccessible(true);
                tooltipMethod = method;
                break;
            }
        } catch (Exception e) {
            Constants.LOG.error("Failed to initialize Fabric EMI tooltip renderer", e);
        }
    }

    @Override
    public boolean render(Object graphicsContext, Widget widget, int localMouseX, int localMouseY, int mouseX, int mouseY) {
        if (!(graphicsContext instanceof GuiGraphics graphics)) {
            Constants.LOG.error("Expected GuiGraphics on Fabric, got {}", graphicsContext);
            return false;
        }

        List<ClientTooltipComponent> tooltip;
        try {
            tooltip = widget.getTooltip(localMouseX, localMouseY);
        } catch (Throwable t) {
            Constants.LOG.error(
                    "Fabric widget.getTooltip crashed for widget={}",
                    widget.getClass().getName(),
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
                    DefaultTooltipPositioner.INSTANCE
            );
            return true;
        } catch (Exception e) {
            Constants.LOG.error("Failed to render EMI tooltip on Fabric", e);
            return false;
        }
    }
}