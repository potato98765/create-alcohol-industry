package com.mrpotato.alcohol_industry.blockentity;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public abstract class ProcessingBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private static final int SYNC_INTERVAL = 5;
    protected static final int PROGRESS_SYNC_INTERVAL = 10;

    protected int processingTicks;
    protected boolean running;

    private boolean syncPending;
    private long lastSyncTime;

    protected ProcessingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }

        serverTick();

        if (syncPending && level.getGameTime() - lastSyncTime >= SYNC_INTERVAL) {
            syncPending = false;
            lastSyncTime = level.getGameTime();
            sendData();
        }
    }

    protected abstract void serverTick();

    protected void markForSync() {
        syncPending = true;
    }

    protected void contentsChanged() {
        setChanged();
        markForSync();
    }

    protected void setRunning(boolean running) {
        if (this.running != running) {
            this.running = running;
            markForSync();
        }
    }

    protected void resetProgress() {
        if (processingTicks != 0) {
            processingTicks = 0;
            setChanged();
            markForSync();
        }
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        processingTicks = tag.getInt("ProcessingTicks");
        running = tag.getBoolean("Running");
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("ProcessingTicks", processingTicks);
        tag.putBoolean("Running", running);
    }

    protected static MutableComponent indent(int level) {
        return Component.literal(" ".repeat(level * 2));
    }

    protected static Component fluidLine(FluidStack fluid, int capacity) {
        return indent(3)
            .append(fluid.getHoverName().copy().withStyle(ChatFormatting.GRAY))
            .append(Component.literal(": " + fluid.getAmount() + " / " + capacity + " mB")
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    protected static Component percentLine(String translationKey, ChatFormatting color, float progress) {
        int percent = (int) (Math.min(progress, 1f) * 100);
        return indent(2)
            .append(Component.translatable(translationKey).withStyle(color))
            .append(Component.literal(" " + percent + "%").withStyle(ChatFormatting.WHITE));
    }
}
