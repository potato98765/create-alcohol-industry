package com.mrpotato.alcohol_industry.registry;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.fluid.AlcoholFluid;
import com.mrpotato.alcohol_industry.fluid.GenericAlcoholFluidType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES =
        DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, AlcoholIndustry.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
        DeferredRegister.create(BuiltInRegistries.FLUID, AlcoholIndustry.MOD_ID);

    private static final List<AlcoholFluid> ALL = new ArrayList<>();

    public static final AlcoholFluid ALCOHOL_BASE          = register("alcohol_base_fluid",    "alcohol_base_bucket",          "alcohol_base",          0xFFFFFFFF, 900,  1200, 300);
    public static final AlcoholFluid BEER                  = register("beer",                  "beer_bucket",                  "beer",                  0xFFFFFFFF, 1010, 1400, 280);
    public static final AlcoholFluid VODKA                 = register("vodka",                 "vodka_bucket",                 "vodka",                 0xFFFFFFFF, 950,  1000, 293);
    public static final AlcoholFluid WHISKEY               = register("whiskey",               "whiskey_bucket",               "whiskey",               0xFFFFFFFF, 950,  1300, 295);
    public static final AlcoholFluid TEQUILA               = register("tequila",               "tequila_bucket",               "tequila",               0xFFFFFFFF, 945,  1100, 298);
    public static final AlcoholFluid APPLE_JUICE           = register("apple_juice",           "apple_juice_bucket",           "apple_juice",           0xFFFFFFFF, 1020, 1500, 298);
    public static final AlcoholFluid FERMENTED_APPLE_JUICE = register("fermented_apple_juice", "fermented_apple_juice_bucket", "fermented_apple_juice", 0xFFFFFFFF, 1015, 1450, 298);
    public static final AlcoholFluid RUM                   = register("rum",                   "rum_bucket",                   "rum",                   0xFFFFFFFF, 960,  1300, 295);
    public static final AlcoholFluid CIDER                 = register("cider",                 "cider_bucket",                 "cider",                 0xFFFFFFFF, 1005, 1100, 298);
    public static final AlcoholFluid APPLE_WINE            = register("apple_wine",            "apple_wine_bucket",            "wine",                  0xFFFFFFFF, 990,  1200, 298);

    private ModFluids() {
    }

    public static List<AlcoholFluid> all() {
        return Collections.unmodifiableList(ALL);
    }

    private static AlcoholFluid register(String name, String bucketName, String textureBase,
                                         int tintColor, int density, int viscosity, int temperature) {
        BaseFlowingFluid.Properties[] properties = new BaseFlowingFluid.Properties[1];

        DeferredHolder<FluidType, GenericAlcoholFluidType> type = FLUID_TYPES.register(name,
            () -> new GenericAlcoholFluidType(textureBase, tintColor, density, viscosity, temperature));
        DeferredHolder<Fluid, FlowingFluid> source = FLUIDS.register(name,
            () -> new BaseFlowingFluid.Source(properties[0]));
        DeferredHolder<Fluid, FlowingFluid> flowing = FLUIDS.register(name + "_flowing",
            () -> new BaseFlowingFluid.Flowing(properties[0]));
        DeferredHolder<Block, LiquidBlock> block = ModBlocks.BLOCKS.register(name + "_block",
            () -> new LiquidBlock(source.get(), liquidBlockProperties()));
        DeferredHolder<Item, BucketItem> bucket = ModItems.ITEMS.register(bucketName,
            () -> new BucketItem(source.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

        properties[0] = new BaseFlowingFluid.Properties(type, source, flowing).bucket(bucket).block(block);

        AlcoholFluid fluid = new AlcoholFluid(type, source, flowing, block, bucket);
        ALL.add(fluid);
        return fluid;
    }

    private static BlockBehaviour.Properties liquidBlockProperties() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.WATER)
            .replaceable()
            .noCollission()
            .strength(100.0F)
            .pushReaction(PushReaction.DESTROY)
            .noLootTable()
            .liquid();
    }
}
