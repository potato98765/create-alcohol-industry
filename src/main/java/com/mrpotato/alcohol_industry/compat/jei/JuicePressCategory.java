package com.mrpotato.alcohol_industry.compat.jei;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.recipe.PressingRecipe;
import com.mrpotato.alcohol_industry.registry.ModItems;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public class JuicePressCategory implements IRecipeCategory<PressingRecipe> {

    public static final RecipeType<PressingRecipe> RECIPE_TYPE =
        RecipeType.create(AlcoholIndustry.MOD_ID, "juice_pressing", PressingRecipe.class);

    private static final int WIDTH = 160;
    private static final int HEIGHT = 72;
    private static final int ITEM_X = 28;
    private static final int ITEM_Y = 21;
    private static final int ARROW_X = 68;
    private static final int ARROW_Y = 21;
    private static final int FLUID_WIDTH = 16;
    private static final int FLUID_HEIGHT = 50;
    private static final int FLUID_OUT_X = 120;
    private static final int FLUID_Y = 4;
    private static final int AMOUNT_Y = 60;

    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable arrow;
    private final Component title;

    public JuicePressCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModItems.JUICE_PRESS_ITEM.get()));
        this.slot = guiHelper.getSlotDrawable();
        this.arrow = guiHelper.getRecipeArrow();
        this.title = Component.translatable("alcohol_industry.jei.juice_press");
    }

    @Override
    public RecipeType<PressingRecipe> getRecipeType() {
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
    public void setRecipe(IRecipeLayoutBuilder builder, PressingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, ITEM_X, ITEM_Y)
            .setBackground(slot, -1, -1)
            .addIngredients(recipe.getIngredient());

        FluidStack result = recipe.getResult();
        builder.addSlot(RecipeIngredientRole.OUTPUT, FLUID_OUT_X, FLUID_Y)
            .addFluidStack(result.getFluid(), result.getAmount())
            .setFluidRenderer(result.getAmount(), false, FLUID_WIDTH, FLUID_HEIGHT);
    }

    @Override
    public void draw(PressingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, ARROW_X, ARROW_Y);
        JeiDrawing.drawCentered(graphics, JeiDrawing.time(recipe.getProcessingTime()),
            ARROW_X + JeiDrawing.ARROW_WIDTH / 2, ARROW_Y + 22, JeiDrawing.TEXT_COLOR);
        JeiDrawing.drawCentered(graphics, JeiDrawing.amount(recipe.getResult().getAmount()),
            FLUID_OUT_X + FLUID_WIDTH / 2, AMOUNT_Y, JeiDrawing.TEXT_COLOR);
    }
}
