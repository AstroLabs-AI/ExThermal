package com.astrolabs.exthermal.content.block;

import com.astrolabs.exthermal.content.blockentity.SieveBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HandCrankBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public HandCrankBlock(@NotNull BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (!level.isClientSide) {
            // Prefer the block in front of the crank for FE injection, then other sides, then behind
            Direction facing = state.getValue(FACING);
            BlockPos front = pos.relative(facing);
            if (tryFeedEnergy(level, front, facing.getOpposite(), FE_PER_CLICK)) {
                return InteractionResult.CONSUME;
            }
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (dir == facing) continue;
                if (tryFeedEnergy(level, pos.relative(dir), dir.getOpposite(), FE_PER_CLICK)) {
                    return InteractionResult.CONSUME;
                }
            }
            if (tryFeedEnergy(level, pos.relative(facing.getOpposite()), facing, FE_PER_CLICK)) {
                return InteractionResult.CONSUME;
            }

            // Fallback: direct manual-tick integration with Sieve if present
            SieveBlockEntity sieve = getSieve(level, front);
            if (sieve == null) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    if (dir == facing) continue;
                    sieve = getSieve(level, pos.relative(dir));
                    if (sieve != null) break;
                }
            }
            if (sieve == null) {
                sieve = getSieve(level, pos.relative(facing.getOpposite()));
            }
            if (sieve != null) {
                sieve.addManualTicks(2);
                sieve.setChanged();
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private @Nullable SieveBlockEntity getSieve(@NotNull Level level, @NotNull BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof SieveBlockEntity be) {
            return be;
        }
        return null;
    }

    @Override
    public @NotNull BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public @NotNull BlockState mirror(@NotNull BlockState state, @NotNull Mirror mirror) {
        Direction newFacing = mirror.mirror(state.getValue(FACING));
        return state.setValue(FACING, newFacing);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(@NotNull BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(@NotNull StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }
    private static final int FE_PER_CLICK = 40;

    private boolean tryFeedEnergy(@NotNull Level level, @NotNull BlockPos at, @NotNull Direction side, int amount) {
        BlockEntity be = level.getBlockEntity(at);
        if (be == null) return false;
        // Try specific side first
        boolean fed = be.getCapability(ForgeCapabilities.ENERGY, side)
                .map(storage -> storage.receiveEnergy(amount, false))
                .orElse(0) > 0;
        if (fed) return true;
        // Fallback: try without specifying a side
        return be.getCapability(ForgeCapabilities.ENERGY, null)
                .map(storage -> storage.receiveEnergy(amount, false))
                .orElse(0) > 0;
    }
}
