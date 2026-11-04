package com.ultramega.justenoughrecipesharing;

import com.ultramega.justenoughrecipesharing.client.ClientRecipeShareManager;
import com.ultramega.justenoughrecipesharing.network.ShareRecipePacket;
import com.ultramega.justenoughrecipesharing.recipes.RecipeShareButtonController;

import java.util.List;
import javax.annotation.Nullable;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.buttons.IIconButtonController;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.common.Internal;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class JeiRecipeSharingPlugin implements IModPlugin {
    private static final ResourceLocation UID = Constants.modLoc("jei_plugin");

    @Override
    public void registerAdvanced(final IAdvancedRegistration registration) {
        registration.addRecipeButtonFactory(new IRecipeButtonControllerFactory() {
            @Override
            @Nullable
            public <T> IIconButtonController createButtonController(final IRecipeLayoutDrawable<T> recipeLayoutDrawable) {
                final IRecipeCategory<T> category = recipeLayoutDrawable.getRecipeCategory();
                final Tag recipeTag = ShareRecipePacket.encodeRecipeTag(registration.getJeiHelpers(),
                    category, category.getRecipeType().getUid(), recipeLayoutDrawable.getRecipe(), false);
                if (recipeTag == null) {
                    return null;
                }
                return new RecipeShareButtonController<>(registration.getJeiHelpers(), recipeLayoutDrawable, recipeTag);
            }
        });
    }

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    public static <T> void openSharedRecipe(final ClientRecipeShareManager.SharedRecipeDrawable<T> shared) {
        Internal.getJeiRuntime().getRecipesGui().showRecipes(shared.category(), List.of(shared.recipe()), shared.focuses());
    }
}
