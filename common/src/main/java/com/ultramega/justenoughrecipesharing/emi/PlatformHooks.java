package com.ultramega.justenoughrecipesharing.emi;

public final class PlatformHooks {
    private static EmiTooltipRenderer emiTooltipRenderer;

    private PlatformHooks() {}

    public static void setEmiTooltipRenderer(EmiTooltipRenderer renderer) {
        emiTooltipRenderer = renderer;
    }

    public static EmiTooltipRenderer getEmiTooltipRenderer() {
        return emiTooltipRenderer;
    }
}
