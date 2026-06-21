package com.ultramega.justenoughrecipesharing.emi;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;

public class EmiRecipeSharePlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        System.out.println("[JERS] EMI plugin loaded");
    }
}
