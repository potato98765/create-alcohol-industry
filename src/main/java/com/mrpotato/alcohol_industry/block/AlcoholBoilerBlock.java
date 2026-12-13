package com.mrpotato.alcohol_industry.block;

import com.mrpotato.alcohol_industry.blockentity.AlcoholBoilerBlockEntity;
import com.mrpotato.alcohol_industry.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AlcoholBoilerBlock extends MachineBlock<AlcoholBoilerBlockEntity> {

    private static final VoxelShape BODY = Shapes.or(
        Block.box(1, 0, 1, 15, 2, 15),
        Block.box(2, 2, 2, 14, 11, 14),
        Block.box(3, 11, 3, 13, 13, 13),
        Block.box(5, 13, 5, 11, 16, 11));
    private static final VoxelShape SHAPE_NORTH = Shapes.or(BODY, Block.box(6, 13, 10, 10, 16, 16));
    private static final VoxelShape SHAPE_SOUTH = Shapes.or(BODY, Block.box(6, 13, 0, 10, 16, 6));
    private static final VoxelShape SHAPE_EAST = Shapes.or(BODY, Block.box(0, 13, 6, 6, 16, 10));
    private static final VoxelShape SHAPE_WEST = Shapes.or(BODY, Block.box(10, 13, 6, 16, 16, 10));

    public AlcoholBoilerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        AlcoholBoilerBlockEntity be = getBlockEntity(level, pos);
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        AlcoholBoilerBlockEntity be = getBlockEntity(level, pos);
        if (be == null || !be.hasItems()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            be.giveItemsTo(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void dropContents(AlcoholBoilerBlockEntity blockEntity) {
        blockEntity.dropContents();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        AlcoholBoilerBlockEntity be = getBlockEntity(level, pos);
        if (be == null || !be.isRunning()) {
            return;
        }

        double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;

        level.addParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, 0.0, 0.04 + random.nextDouble() * 0.02, 0.0);

        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.BUBBLE_POP, x, y - 0.2, z, 0.0, 0.02, 0.0);
        }

        if (random.nextInt(12) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.BLOCKS,
                0.3F, 0.8F + random.nextFloat() * 0.4F, false);
        }
    }

    @Override
    public Class<AlcoholBoilerBlockEntity> getBlockEntityClass() {
        return AlcoholBoilerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AlcoholBoilerBlockEntity> getBlockEntityType() {
        return ModBlockEntities.ALCOHOL_BOILER.get();
    }
}
