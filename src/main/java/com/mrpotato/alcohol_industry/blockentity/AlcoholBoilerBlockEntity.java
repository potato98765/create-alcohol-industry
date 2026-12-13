package com.mrpotato.alcohol_industry.blockentity;

import com.mrpotato.alcohol_industry.fluid.ProcessingFluidHandler;
import com.mrpotato.alcohol_industry.recipe.AlcoholBoilingRecipe;
import com.mrpotato.alcohol_industry.recipe.BoilingRecipeInput;
import com.mrpotato.alcohol_industry.registry.ModBlockEntities;
import com.mrpotato.alcohol_industry.registry.ModRecipeTypes;
import com.mrpotato.alcohol_industry.util.HeatUtil;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class AlcoholBoilerBlockEntity extends ProcessingBlockEntity {

    private static final int TANK_CAPACITY = 4000;
    private static final int RECIPE_RECHECK_INTERVAL = 20;

    private final ItemStackHandler inventory = new ItemStackHandler(AlcoholBoilingRecipe.MAX_INGREDIENTS) {
        @Override
        protected void onContentsChanged(int slot) {
            contentsChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return canAccept(slot, stack);
        }
    };

    private final FluidTank inputTank = new FluidTank(TANK_CAPACITY) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return isValidInputFluid(stack);
        }

        @Override
        protected void onContentsChanged() {
            contentsChanged();
        }
    };

    private final FluidTank outputTank = new FluidTank(TANK_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            contentsChanged();
        }
    };

    private final IFluidHandler fluidHandler = new ProcessingFluidHandler(inputTank, outputTank);

    @Nullable
    private RecipeHolder<AlcoholBoilingRecipe> currentRecipe;
    @Nullable
    private ResourceLocation savedRecipeId;
    private int requiredTicks;
    private boolean recipeDirty = true;

    public AlcoholBoilerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALCOHOL_BOILER.get(), pos, state);
    }

    @Override
    protected void contentsChanged() {
        super.contentsChanged();
        recipeDirty = true;
    }

    @Override
    protected void serverTick() {
        if (savedRecipeId != null) {
            restoreSavedRecipe();
        }
        if (recipeDirty || level.getGameTime() % RECIPE_RECHECK_INTERVAL == 0) {
            recipeDirty = false;
            updateRecipe();
        }

        if (currentRecipe == null) {
            setRunning(false);
            resetProgress();
            return;
        }

        AlcoholBoilingRecipe recipe = currentRecipe.value();
        if (!recipe.getRequiredHeat().testBlazeBurner(HeatUtil.heatLevelBelow(level, worldPosition))) {
            setRunning(false);
            return;
        }

        setRunning(true);
        processingTicks++;
        setChanged();
        if (processingTicks % PROGRESS_SYNC_INTERVAL == 0) {
            markForSync();
        }

        if (processingTicks >= recipe.getProcessingTime()) {
            if (canProcess(recipe)) {
                finishRecipe(recipe);
            }
            processingTicks = 0;
            recipeDirty = true;
            markForSync();
        }
    }

    @SuppressWarnings("unchecked")
    private void restoreSavedRecipe() {
        level.getRecipeManager().byKey(savedRecipeId)
            .filter(holder -> holder.value() instanceof AlcoholBoilingRecipe)
            .ifPresent(holder -> {
                currentRecipe = (RecipeHolder<AlcoholBoilingRecipe>) holder;
                requiredTicks = currentRecipe.value().getProcessingTime();
            });
        savedRecipeId = null;
    }

    private void updateRecipe() {
        if (currentRecipe != null && canProcess(currentRecipe.value())) {
            return;
        }

        RecipeHolder<AlcoholBoilingRecipe> found = null;
        for (RecipeHolder<AlcoholBoilingRecipe> holder : recipes()) {
            if (canProcess(holder.value())) {
                found = holder;
                break;
            }
        }

        if (found != currentRecipe) {
            currentRecipe = found;
            requiredTicks = found == null ? 0 : found.value().getProcessingTime();
            processingTicks = 0;
            setChanged();
            markForSync();
        }
    }

    private boolean canProcess(AlcoholBoilingRecipe recipe) {
        return recipe.matches(new BoilingRecipeInput(slotContents(), inputTank.getFluid()), level) && canOutput(recipe);
    }

    private boolean canOutput(AlcoholBoilingRecipe recipe) {
        FluidStack result = recipe.getFluidResult();
        return outputTank.fill(result, IFluidHandler.FluidAction.SIMULATE) == result.getAmount();
    }

    private void finishRecipe(AlcoholBoilingRecipe recipe) {
        int[] slots = recipe.assignIngredients(slotContents());
        if (slots == null) {
            return;
        }

        recipe.getFluidIngredient().ifPresent(fluid -> inputTank.drain(fluid.amount(), IFluidHandler.FluidAction.EXECUTE));
        for (int slot : slots) {
            inventory.extractItem(slot, 1, false);
        }
        outputTank.fill(recipe.getFluidResult(), IFluidHandler.FluidAction.EXECUTE);

        level.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    private List<ItemStack> slotContents() {
        List<ItemStack> items = new ArrayList<>(inventory.getSlots());
        for (int i = 0; i < inventory.getSlots(); i++) {
            items.add(inventory.getStackInSlot(i));
        }
        return items;
    }

    private List<RecipeHolder<AlcoholBoilingRecipe>> recipes() {
        return level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.ALCOHOL_BOILING.get());
    }

    private boolean isValidInputFluid(FluidStack stack) {
        if (level == null) {
            return true;
        }
        for (RecipeHolder<AlcoholBoilingRecipe> holder : recipes()) {
            if (holder.value().acceptsInputFluid(stack)) {
                return true;
            }
        }
        return false;
    }

    private boolean canAccept(int slot, ItemStack stack) {
        if (level == null) {
            return true;
        }

        List<ItemStack> contents = new ArrayList<>();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack existing = inventory.getStackInSlot(i);
            if (existing.isEmpty()) {
                continue;
            }
            if (i != slot && ItemStack.isSameItemSameComponents(existing, stack)) {
                return false;
            }
            contents.add(existing);
        }
        contents.add(stack);

        for (RecipeHolder<AlcoholBoilingRecipe> holder : recipes()) {
            if (contents.stream().allMatch(holder.value()::isUsable)) {
                return true;
            }
        }
        return false;
    }

    public ItemStack insertItem(ItemStack stack, boolean simulate) {
        ItemStack remainder = stack;
        for (int i = 0; i < inventory.getSlots() && !remainder.isEmpty(); i++) {
            remainder = inventory.insertItem(i, remainder, simulate);
        }
        return remainder;
    }

    public boolean canInsert(ItemStack stack) {
        return !stack.isEmpty() && insertItem(stack, true).getCount() < stack.getCount();
    }

    public boolean hasItems() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public void giveItemsTo(Player player) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack extracted = inventory.extractItem(i, inventory.getStackInSlot(i).getCount(), false);
            if (!extracted.isEmpty()) {
                player.getInventory().placeItemBackInInventory(extracted);
            }
        }
    }

    public void dropContents() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    public float getProcessingProgress() {
        return requiredTicks > 0 ? (float) processingTicks / requiredTicks : 0f;
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        inputTank.readFromNBT(registries, tag.getCompound("InputTank"));
        outputTank.readFromNBT(registries, tag.getCompound("OutputTank"));
        requiredTicks = tag.getInt("RequiredTicks");
        if (!clientPacket && tag.contains("Recipe")) {
            savedRecipeId = ResourceLocation.tryParse(tag.getString("Recipe"));
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("InputTank", inputTank.writeToNBT(registries, new CompoundTag()));
        tag.put("OutputTank", outputTank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("RequiredTicks", requiredTicks);
        if (!clientPacket && currentRecipe != null) {
            tag.putString("Recipe", currentRecipe.id().toString());
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            ModBlockEntities.ALCOHOL_BOILER.get(),
            (be, side) -> side != Direction.DOWN ? be.inventory : null
        );
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            ModBlockEntities.ALCOHOL_BOILER.get(),
            (be, side) -> be.fluidHandler
        );
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.alcohol_boiler")
            .withStyle(ChatFormatting.GRAY)));

        FluidStack inputFluid = inputTank.getFluid();
        if (!inputFluid.isEmpty()) {
            tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.alcohol_boiler.input")
                .withStyle(ChatFormatting.GOLD)));
            tooltip.add(fluidLine(inputFluid, inputTank.getCapacity()));
        } else {
            tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.alcohol_boiler.input_empty")
                .withStyle(ChatFormatting.DARK_GRAY)));
        }

        FluidStack outputFluid = outputTank.getFluid();
        if (!outputFluid.isEmpty()) {
            tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.alcohol_boiler.output")
                .withStyle(ChatFormatting.GREEN)));
            tooltip.add(fluidLine(outputFluid, outputTank.getCapacity()));
        } else {
            tooltip.add(indent(2).append(Component.translatable("alcohol_industry.goggles.alcohol_boiler.output_empty")
                .withStyle(ChatFormatting.DARK_GRAY)));
        }

        if (running) {
            tooltip.add(percentLine("alcohol_industry.goggles.alcohol_boiler.processing", ChatFormatting.AQUA, getProcessingProgress()));
        }

        HeatCondition heat = HeatUtil.conditionOf(HeatUtil.heatLevelBelow(level, worldPosition));
        ChatFormatting heatColor = HeatUtil.chatColor(heat);
        tooltip.add(indent(2)
            .append(Component.translatable("alcohol_industry.goggles.alcohol_boiler.heat").withStyle(heatColor))
            .append(Component.literal(" "))
            .append(HeatUtil.name(heat).withStyle(heatColor)));

        return true;
    }
}
