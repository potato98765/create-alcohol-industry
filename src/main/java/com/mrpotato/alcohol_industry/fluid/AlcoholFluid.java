package com.mrpotato.alcohol_industry.fluid;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;

public record AlcoholFluid(
    DeferredHolder<FluidType, GenericAlcoholFluidType> type,
    DeferredHolder<Fluid, FlowingFluid> source,
    DeferredHolder<Fluid, FlowingFluid> flowing,
    DeferredHolder<Block, LiquidBlock> block,
    DeferredHolder<Item, BucketItem> bucket
) {

    public FlowingFluid get() {
        return source.get();
    }
}
