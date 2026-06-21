package com.ultramega.justenoughrecipesharing.emi;

import com.ultramega.justenoughrecipesharing.Constants;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;

import java.util.ArrayList;
import java.util.List;

public final class EmiRecipeDrawable {
    private final EmiRecipe recipe;
    private final int width;
    private final int height;
    private final List<Widget> widgets = new ArrayList<>();
    private int posX;
    private int posY;

    public EmiRecipeDrawable(final EmiRecipe recipe) {
        this.recipe = recipe;
        this.width = recipe.getDisplayWidth();
        this.height = recipe.getDisplayHeight();

        try {
            final Class<?> bgClass = Class.forName("dev.emi.emi.widget.RecipeBackground");
            final var constructor = bgClass.getConstructor(int.class, int.class, int.class, int.class);
            final Widget bg = (Widget) constructor.newInstance(-4, -4, width + 8, height + 8);
            widgets.add(bg);
        } catch (Exception e) {
            // Fallback
            widgets.add(new dev.emi.emi.api.widget.DrawableWidget(-4, -4, width + 8, height + 8,
                    (g, mx, my, d) -> g.fill(-4, -4, width + 4, height + 4, 0xFF313131)));
        }

        recipe.addWidgets(new SimpleWidgetHolder(width, height, widgets));
    }

    public int getWidth()  { return width; }
    public int getHeight() { return height; }
    public EmiRecipe getRecipe() { return recipe; }

    public void setPosition(final int x, final int y) {
        this.posX = x;
        this.posY = y;
    }

    public Rect2i getRect() {
        return new Rect2i(posX, posY, width, height);
    }

    public Rect2i getRectWithBorder() {
        return new Rect2i(posX - 4, posY - 4, width + 8, height + 8);
    }

    public void draw(final GuiGraphics graphics, final int mouseX, final int mouseY) {
        graphics.pose().pushPose();
        graphics.pose().translate(posX, posY, 0);

        final int localMouseX = mouseX - posX;
        final int localMouseY = mouseY - posY;

        for (final Widget widget : widgets) {
            try {
                widget.render(graphics, localMouseX, localMouseY, 0f);
            } catch (Throwable ignored) {}
        }

        graphics.pose().popPose();
    }

    private record SimpleWidgetHolder(int width, int height, List<Widget> widgets)
            implements WidgetHolder {

        @Override
        public int getWidth() { return width; }

        @Override
        public int getHeight() { return height; }

        @Override
        public <T extends Widget> T add(final T widget) {
            widgets.add(widget);
            return widget;
        }
    }
    public void drawTooltip(final GuiGraphics graphics,
                            final int chatMouseX, final int chatMouseY,
                            final int guiMouseX, final int guiMouseY) {
        final int localMouseX = chatMouseX - posX;
        final int localMouseY = chatMouseY - posY;

        final var renderer = PlatformHooks.getEmiTooltipRenderer();
        if (renderer == null) {
            return;
        }

        for (final Widget widget : widgets) {
            if (!widget.getBounds().contains(localMouseX, localMouseY)) continue;

            try {
                if (renderer.render(graphics, widget, localMouseX, localMouseY, guiMouseX, guiMouseY)) {
                    return;
                }
            } catch (Throwable t) {
                Constants.LOG.error("[JERS/EMI] Tooltip render failed for widget {}", widget.getClass().getName(), t);
            }
        }
    }
}
