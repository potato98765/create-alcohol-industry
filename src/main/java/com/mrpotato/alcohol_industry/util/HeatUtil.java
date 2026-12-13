package com.mrpotato.alcohol_industry.util;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;

public final class HeatUtil {

    private HeatUtil() {
    }

    public static BlazeBurnerBlock.HeatLevel heatLevelBelow(Level level, BlockPos pos) {
        return BasinBlockEntity.getHeatLevelOf(level.getBlockState(pos.below()));
    }

    public static HeatCondition conditionOf(BlazeBurnerBlock.HeatLevel heatLevel) {
        if (HeatCondition.SUPERHEATED.testBlazeBurner(heatLevel)) {
            return HeatCondition.SUPERHEATED;
        }
        if (HeatCondition.HEATED.testBlazeBurner(heatLevel)) {
            return HeatCondition.HEATED;
        }
        return HeatCondition.NONE;
    }

    public static MutableComponent name(HeatCondition condition) {
        return Component.translatable("alcohol_industry.heat." + condition.getSerializedName());
    }

    public static ChatFormatting chatColor(HeatCondition condition) {
        return switch (condition) {
            case SUPERHEATED -> ChatFormatting.LIGHT_PURPLE;
            case HEATED -> ChatFormatting.YELLOW;
            default -> ChatFormatting.DARK_GRAY;
        };
    }

    public static int argbColor(HeatCondition condition) {
        return switch (condition) {
            case SUPERHEATED -> 0xFFFF55FF;
            case HEATED -> 0xFFFFAA00;
            default -> 0xFF888888;
        };
    }
}
