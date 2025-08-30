package com.astrolabs.exthermal.registry;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.blockentity.SieveBlockEntity;
import com.astrolabs.exthermal.content.blockentity.PulverizerBlockEntity;
import com.astrolabs.exthermal.content.blockentity.DebugGeneratorBlockEntity;
import com.astrolabs.exthermal.content.blockentity.CoalGeneratorBlockEntity;
import com.astrolabs.exthermal.content.blockentity.AtmosphericExtractorBlockEntity;
import com.astrolabs.exthermal.content.blockentity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ExThermal.MODID);

    public static final RegistryObject<BlockEntityType<SieveBlockEntity>> SIEVE = REGISTER.register("sieve",
            () -> BlockEntityType.Builder.of(SieveBlockEntity::new, ModBlocks.SIEVE.get()).build(null));

    public static final RegistryObject<BlockEntityType<PulverizerBlockEntity>> PULVERIZER = REGISTER.register("pulverizer",
            () -> BlockEntityType.Builder.of(PulverizerBlockEntity::new, ModBlocks.PULVERIZER.get()).build(null));

    public static final RegistryObject<BlockEntityType<AtmosphericExtractorBlockEntity>> ATMOSPHERIC_EXTRACTOR = REGISTER.register("atmospheric_extractor",
            () -> BlockEntityType.Builder.of(AtmosphericExtractorBlockEntity::new, ModBlocks.ATMOSPHERIC_EXTRACTOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<DebugGeneratorBlockEntity>> DEBUG_GENERATOR = REGISTER.register("debug_generator",
            () -> BlockEntityType.Builder.of(DebugGeneratorBlockEntity::new, ModBlocks.DEBUG_GENERATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<CoalGeneratorBlockEntity>> COAL_GENERATOR = REGISTER.register("coal_generator",
            () -> BlockEntityType.Builder.of(CoalGeneratorBlockEntity::new, ModBlocks.COAL_GENERATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<BarrelBlockEntity>> BARREL = REGISTER.register("barrel",
            () -> BlockEntityType.Builder.of(BarrelBlockEntity::new, ModBlocks.WOODEN_BARREL.get()).build(null));
}
