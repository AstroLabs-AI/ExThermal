package com.astrolabs.exthermal;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import com.astrolabs.exthermal.registry.ModCreativeTabs;
import com.astrolabs.exthermal.registry.ModBlocks;
import com.astrolabs.exthermal.registry.ModItems;
import com.astrolabs.exthermal.registry.ModBlockEntities;
import com.astrolabs.exthermal.registry.ModRecipeSerializers;
import com.astrolabs.exthermal.registry.ModRecipeTypes;
import com.astrolabs.exthermal.registry.ModMenuTypes;
import com.astrolabs.exthermal.registry.ModConfigs;

@Mod(ExThermal.MODID)
public class ExThermal {
    public static final String MODID = "exthermal";

    @SuppressWarnings("removal")
    public ExThermal() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModConfigs.SPEC);
        ModBlocks.REGISTER.register(modEventBus);
        ModItems.REGISTER.register(modEventBus);
        ModBlockEntities.REGISTER.register(modEventBus);
        ModRecipeSerializers.REGISTER.register(modEventBus);
        ModRecipeTypes.REGISTER.register(modEventBus);
        ModMenuTypes.REGISTER.register(modEventBus);
        ModCreativeTabs.REGISTER.register(modEventBus);
    }
}
