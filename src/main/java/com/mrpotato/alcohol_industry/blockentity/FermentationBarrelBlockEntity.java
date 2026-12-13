package com.mrpotato.alcohol_industry.blockentity;

import com.mrpotato.alcohol_industry.recipe.FermentingRecipe;
import com.mrpotato.alcohol_industry.recipe.FluidRecipeInput;
import com.mrpotato.alcohol_industry.registry.ModBlockEntities;
import com.mrpotato.alcohol_industry.registry.ModRecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FermentationBarrelBlockEntity extends ProcessingBlockEntity {

    public static final int TANK_CAPACITY = 4000;
    public static final int MIN_FERMENT_AMOUNT = 100;

    private final FluidTank tank = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            contentsChanged();
        }
    };

    @Nullable
    private RecipeHolder<FermentingRecipe> cachedRecipe;
    private Fluid trackedFluid = Fluids.EMPTY;
    private int trackedAmount;

    public FermentationBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERMENTATION_BARREL.get(), pos, state);
    }

    @Override
    protected void serverTick() {
        FluidStack fluid = tank.getFluid();
        int amount = fluid.getAmount();

        if (fluid.getFluid() != trackedFluid) {
            processingTicks = 0;
        } else if (amount > trackedAmount && trackedAmount > 0) {
            processingTicks = (int) ((long) processingTicks * trackedAmount / amount);
        }
        trackedFluid = fluid.getFluid();
        trackedAmount = amount;

        RecipeHolder<FermentingRecipe> recipe = amount >= MIN_FERMENT_AMOUNT ? findRecipe(fluid) : null;
        if (recipe == null) {
            setRunning(false);
            resetProgress();
            return;
        }

        setRunning(true);
        processingTicks++;
        setChanged();
        if (processingTicks % PROGRESS_SYNC_INTERVAL == 0) {
            markForSync();
        }

        if (processingTicks >= recipe.value().getProcessingTime()) {
            Fluid result = recipe.value().getResult();
            tank.setFluid(new FluidStack(result, amount));
            trackedFluid = result;
            processingTicks = 0;
            contentsChanged();
        }
    }

    @Nullable
    private RecipeHolder<FermentingRecipe> findRecipe(FluidStack fluid) {
        if (level == null || fluid.isEmpty()) {
            return null;
        }
        FluidRecipeInput input = new FluidRecipeInput(fluid);
        if (cachedRecipe != null && cachedRecipe.value().matches(input, level)) {
            return cachedRecipe;
        }
        for (RecipeHolder<FermentingRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.FERMENTING.get())) {
            if (holder.value().matches(input, level)) {
                cachedRecipe = holder;
                return holder;
            }
        }
        return null;
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        trackedFluid = tank.getFluid().getFluid();
        trackedAmount = tank.getFluidAmount();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.FERMENTATION_BARREL.get(),
            (be, side) -> be.tank
        );
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.fermentation_barrel")
            .withStyle(ChatFormatting.GRAY)));

        FluidStack fluid = tank.getFluid();
        if (fluid.isEmpty()) {
            tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.fermentation_barrel.empty")
                .withStyle(ChatFormatting.DARK_GRAY)));
            return true;
        }

        tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.fermentation_barrel.contents")
            .withStyle(ChatFormatting.GOLD)));
        tooltip.add(fluidLine(fluid, tank.getCapacity()));

        RecipeHolder<FermentingRecipe> recipe = findRecipe(fluid);
        if (recipe != null) {
            float progress = (float) processingTicks / recipe.value().getProcessingTime();
            tooltip.add(percentLine("alcohol_industry.goggles.fermentation_barrel.fermenting", ChatFormatting.AQUA, progress));
            Component resultName = new FluidStack(recipe.value().getResult(), 1).getHoverName();
            tooltip.add(indent(3).append(Component.translatable("alcohol_industry.goggles.fermentation_barrel.result", resultName)
                .withStyle(ChatFormatting.GRAY)));
            if (fluid.getAmount() < MIN_FERMENT_AMOUNT) {
                tooltip.add(indent(3).append(Component.translatable("alcohol_industry.goggles.fermentation_barrel.too_little", MIN_FERMENT_AMOUNT)
                    .withStyle(ChatFormatting.RED)));
            }
        }

        return true;
    }
}
