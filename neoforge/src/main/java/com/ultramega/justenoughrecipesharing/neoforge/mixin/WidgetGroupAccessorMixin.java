package com.ultramega.justenoughrecipesharing.neoforge.mixin;

import com.ultramega.justenoughrecipesharing.emi.JersWidgetGroupAccess;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.widget.Widget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(targets = "dev.emi.emi.screen.WidgetGroup", remap = false)
public interface WidgetGroupAccessorMixin extends JersWidgetGroupAccess {
    @Accessor("recipe")
    @Override
    EmiRecipe jers$getRecipe();

    @Accessor("widgets")
    @Override
    List<Widget> jers$getWidgets();

    @Accessor("x")
    @Override
    int jers$getX();

    @Accessor("y")
    @Override
    int jers$getY();

    @Accessor("width")
    @Override
    int jers$getWidth();

    @Accessor("height")
    @Override
    int jers$getHeight();
}