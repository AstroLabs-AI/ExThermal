package com.astrolabs.exthermal.client;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.client.screen.SieveScreen;
import com.astrolabs.exthermal.client.screen.PulverizerScreen;
import com.astrolabs.exthermal.client.screen.CoalGeneratorScreen;
import com.astrolabs.exthermal.client.screen.AtmosphericExtractorScreen;
import com.astrolabs.exthermal.registry.ModMenuTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ExThermal.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.SIEVE.get(), SieveScreen::new);
            MenuScreens.register(ModMenuTypes.PULVERIZER.get(), PulverizerScreen::new);
            MenuScreens.register(ModMenuTypes.ATMOSPHERIC_EXTRACTOR.get(), AtmosphericExtractorScreen::new);
            MenuScreens.register(ModMenuTypes.COAL_GENERATOR.get(), CoalGeneratorScreen::new);
        });
    }
}
