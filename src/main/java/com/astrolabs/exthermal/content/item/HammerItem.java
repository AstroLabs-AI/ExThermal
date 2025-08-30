package com.astrolabs.exthermal.content.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import com.astrolabs.exthermal.registry.ModBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

public class HammerItem extends Item {
    public HammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        BlockState result = null;
        // Wasteland integration: wasteland stone -> cobblestone (no hard dependency)
        Block wastelandBlock = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("wasteland", "wasteland_block"));
        if (wastelandBlock != null && state.is(wastelandBlock)) {
            result = Blocks.COBBLESTONE.defaultBlockState();
        } else if (state.is(Blocks.COBBLESTONE) || state.is(Blocks.STONE)) {
            result = Blocks.GRAVEL.defaultBlockState();
        } else if (state.is(Blocks.GRAVEL)) {
            result = Blocks.SAND.defaultBlockState();
        } else if (state.is(Blocks.SAND)) {
            result = ModBlocks.DUST.get().defaultBlockState();
        }

        if (result == null) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            level.setBlock(pos, result, 3);
            if (context.getPlayer() != null) {
                context.getItemInHand().hurtAndBreak(1, context.getPlayer(), p -> p.broadcastBreakEvent(context.getHand()));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
