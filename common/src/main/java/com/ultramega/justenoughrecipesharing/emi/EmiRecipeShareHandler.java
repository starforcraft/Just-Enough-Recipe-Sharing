package com.ultramega.justenoughrecipesharing.emi;

import com.ultramega.justenoughrecipesharing.Constants;
import com.ultramega.justenoughrecipesharing.client.ClientRecipeShareManager;
import com.ultramega.justenoughrecipesharing.jei.JeiRecipeShareHandler;
import com.ultramega.justenoughrecipesharing.network.ShareRecipePacket;
import com.ultramega.justenoughrecipesharing.recipes.RecipeChatComponentFactory;

import java.util.*;

import dev.emi.emi.api.EmiApi;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;


public final class EmiRecipeShareHandler {
    private static final int MAX_SHARED_RECIPES = 50;

    private static final Map<UUID, EmiRecipeDrawable> EMI_DRAWABLES =
            new LinkedHashMap<>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(final Map.Entry<UUID, EmiRecipeDrawable> eldest) {
                    return this.size() > MAX_SHARED_RECIPES;
                }
            };

    private EmiRecipeShareHandler() {}

    public static void receive(final ShareRecipePacket payload, final Player player) {
        if (!(payload.recipeTag() instanceof CompoundTag compound)
                || !ClientRecipeShareManager.KIND_BY_ID.equals(
                compound.getString(ShareRecipePacket.KIND_KEY))) {
            JeiRecipeShareHandler.receive(payload, player);
            return;
        }

        final Tag dataTag = compound.get(ShareRecipePacket.DATA_KEY);
        if (!(dataTag instanceof CompoundTag data) || !data.contains("recipe_id")) {
            Constants.LOG.warn("KIND_BY_ID but no recipe_id in data: {}", dataTag);
            return;
        }

        final ResourceLocation recipeId = ResourceLocation.parse(data.getString("recipe_id"));

        // NOWE: filtruj po ID i kategorii
        final var recipe = EmiApi.getRecipeManager().getRecipes().stream()
                .filter(r -> recipeId.equals(r.getId()))
                .filter(r -> payload.recipeTypeUid().equals(r.getCategory().getId()))
                .findFirst()
                .orElse(null);

        if (recipe == null) {
            Constants.LOG.warn(
                    "EMI recipe not found: id={}, categoryId={}",
                    recipeId,
                    payload.recipeTypeUid()
            );
            return;
        }

        final UUID id = UUID.randomUUID();
        EMI_DRAWABLES.put(id, new EmiRecipeDrawable(recipe));
        player.sendSystemMessage(
                RecipeChatComponentFactory.makeSharedRecipeMessage(
                        Component.literal(payload.sharerName()), id)
        );
    }

    @Nullable
    public static EmiRecipeDrawable get(final UUID id) {
        return EMI_DRAWABLES.get(id);
    }

    public static int getRecipeHeight(final UUID id) {
        final EmiRecipeDrawable drawable = EMI_DRAWABLES.get(id);
        return drawable != null ? drawable.getHeight() : -1;
    }
    public static boolean openRecipe(final UUID id) {
        final EmiRecipeDrawable drawable = EMI_DRAWABLES.get(id);
        if (drawable == null) {
            return false;
        }
        EmiApi.displayRecipe(drawable.getRecipe());
        return true;
    }
}