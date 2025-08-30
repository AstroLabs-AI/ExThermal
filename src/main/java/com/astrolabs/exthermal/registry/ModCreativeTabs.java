package com.astrolabs.exthermal.registry;

import com.astrolabs.exthermal.ExThermal;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExThermal.MODID);

    public static final RegistryObject<CreativeModeTab> EXTHERMAL_TAB = REGISTER.register("exthermal",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.exthermal"))
                    .icon(() -> new ItemStack(ModItems.SIEVE.get()))
                    .displayItems((params, output) -> {
                        // Hammers
                        output.accept(ModItems.HAMMER_STONE.get());
                        output.accept(ModItems.HAMMER_COPPER.get());
                        output.accept(ModItems.HAMMER_TIN.get());
                        output.accept(ModItems.HAMMER_INVAR.get());
                        output.accept(ModItems.HAMMER_SIGNALUM.get());
                        output.accept(ModItems.HAMMER_ENDERIUM.get());

                        // Tools
                        output.accept(ModItems.CROOK.get());

                        // Meshes
                        output.accept(ModItems.SIEVE_MESH_STRING.get());
                        output.accept(ModItems.SIEVE_MESH_FLINT.get());
                        output.accept(ModItems.SIEVE_MESH_IRON.get());
                        output.accept(ModItems.SIEVE_MESH_LEAD.get());
                        output.accept(ModItems.SIEVE_MESH_DIAMOND.get());
                        output.accept(ModItems.SIEVE_MESH_COPPER.get());
                        output.accept(ModItems.SIEVE_MESH_TIN.get());
                        output.accept(ModItems.SIEVE_MESH_INVAR.get());
                        output.accept(ModItems.SIEVE_MESH_SIGNALUM.get());
                        output.accept(ModItems.SIEVE_MESH_ENDERIUM.get());

                        // Materials
                        output.accept(ModItems.PLANT_FIBER.get());

                        // Catalyst
                        output.accept(ModItems.CERAMIC_FILTER.get());

                        // Blocks
                        output.accept(ModItems.SIEVE.get());
                        output.accept(ModItems.PULVERIZER.get());
                        output.accept(ModItems.ATMOSPHERIC_EXTRACTOR.get());
                        output.accept(ModItems.WOODEN_BARREL.get());
                        output.accept(ModItems.HAND_CRANK.get());
                        output.accept(ModItems.DUST.get());
                        output.accept(ModItems.DEBUG_GENERATOR.get());
                        output.accept(ModItems.COAL_GENERATOR.get());
                    })
                    .build());
}
