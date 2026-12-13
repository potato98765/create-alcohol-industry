package com.mrpotato.alcohol_industry.compat.jei;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.registry.ModItems;
import com.mrpotato.alcohol_industry.registry.ModRecipeTypes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;

@JeiPlugin
public class AlcoholIndustryJEIPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return AlcoholIndustry.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
            new AlcoholBoilingCategory(guiHelper),
            new FermentationCategory(guiHelper),
            new JuicePressCategory(guiHelper)
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RecipeManager recipeManager = level.getRecipeManager();
        registration.addRecipes(AlcoholBoilingCategory.RECIPE_TYPE, recipes(recipeManager, ModRecipeTypes.ALCOHOL_BOILING.get()));
        registration.addRecipes(FermentationCategory.RECIPE_TYPE, recipes(recipeManager, ModRecipeTypes.FERMENTING.get()));
        registration.addRecipes(JuicePressCategory.RECIPE_TYPE, recipes(recipeManager, ModRecipeTypes.PRESSING.get()));
    }

    private static <I extends RecipeInput, R extends Recipe<I>> List<R> recipes(RecipeManager recipeManager, RecipeType<R> type) {
        return recipeManager.getAllRecipesFor(type).stream().map(RecipeHolder::value).toList();
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.ALCOHOL_BOILER_ITEM.get()), AlcoholBoilingCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.FERMENTATION_BARREL_ITEM.get()), FermentationCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.JUICE_PRESS_ITEM.get()), JuicePressCategory.RECIPE_TYPE);
    }
}
