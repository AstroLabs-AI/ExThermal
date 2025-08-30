package com.astrolabs.exthermal.registry;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.menu.SieveMenu;
import com.astrolabs.exthermal.content.menu.PulverizerMenu;
import com.astrolabs.exthermal.content.menu.CoalGeneratorMenu;
import com.astrolabs.exthermal.content.menu.AtmosphericExtractorMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ExThermal.MODID);

    public static final RegistryObject<MenuType<SieveMenu>> SIEVE = REGISTER.register("sieve",
            () -> IForgeMenuType.create(SieveMenu::new));

    public static final RegistryObject<MenuType<PulverizerMenu>> PULVERIZER = REGISTER.register("pulverizer",
            () -> IForgeMenuType.create(PulverizerMenu::new));

    public static final RegistryObject<MenuType<AtmosphericExtractorMenu>> ATMOSPHERIC_EXTRACTOR = REGISTER.register("atmospheric_extractor",
            () -> IForgeMenuType.create(AtmosphericExtractorMenu::new));

    public static final RegistryObject<MenuType<CoalGeneratorMenu>> COAL_GENERATOR = REGISTER.register("coal_generator",
            () -> IForgeMenuType.create(CoalGeneratorMenu::new));
}
