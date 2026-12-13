package com.mrpotato.alcohol_industry.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrpotato.alcohol_industry.registry.ModRecipeTypes;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class AlcoholBoilingRecipe extends FluidProcessingRecipe<BoilingRecipeInput> {

    public static final int MAX_INGREDIENTS = 6;
    public static final int DEFAULT_PROCESSING_TIME = 200;

    private static final Codec<SizedFluidIngredient> FLUID_INGREDIENT_CODEC = Codec.withAlternative(
        SizedFluidIngredient.FLAT_CODEC,
        FluidStack.CODEC.xmap(SizedFluidIngredient::of, ingredient -> ingredient.getFluids()[0])
    );

    public static final MapCodec<AlcoholBoilingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Ingredient.CODEC_NONEMPTY.listOf(0, MAX_INGREDIENTS).fieldOf("ingredients").forGetter(r -> r.ingredients),
        FLUID_INGREDIENT_CODEC.optionalFieldOf("fluidIngredient").forGetter(r -> r.fluidIngredient),
        FluidStack.CODEC.fieldOf("fluidResult").forGetter(r -> r.fluidResult),
        HeatCondition.CODEC.optionalFieldOf("heatRequirement", HeatCondition.NONE).forGetter(r -> r.heatRequirement),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("processingTime", DEFAULT_PROCESSING_TIME).forGetter(r -> r.processingTime)
    ).apply(instance, AlcoholBoilingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, AlcoholBoilingRecipe> STREAM_CODEC = StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), r -> r.ingredients,
        ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC), r -> r.fluidIngredient,
        FluidStack.STREAM_CODEC, r -> r.fluidResult,
        HeatCondition.STREAM_CODEC, r -> r.heatRequirement,
        ByteBufCodecs.VAR_INT, r -> r.processingTime,
        AlcoholBoilingRecipe::new
    );

    private final NonNullList<Ingredient> ingredients;
    private final Optional<SizedFluidIngredient> fluidIngredient;
    private final FluidStack fluidResult;
    private final HeatCondition heatRequirement;
    private final int processingTime;

    public AlcoholBoilingRecipe(List<Ingredient> ingredients, Optional<SizedFluidIngredient> fluidIngredient,
                                FluidStack fluidResult, HeatCondition heatRequirement, int processingTime) {
        this.ingredients = NonNullList.create();
        this.ingredients.addAll(ingredients);
        this.fluidIngredient = fluidIngredient;
        this.fluidResult = fluidResult;
        this.heatRequirement = heatRequirement;
        this.processingTime = processingTime;
    }

    @Override
    public boolean matches(BoilingRecipeInput input, Level level) {
        return matchesFluid(input.fluid()) && assignIngredients(input.items()) != null;
    }

    public boolean matchesFluid(FluidStack fluid) {
        return fluidIngredient.map(ingredient -> ingredient.test(fluid)).orElse(true);
    }

    public boolean acceptsInputFluid(FluidStack fluid) {
        return fluidIngredient.map(ingredient -> ingredient.ingredient().test(fluid)).orElse(false);
    }

    public boolean isUsable(ItemStack stack) {
        for (Ingredient ingredient : ingredients) {
            if (ingredient.test(stack)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public int[] assignIngredients(List<ItemStack> slots) {
        for (ItemStack stack : slots) {
            if (!stack.isEmpty() && !isUsable(stack)) {
                return null;
            }
        }

        List<Integer> unitSlots = new ArrayList<>();
        for (int slot = 0; slot < slots.size(); slot++) {
            int units = Math.min(slots.get(slot).getCount(), ingredients.size());
            for (int i = 0; i < units; i++) {
                unitSlots.add(slot);
            }
        }

        int[] unitOwner = new int[unitSlots.size()];
        Arrays.fill(unitOwner, -1);
        for (int ingredient = 0; ingredient < ingredients.size(); ingredient++) {
            if (!assign(ingredient, slots, unitSlots, unitOwner, new boolean[unitSlots.size()])) {
                return null;
            }
        }

        int[] result = new int[ingredients.size()];
        for (int unit = 0; unit < unitOwner.length; unit++) {
            if (unitOwner[unit] >= 0) {
                result[unitOwner[unit]] = unitSlots.get(unit);
            }
        }
        return result;
    }

    private boolean assign(int ingredient, List<ItemStack> slots, List<Integer> unitSlots, int[] unitOwner, boolean[] visited) {
        Ingredient wanted = ingredients.get(ingredient);
        for (int unit = 0; unit < unitSlots.size(); unit++) {
            if (visited[unit] || !wanted.test(slots.get(unitSlots.get(unit)))) {
                continue;
            }
            visited[unit] = true;
            if (unitOwner[unit] < 0 || assign(unitOwner[unit], slots, unitSlots, unitOwner, visited)) {
                unitOwner[unit] = ingredient;
                return true;
            }
        }
        return false;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    public Optional<SizedFluidIngredient> getFluidIngredient() {
        return fluidIngredient;
    }

    public FluidStack getFluidResult() {
        return fluidResult.copy();
    }

    public HeatCondition getRequiredHeat() {
        return heatRequirement;
    }

    public int getProcessingTime() {
        return processingTime;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeTypes.ALCOHOL_BOILING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipeTypes.ALCOHOL_BOILING.get();
    }
}
