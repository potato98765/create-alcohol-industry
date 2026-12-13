package com.mrpotato.alcohol_industry.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrpotato.alcohol_industry.registry.ModRecipeTypes;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class PressingRecipe extends FluidProcessingRecipe<SingleRecipeInput> {

    public static final int DEFAULT_PROCESSING_TIME = 20;

    public static final MapCodec<PressingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(r -> r.ingredient),
        FluidStack.CODEC.fieldOf("result").forGetter(r -> r.result),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("processingTime", DEFAULT_PROCESSING_TIME).forGetter(r -> r.processingTime)
    ).apply(instance, PressingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PressingRecipe> STREAM_CODEC = StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC, r -> r.ingredient,
        FluidStack.STREAM_CODEC, r -> r.result,
        ByteBufCodecs.VAR_INT, r -> r.processingTime,
        PressingRecipe::new
    );

    private final Ingredient ingredient;
    private final FluidStack result;
    private final int processingTime;

    public PressingRecipe(Ingredient ingredient, FluidStack result, int processingTime) {
        this.ingredient = ingredient;
        this.result = result;
        this.processingTime = processingTime;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public FluidStack getResult() {
        return result.copy();
    }

    public int getProcessingTime() {
        return processingTime;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeTypes.PRESSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipeTypes.PRESSING.get();
    }
}
