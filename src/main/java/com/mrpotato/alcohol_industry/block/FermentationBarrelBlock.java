package com.mrpotato.alcohol_industry.block;

import com.mrpotato.alcohol_industry.blockentity.FermentationBarrelBlockEntity;
import com.mrpotato.alcohol_industry.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FermentationBarrelBlock extends MachineBlock<FermentationBarrelBlockEntity> {

    private static final VoxelShape SHAPE_Z = Shapes.or(
        Block.box(1, 2, 1, 15, 16, 15),
        Block.box(1, 0, 2, 15, 2, 5),
        Block.box(1, 0, 11, 15, 2, 14));
    private static final VoxelShape SHAPE_X = Shapes.or(
        Block.box(1, 2, 1, 15, 16, 15),
        Block.box(2, 0, 1, 5, 2, 15),
        Block.box(11, 0, 1, 14, 2, 15));

    public FermentationBarrelBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction.Axis axis = state.getValue(FACING).getAxis();
        return axis == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        boolean acted = level.isClientSide
            ? canInteractWithFluid(level, pos, player, stack, hitResult.getDirection())
            : interactWithFluid(level, pos, player, hand, hitResult.getDirection());
        return acted ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public Class<FermentationBarrelBlockEntity> getBlockEntityClass() {
        return FermentationBarrelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FermentationBarrelBlockEntity> getBlockEntityType() {
        return ModBlockEntities.FERMENTATION_BARREL.get();
    }
}
