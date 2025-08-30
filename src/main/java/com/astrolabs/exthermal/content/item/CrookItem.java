package com.astrolabs.exthermal.content.item;

import com.astrolabs.exthermal.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class CrookItem extends Item {
    public CrookItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean mineBlock(@NotNull ItemStack stack, @NotNull Level level, @NotNull BlockState state, @NotNull BlockPos pos, @NotNull LivingEntity miner) {
        if (!level.isClientSide) {
            boolean triggered = false;
            boolean needsExtraDamage = false;
            if (state.is(Blocks.DEAD_BUSH)) {
                Block.popResource(level, pos, ModItems.PLANT_FIBER.get().getDefaultInstance());
                triggered = true;
                // Dead bushes likely have zero hardness; ensure durability is consumed at least once.
                needsExtraDamage = state.getDestroySpeed(level, pos) == 0.0F;
            } else if (state.is(BlockTags.LEAVES)) {
                var sapling = getSaplingFor(state.getBlock());
                if (sapling != null && level.random.nextFloat() < 0.5f) { // 50% extra sapling
                    Block.popResource(level, pos, new ItemStack(sapling));
                    triggered = true;
                    // Leaves have non-zero hardness; avoid double-damaging.
                    needsExtraDamage = state.getDestroySpeed(level, pos) == 0.0F;
                }
            }
            if (triggered && needsExtraDamage) {
                stack.hurtAndBreak(1, miner, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
            }
        }
        return super.mineBlock(stack, level, state, pos, miner);
    }

    @Override
    public float getDestroySpeed(@NotNull ItemStack stack, @NotNull BlockState state) {
        if (state.is(BlockTags.LEAVES) || state.is(Blocks.DEAD_BUSH)) {
            return 6.0F;
        }
        return super.getDestroySpeed(stack, state);
    }

    private net.minecraft.world.item.Item getSaplingFor(Block block) {
        if (block == Blocks.OAK_LEAVES) return Items.OAK_SAPLING;
        if (block == Blocks.SPRUCE_LEAVES) return Items.SPRUCE_SAPLING;
        if (block == Blocks.BIRCH_LEAVES) return Items.BIRCH_SAPLING;
        if (block == Blocks.JUNGLE_LEAVES) return Items.JUNGLE_SAPLING;
        if (block == Blocks.ACACIA_LEAVES) return Items.ACACIA_SAPLING;
        if (block == Blocks.DARK_OAK_LEAVES) return Items.DARK_OAK_SAPLING;
        if (block == Blocks.MANGROVE_LEAVES) return Items.MANGROVE_PROPAGULE;
        if (block == Blocks.CHERRY_LEAVES) return Items.CHERRY_SAPLING;
        if (block == Blocks.AZALEA_LEAVES) return Items.AZALEA;
        if (block == Blocks.FLOWERING_AZALEA_LEAVES) return Items.FLOWERING_AZALEA;
        return Items.OAK_SAPLING;
    }
}
