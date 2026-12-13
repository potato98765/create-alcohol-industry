package com.mrpotato.alcohol_industry.compat.jei;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.recipe.AlcoholBoilingRecipe;
import com.mrpotato.alcohol_industry.registry.ModItems;
import com.mrpotato.alcohol_industry.util.HeatUtil;
import com.simibubi.create.content.processing.recipe.HeatCondition;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Arrays;
import java.util.List;

public class AlcoholBoilingCategory implements IRecipeCategory<AlcoholBoilingRecipe> {

    public static final RecipeType<AlcoholBoilingRecipe> RECIPE_TYPE =
        RecipeType.create(AlcoholIndustry.MOD_ID, "alcohol_boiling", AlcoholBoilingRecipe.class);

    private static final int WIDTH = 176;
    private static final int HEIGHT = 82;
    private static final int FLUID_WIDTH = 16;
    private static final int FLUID_HEIGHT = 50;
    private static final int FLUID_Y = 4;
    private static final int FLUID_IN_X = 52;
    private static final int ARROW_X = 78;
    private static final int ARROW_Y = 21;
    private static final int FLUID_OUT_X = 116;
    private static final int AMOUNT_Y = 60;
    private static final int HEAT_Y = 72;

    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable arrow;
    private final Component title;

    public AlcoholBoilingCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModItems.ALCOHOL_BOILER_ITEM.get()));
        this.slot = guiHelper.getSlotDrawable();
        this.arrow = guiHelper.getRecipeArrow();
        this.title = Component.translatable("alcohol_industry.jei.alcohol_boiling");
    }

    @Override
    public RecipeType<AlcoholBoilingRecipe> getRecipeType() {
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
    public void setRecipe(IRecipeLayoutBuilder builder, AlcoholBoilingRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> ingredients = recipe.getIngredients();
        for (int i = 0; i < ingredients.size(); i++) {
            int x = 5 + (i % 2) * 18;
            int y = 5 + (i / 2) * 18;
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                .setBackground(slot, -1, -1)
                .addIngredients(ingredients.get(i));
        }

        recipe.getFluidIngredient().ifPresent(fluid -> builder.addSlot(RecipeIngredientRole.INPUT, FLUID_IN_X, FLUID_Y)
            .addIngredients(NeoForgeTypes.FLUID_STACK, Arrays.asList(fluid.getFluids()))
            .setFluidRenderer(fluid.amount(), false, FLUID_WIDTH, FLUID_HEIGHT));

        FluidStack result = recipe.getFluidResult();
        builder.addSlot(RecipeIngredientRole.OUTPUT, FLUID_OUT_X, FLUID_Y)
            .addFluidStack(result.getFluid(), result.getAmount())
            .setFluidRenderer(result.getAmount(), false, FLUID_WIDTH, FLUID_HEIGHT);
    }

    @Override
    public void draw(AlcoholBoilingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, ARROW_X, ARROW_Y);
        JeiDrawing.drawCentered(graphics, JeiDrawing.time(recipe.getProcessingTime()),
            ARROW_X + JeiDrawing.ARROW_WIDTH / 2, ARROW_Y - 11, JeiDrawing.TEXT_COLOR);

        recipe.getFluidIngredient().ifPresent(fluid -> JeiDrawing.drawCentered(graphics, JeiDrawing.amount(fluid.amount()),
            FLUID_IN_X + FLUID_WIDTH / 2, AMOUNT_Y, JeiDrawing.TEXT_COLOR));
        JeiDrawing.drawCentered(graphics, JeiDrawing.amount(recipe.getFluidResult().getAmount()),
            FLUID_OUT_X + FLUID_WIDTH / 2, AMOUNT_Y, JeiDrawing.TEXT_COLOR);

        HeatCondition heat = recipe.getRequiredHeat();
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("alcohol_industry.jei.alcohol_boiling.info", HeatUtil.name(heat)),
            4, HEAT_Y, HeatUtil.argbColor(heat), false);
    }
}
