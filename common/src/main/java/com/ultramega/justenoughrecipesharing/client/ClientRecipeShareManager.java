package com.ultramega.justenoughrecipesharing.client;

import com.ultramega.justenoughrecipesharing.emi.EmiRecipeShareHandler;
import com.ultramega.justenoughrecipesharing.jei.JeiRecipeShareHandler;
import com.ultramega.justenoughrecipesharing.network.ShareRecipePacket;
import com.ultramega.justenoughrecipesharing.platform.Services;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.vanilla.IJeiFuelingRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class ClientRecipeShareManager {
    private static final int MAX_SHARED_RECIPES = 50;
    public static final String KIND_BY_ID = "by_id";

    private static final Map<UUID, SharedRecipeDrawable<?>> DRAWABLES =
            new LinkedHashMap<>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(final Map.Entry<UUID, SharedRecipeDrawable<?>> eldest) {
                    return this.size() > MAX_SHARED_RECIPES;
                }
            };

    private ClientRecipeShareManager() {}

    public static void receive(final ShareRecipePacket payload, final Player player) {
        Minecraft.getInstance().execute(() -> {
            if (!Services.PLATFORM.getConfig().get().showSharedRecipesInChat()) return;

            if (Services.PLATFORM.isModLoaded("emi")) {
                EmiRecipeShareHandler.receive(payload, player);
            } else {
                JeiRecipeShareHandler.receive(payload, player);
            }
        });
    }

    public static UUID storeDrawable(final SharedRecipeDrawable<?> drawable) {
        final UUID id = UUID.randomUUID();
        DRAWABLES.put(id, drawable);
        return id;
    }

    @Nullable
    public static SharedRecipeDrawable<?> get(final UUID id) {
        return DRAWABLES.get(id);
    }

    public static int getRecipeHeight(final UUID id) {
        final SharedRecipeDrawable<?> jei = DRAWABLES.get(id);
        if (jei != null) return jei.drawable().getRect().getHeight();
        if (Services.PLATFORM.isModLoaded("emi")) {
            return EmiRecipeShareHandler.getRecipeHeight(id);
        }
        return -1;
    }

    public record SharedRecipeDrawable<T>(
            IRecipeCategory<T> category,
            T recipe,
            IRecipeLayoutDrawable<T> drawable,
            List<IFocus<?>> focuses
    ) {}

    public record SharedFuelRecipe(List<ItemStack> inputs, int burnTime) implements IJeiFuelingRecipe {
        @Override public List<ItemStack> getInputs() { return this.inputs; }
        @Override public int getBurnTime() { return this.burnTime; }
    }
    public static boolean openEmiRecipe(final UUID id) {
        if (!Services.PLATFORM.isModLoaded("emi")) {
            return false;
        }
        return EmiRecipeShareHandler.openRecipe(id);
    }
}
