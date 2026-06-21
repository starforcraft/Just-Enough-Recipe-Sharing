package com.ultramega.justenoughrecipesharing.emi;

import dev.emi.emi.api.widget.Widget;

public interface EmiTooltipRenderer {
    boolean render(Object graphicsContext, Widget widget, int localMouseX, int localMouseY, int mouseX, int mouseY);
}
