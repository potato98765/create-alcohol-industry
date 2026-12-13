package com.mrpotato.alcohol_industry.blockentity;

import com.mrpotato.alcohol_industry.fluid.ProcessingFluidHandler;
import com.mrpotato.alcohol_industry.recipe.PressingRecipe;
import com.mrpotato.alcohol_industry.registry.ModBlockEntities;
import com.mrpotato.alcohol_industry.registry.ModRecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class JuicePressBlockEntity extends ProcessingBlockEntity {

    private static final int TANK_CAPACITY = 16000;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            contentsChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return level == null || findRecipe(stack) != null;
        }
    };

    private final FluidTank outputTank = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            contentsChanged();
        }
    };

    private final IFluidHandler fluidHandler = new ProcessingFluidHandler(null, outputTank);

    @Nullable
    private RecipeHolder<PressingRecipe> cachedRecipe;

    public JuicePressBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.JUICE_PRESS.get(), pos, state);
    }

    @Override
    protected void serverTick() {
        ItemStack input = inventory.getStackInSlot(0);
        RecipeHolder<PressingRecipe> recipe = input.isEmpty() ? null : findRecipe(input);
        if (recipe == null || !canOutput(recipe.value())) {
            setRunning(false);
            resetProgress();
            return;
        }

        setRunning(true);
        processingTicks++;
        setChanged();

        if (processingTicks >= recipe.value().getProcessingTime()) {
            inventory.extractItem(0, 1, false);
            outputTank.fill(recipe.value().getResult(), IFluidHandler.FluidAction.EXECUTE);
            processingTicks = 0;
        }
    }

    private boolean canOutput(PressingRecipe recipe) {
        FluidStack result = recipe.getResult();
        return outputTank.fill(result, IFluidHandler.FluidAction.SIMULATE) == result.getAmount();
    }

    @Nullable
    private RecipeHolder<PressingRecipe> findRecipe(ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        if (cachedRecipe != null && cachedRecipe.value().matches(input, level)) {
            return cachedRecipe;
        }
        for (RecipeHolder<PressingRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.PRESSING.get())) {
            if (holder.value().matches(input, level)) {
                cachedRecipe = holder;
                return holder;
            }
        }
        return null;
    }

    public ItemStack insertItem(ItemStack stack, boolean simulate) {
        return inventory.insertItem(0, stack, simulate);
    }

    public boolean canInsert(ItemStack stack) {
        return !stack.isEmpty() && insertItem(stack, true).getCount() < stack.getCount();
    }

    public void dropContents() {
        ItemStack stack = inventory.getStackInSlot(0);
        if (!stack.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
            inventory.setStackInSlot(0, ItemStack.EMPTY);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        outputTank.readFromNBT(registries, tag.getCompound("OutputTank"));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("OutputTank", outputTank.writeToNBT(registries, new CompoundTag()));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.JUICE_PRESS.get(),
            (be, side) -> be.fluidHandler
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            ModBlockEntities.JUICE_PRESS.get(),
            (be, side) -> be.inventory
        );
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.juice_press")
            .withStyle(ChatFormatting.GRAY)));

        ItemStack input = inventory.getStackInSlot(0);
        if (!input.isEmpty()) {
            tooltip.add(indent(2)
                .append(Component.translatable("alcohol_industry.goggles.juice_press.input").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(" "))
                .append(input.getHoverName().copy().withStyle(ChatFormatting.GRAY))
                .append(Component.literal(" " + input.getCount() + " / " + inventory.getSlotLimit(0))
                    .withStyle(ChatFormatting.WHITE)));
            if (running) {
                tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.juice_press.pressing")
                    .withStyle(ChatFormatting.AQUA)));
            }
        } else {
            tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.juice_press.no_input")
                .withStyle(ChatFormatting.DARK_GRAY)));
        }

        FluidStack juice = outputTank.getFluid();
        tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.juice_press.output")
            .withStyle(ChatFormatting.GOLD)));
        if (juice.isEmpty()) {
            tooltip.add(indent(3).append(Component.literal("0 / " + TANK_CAPACITY + " mB").withStyle(ChatFormatting.DARK_GRAY)));
        } else {
            tooltip.add(fluidLine(juice, TANK_CAPACITY));
        }

        return true;
    }
}
