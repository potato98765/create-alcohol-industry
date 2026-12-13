package com.mrpotato.alcohol_industry.registry;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.recipe.AlcoholBoilingRecipe;
import com.mrpotato.alcohol_industry.recipe.FermentingRecipe;
import com.mrpotato.alcohol_industry.recipe.PressingRecipe;
import com.mrpotato.alcohol_industry.recipe.SimpleRecipeSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipeTypes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, AlcoholIndustry.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
        DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, AlcoholIndustry.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<AlcoholBoilingRecipe>> ALCOHOL_BOILING =
        registerType("alcohol_boiling");
    public static final DeferredHolder<RecipeSerializer<?>, SimpleRecipeSerializer<AlcoholBoilingRecipe>> ALCOHOL_BOILING_SERIALIZER =
        SERIALIZERS.register("alcohol_boiling",
            () -> new SimpleRecipeSerializer<>(AlcoholBoilingRecipe.CODEC, AlcoholBoilingRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeType<?>, RecipeType<FermentingRecipe>> FERMENTING =
        registerType("fermenting");
    public static final DeferredHolder<RecipeSerializer<?>, SimpleRecipeSerializer<FermentingRecipe>> FERMENTING_SERIALIZER =
        SERIALIZERS.register("fermenting",
            () -> new SimpleRecipeSerializer<>(FermentingRecipe.CODEC, FermentingRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeType<?>, RecipeType<PressingRecipe>> PRESSING =
        registerType("pressing");
    public static final DeferredHolder<RecipeSerializer<?>, SimpleRecipeSerializer<PressingRecipe>> PRESSING_SERIALIZER =
        SERIALIZERS.register("pressing",
            () -> new SimpleRecipeSerializer<>(PressingRecipe.CODEC, PressingRecipe.STREAM_CODEC));

    private ModRecipeTypes() {
    }

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
        TYPES.register(modEventBus);
    }

    private static <T extends Recipe<?>> DeferredHolder<RecipeType<?>, RecipeType<T>> registerType(String name) {
        return TYPES.register(name, () -> RecipeType.simple(AlcoholIndustry.id(name)));
    }
}
