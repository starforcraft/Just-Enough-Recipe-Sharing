package com.ultramega.justenoughrecipesharing.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.widget.Widget;

import java.util.List;

public interface JersWidgetGroupAccess {
    EmiRecipe jers$getRecipe();
    List<Widget> jers$getWidgets();
    int jers$getX();
    int jers$getY();
    int jers$getWidth();
    int jers$getHeight();
}