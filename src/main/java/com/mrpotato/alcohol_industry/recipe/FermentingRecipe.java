package com.mrpotato.alcohol_industry.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrpotato.alcohol_industry.registry.ModRecipeTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;

public class FermentingRecipe extends FluidProcessingRecipe<FluidRecipeInput> {

    public static final MapCodec<FermentingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        FluidIngredient.CODEC_NON_EMPTY.fieldOf("ingredient").forGetter(r -> r.ingredient),
        BuiltInRegistries.FLUID.byNameCodec().fieldOf("result").forGetter(r -> r.result),
        ExtraCodecs.POSITIVE_INT.fieldOf("processingTime").forGetter(r -> r.processingTime)
    ).apply(instance, FermentingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FermentingRecipe> STREAM_CODEC = StreamCodec.composite(
        FluidIngredient.STREAM_CODEC, r -> r.ingredient,
        ByteBufCodecs.registry(Registries.FLUID), r -> r.result,
        ByteBufCodecs.VAR_INT, r -> r.processingTime,
        FermentingRecipe::new
    );

    private final FluidIngredient ingredient;
    private final Fluid result;
    private final int processingTime;

    public FermentingRecipe(FluidIngredient ingredient, Fluid result, int processingTime) {
        this.ingredient = ingredient;
        this.result = result;
        this.processingTime = processingTime;
    }

    @Override
    public boolean matches(FluidRecipeInput input, Level level) {
        return ingredient.test(input.fluid());
    }

    public FluidIngredient getIngredient() {
        return ingredient;
    }

    public Fluid getResult() {
        return result;
    }

    public int getProcessingTime() {
        return processingTime;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeTypes.FERMENTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipeTypes.FERMENTING.get();
    }
}
