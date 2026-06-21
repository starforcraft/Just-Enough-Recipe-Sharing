package com.ultramega.justenoughrecipesharing.jei;

import com.ultramega.justenoughrecipesharing.Constants;
import com.ultramega.justenoughrecipesharing.client.ClientRecipeShareManager;
import com.ultramega.justenoughrecipesharing.network.FuelPayload;
import com.ultramega.justenoughrecipesharing.network.ShareRecipePacket;
import com.ultramega.justenoughrecipesharing.recipes.RecipeChatComponentFactory;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import mezz.jei.api.helpers.ICodecHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.common.Internal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public final class JeiRecipeShareHandler {
    private JeiRecipeShareHandler() {}

    public static void receive(final ShareRecipePacket payload, final Player player) {
        final IJeiRuntime runtime = Internal.getJeiRuntime();
        final IJeiHelpers jeiHelpers = runtime.getJeiHelpers();
        final IRecipeManager recipeManager = runtime.getRecipeManager();
        final ICodecHelper codecHelper = jeiHelpers.getCodecHelper();

        if (payload.recipeTag() instanceof CompoundTag compound
                && ClientRecipeShareManager.KIND_BY_ID.equals(compound.getString(ShareRecipePacket.KIND_KEY))) {
            final Tag dataTag = compound.get(ShareRecipePacket.DATA_KEY);
            if (dataTag instanceof CompoundTag data && data.contains("recipe_id")) {
                final ResourceLocation recipeId = ResourceLocation.parse(data.getString("recipe_id"));
                tryOpenByRecipeId(runtime, jeiHelpers, recipeManager, recipeId, payload, player);
            } else {
                Constants.LOG.warn("KIND_BY_ID but no recipe_id in data: {}", dataTag);
            }
            return;
        }

        final Optional<RecipeType<?>> recipeTypeOpt = jeiHelpers.getRecipeType(payload.recipeTypeUid());
        if (recipeTypeOpt.isEmpty()) {
            Constants.LOG.warn("Unknown recipe type: {}", payload.recipeTypeUid());
            return;
        }

        final RecipeType<?> recipeType = recipeTypeOpt.get();
        final IRecipeCategory<?> category = recipeManager.getRecipeCategory(recipeType);
        final Object recipe;

        if (FuelPayload.isFuelPayload(payload.recipeTag())) {
            try {
                final FuelPayload fuelPayload = FuelPayload.decodeFuelPayload(codecHelper, payload.recipeTag());
                recipe = new ClientRecipeShareManager.SharedFuelRecipe(fuelPayload.inputs(), fuelPayload.burnTime());
            } catch (IllegalStateException e) {
                Constants.LOG.error("Failed to decode FuelPayload: {}", payload.recipeTag(), e);
                return;
            }
        } else {
            final Tag recipeTag = ShareRecipePacket.unwrapNormalPayload(payload.recipeTag());
            final Codec<?> codec = category.getCodec(codecHelper, recipeManager);
            final DataResult<?> parsed = codec.parse(NbtOps.INSTANCE, recipeTag);
            if (parsed.error().isPresent()) {
                Constants.LOG.warn("Failed to decode shared JEI recipe {}: {}",
                        payload.recipeTypeUid(), parsed.error().get().message());
                return;
            }
            recipe = parsed.result().orElseThrow();
        }

        final List<? extends IFocus<?>> focuses = payload.focuses().stream()
                .map(f -> {
                    final ITypedIngredient<?> ingredient = codecHelper.getTypedIngredientCodec()
                            .codec()
                            .parse(NbtOps.INSTANCE, f.ingredientTag())
                            .getOrThrow(e -> new IllegalStateException("Failed to decode focus: " + e));
                    return jeiHelpers.getFocusFactory().createFocus(f.role(), ingredient);
                })
                .toList();

        createAndStoreDrawable(runtime, (IRecipeCategory<Object>) category, recipe, focuses)
                .ifPresent(id -> player.sendSystemMessage(
                        RecipeChatComponentFactory.makeSharedRecipeMessage(
                                Component.literal(payload.sharerName()), id)
                ));
    }

    private static void tryOpenByRecipeId(final IJeiRuntime runtime,
                                          final IJeiHelpers jeiHelpers,
                                          final IRecipeManager recipeManager,
                                          final ResourceLocation recipeId,
                                          final ShareRecipePacket payload,
                                          final Player player) {
        final Optional<RecipeType<?>> preferredType = recipeManager.getRecipeType(payload.recipeTypeUid());
        if (preferredType.isPresent()) {
            final IRecipeCategory<?> preferredCat = recipeManager.getRecipeCategory(preferredType.get());
            if (tryFindInCategory(runtime, recipeManager, recipeId, payload, player, preferredCat)) {
                return;
            }
        }

        for (final IRecipeCategory<?> cat : recipeManager.createRecipeCategoryLookup().get().toList()) {
            if (preferredType.isPresent() && cat.getRecipeType().equals(preferredType.get())) continue;
            if (payload.recipeTypeUid().getNamespace().equals("minecraft")
                    && !cat.getRecipeType().getUid().getNamespace().equals("minecraft")) continue;
            if (tryFindInCategory(runtime, recipeManager, recipeId, payload, player, cat)) return;
        }

        Constants.LOG.warn("Recipe {} not found in any JEI category", recipeId);
    }

    @SuppressWarnings("unchecked")
    private static <T> boolean tryFindInCategory(final IJeiRuntime runtime,
                                                 final IRecipeManager recipeManager,
                                                 final ResourceLocation recipeId,
                                                 final ShareRecipePacket payload,
                                                 final Player player,
                                                 final IRecipeCategory<T> cat) {
        for (final T recipe : recipeManager.createRecipeLookup(cat.getRecipeType()).get().toList()) {
            final ResourceLocation id = cat.getRegistryName(recipe);
            if (!recipeId.equals(id)) continue;

            if (recipe instanceof net.minecraft.world.item.crafting.RecipeHolder<?> holder) {
                final ResourceLocation holderType = net.minecraft.core.registries.BuiltInRegistries
                        .RECIPE_SERIALIZER.getKey(holder.value().getSerializer());
                final boolean isMcPayload = payload.recipeTypeUid().getNamespace().equals("minecraft");
                final boolean isMcHolder = holderType != null && holderType.getNamespace().equals("minecraft");
                if (isMcPayload && !isMcHolder) continue;
            }

            createAndStoreDrawable(runtime, cat, recipe, List.of())
                    .ifPresent(uuid -> player.sendSystemMessage(
                            RecipeChatComponentFactory.makeSharedRecipeMessage(
                                    Component.literal(payload.sharerName()), uuid)
                    ));
            return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static <T> Optional<java.util.UUID> createAndStoreDrawable(final IJeiRuntime runtime,
                                                                       final IRecipeCategory<T> category,
                                                                       final T recipe,
                                                                       final List<? extends IFocus<?>> focuses) {
        if (!category.isHandled(recipe)) return Optional.empty();
        final IFocusGroup focusGroup = runtime.getJeiHelpers().getFocusFactory().createFocusGroup(focuses);
        return runtime.getRecipeManager()
                .createRecipeLayoutDrawable(category, recipe, focusGroup)
                .map(drawable -> ClientRecipeShareManager.storeDrawable(
                        new ClientRecipeShareManager.SharedRecipeDrawable<>(
                                category, recipe, drawable, List.copyOf(focuses))
                ));
    }
}