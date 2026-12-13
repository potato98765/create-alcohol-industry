package com.mrpotato.alcohol_industry.block;

import com.mrpotato.alcohol_industry.blockentity.JuicePressBlockEntity;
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

public class JuicePressBlock extends MachineBlock<JuicePressBlockEntity> {

    private static final VoxelShape SHAPE_Z = Shapes.or(
        Block.box(0, 0, 0, 16, 5, 16),
        Block.box(2, 5, 2, 14, 12, 14),
        Block.box(0, 5, 6, 16, 16, 10));
    private static final VoxelShape SHAPE_X = Shapes.or(
        Block.box(0, 0, 0, 16, 5, 16),
        Block.box(2, 5, 2, 14, 12, 14),
        Block.box(6, 5, 0, 10, 16, 16));

    public JuicePressBlock(Properties properties) {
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
        JuicePressBlockEntity be = getBlockEntity(level, pos);
        if (be == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (level.isClientSide) {
            boolean willAct = canInteractWithFluid(level, pos, player, stack, hitResult.getDirection()) || be.canInsert(stack);
            return willAct ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (interactWithFluid(level, pos, player, hand, hitResult.getDirection())) {
            return ItemInteractionResult.SUCCESS;
        }

        if (!stack.isEmpty()) {
            ItemStack remainder = be.insertItem(stack.copy(), false);
            int inserted = stack.getCount() - remainder.getCount();
            if (inserted > 0) {
                if (!player.isCreative()) {
                    stack.shrink(inserted);
                }
                return ItemInteractionResult.SUCCESS;
            }
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void dropContents(JuicePressBlockEntity blockEntity) {
        blockEntity.dropContents();
    }

    @Override
    public Class<JuicePressBlockEntity> getBlockEntityClass() {
        return JuicePressBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends JuicePressBlockEntity> getBlockEntityType() {
        return ModBlockEntities.JUICE_PRESS.get();
    }
}
