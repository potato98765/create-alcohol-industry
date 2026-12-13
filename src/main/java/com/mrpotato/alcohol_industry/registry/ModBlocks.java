package com.mrpotato.alcohol_industry.registry;

import com.mrpotato.alcohol_industry.AlcoholIndustry;
import com.mrpotato.alcohol_industry.block.AlcoholBoilerBlock;
import com.mrpotato.alcohol_industry.block.FermentationBarrelBlock;
import com.mrpotato.alcohol_industry.block.JuicePressBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(BuiltInRegistries.BLOCK, AlcoholIndustry.MOD_ID);

    public static final DeferredHolder<Block, AlcoholBoilerBlock> ALCOHOL_BOILER =
        BLOCKS.register("alcohol_boiler", () -> new AlcoholBoilerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .sound(SoundType.METAL)
                .strength(5.0F, 6.0F)
                .requiresCorrectToolForDrops()
                .noOcclusion()));

    public static final DeferredHolder<Block, FermentationBarrelBlock> FERMENTATION_BARREL =
        BLOCKS.register("fermentation_barrel", () -> new FermentationBarrelBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .sound(SoundType.WOOD)
                .strength(2.5F)
                .noOcclusion()));

    public static final DeferredHolder<Block, JuicePressBlock> JUICE_PRESS =
        BLOCKS.register("juice_press", () -> new JuicePressBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .sound(SoundType.WOOD)
                .strength(2.5F)
                .noOcclusion()));

    private ModBlocks() {
    }
}
