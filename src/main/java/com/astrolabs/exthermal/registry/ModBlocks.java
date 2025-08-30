package com.astrolabs.exthermal.registry;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.block.SieveBlock;
import com.astrolabs.exthermal.content.block.PulverizerBlock;
import com.astrolabs.exthermal.content.block.DebugGeneratorBlock;
import com.astrolabs.exthermal.content.block.CoalGeneratorBlock;
import com.astrolabs.exthermal.content.block.AtmosphericExtractorBlock;
import com.astrolabs.exthermal.content.block.BarrelBlock;
import com.astrolabs.exthermal.content.block.HandCrankBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCKS, ExThermal.MODID);

    public static final RegistryObject<Block> SIEVE = REGISTER.register("sieve",
            () -> new SieveBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 6.0F)));

    public static final RegistryObject<Block> PULVERIZER = REGISTER.register("pulverizer",
            () -> new PulverizerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 6.0F)));

    public static final RegistryObject<Block> ATMOSPHERIC_EXTRACTOR = REGISTER.register("atmospheric_extractor",
            () -> new AtmosphericExtractorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 6.0F)));

    public static final RegistryObject<Block> DUST = REGISTER.register("dust",
            () -> new FallingBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.2F)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> DEBUG_GENERATOR = REGISTER.register("debug_generator",
            () -> new DebugGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 6.0F)));

    public static final RegistryObject<Block> COAL_GENERATOR = REGISTER.register("coal_generator",
            () -> new CoalGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 6.0F)));

    public static final RegistryObject<Block> WOODEN_BARREL = REGISTER.register("wooden_barrel",
            () -> new BarrelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.5F, 3.0F)
                    .noOcclusion()));

    public static final RegistryObject<Block> HAND_CRANK = REGISTER.register("hand_crank",
            () -> new HandCrankBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.5F, 3.0F)
                    .noOcclusion()));
}
