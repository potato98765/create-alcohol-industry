package com.mrpotato.alcohol_industry.compat.jei;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.recipe.FermentingRecipe;
import com.mrpotato.alcohol_industry.registry.ModItems;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.Arrays;

public class FermentationCategory implements IRecipeCategory<FermentingRecipe> {

    public static final RecipeType<FermentingRecipe> RECIPE_TYPE =
        RecipeType.create(AlcoholIndustry.MOD_ID, "fermentation", FermentingRecipe.class);

    private static final int WIDTH = 160;
    private static final int HEIGHT = 72;
    private static final int SHOWN_AMOUNT = FluidType.BUCKET_VOLUME;
    private static final int FLUID_WIDTH = 16;
    private static final int FLUID_HEIGHT = 50;
    private static final int FLUID_Y = 4;
    private static final int FLUID_IN_X = 24;
    private static final int ARROW_X = 68;
    private static final int ARROW_Y = 21;
    private static final int FLUID_OUT_X = 120;
    private static final int AMOUNT_Y = 60;

    private final IDrawable icon;
    private final IDrawable arrow;
    private final Component title;

    public FermentationCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModItems.FERMENTATION_BARREL_ITEM.get()));
        this.arrow = guiHelper.getRecipeArrow();
        this.title = Component.translatable("alcohol_industry.jei.fermentation");
    }

    @Override
    public RecipeType<FermentingRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FermentingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, FLUID_IN_X, FLUID_Y)
            .addIngredients(NeoForgeTypes.FLUID_STACK, Arrays.stream(recipe.getIngredient().getStacks())
                .map(stack -> stack.copyWithAmount(SHOWN_AMOUNT))
                .toList())
            .setFluidRenderer(SHOWN_AMOUNT, false, FLUID_WIDTH, FLUID_HEIGHT);

        builder.addSlot(RecipeIngredientRole.OUTPUT, FLUID_OUT_X, FLUID_Y)
            .addFluidStack(recipe.getResult(), SHOWN_AMOUNT)
            .setFluidRenderer(SHOWN_AMOUNT, false, FLUID_WIDTH, FLUID_HEIGHT);
    }

    @Override
    public void draw(FermentingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, ARROW_X, ARROW_Y);
        JeiDrawing.drawCentered(graphics, JeiDrawing.time(recipe.getProcessingTime()),
            ARROW_X + JeiDrawing.ARROW_WIDTH / 2, ARROW_Y + 22, JeiDrawing.TEXT_COLOR);

        JeiDrawing.drawCentered(graphics, JeiDrawing.amount(SHOWN_AMOUNT), FLUID_IN_X + FLUID_WIDTH / 2, AMOUNT_Y, JeiDrawing.TEXT_COLOR);
        JeiDrawing.drawCentered(graphics, JeiDrawing.amount(SHOWN_AMOUNT), FLUID_OUT_X + FLUID_WIDTH / 2, AMOUNT_Y, JeiDrawing.TEXT_COLOR);
    }
}
