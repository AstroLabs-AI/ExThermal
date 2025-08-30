package com.astrolabs.exthermal.registry;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.item.HammerItem;
import com.astrolabs.exthermal.content.item.CrookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> REGISTER = DeferredRegister.create(ForgeRegistries.ITEMS, ExThermal.MODID);

    // Block Items
    public static final RegistryObject<Item> SIEVE = REGISTER.register("sieve",
            () -> new BlockItem(ModBlocks.SIEVE.get(), new Item.Properties()));

    public static final RegistryObject<Item> PULVERIZER = REGISTER.register("pulverizer",
            () -> new BlockItem(ModBlocks.PULVERIZER.get(), new Item.Properties()));

    public static final RegistryObject<Item> ATMOSPHERIC_EXTRACTOR = REGISTER.register("atmospheric_extractor",
            () -> new BlockItem(ModBlocks.ATMOSPHERIC_EXTRACTOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> DUST = REGISTER.register("dust",
            () -> new BlockItem(ModBlocks.DUST.get(), new Item.Properties()));

    public static final RegistryObject<Item> DEBUG_GENERATOR = REGISTER.register("debug_generator",
            () -> new BlockItem(ModBlocks.DEBUG_GENERATOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> COAL_GENERATOR = REGISTER.register("coal_generator",
            () -> new BlockItem(ModBlocks.COAL_GENERATOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> WOODEN_BARREL = REGISTER.register("wooden_barrel",
            () -> new BlockItem(ModBlocks.WOODEN_BARREL.get(), new Item.Properties()));

    public static final RegistryObject<Item> HAND_CRANK = REGISTER.register("hand_crank",
            () -> new BlockItem(ModBlocks.HAND_CRANK.get(), new Item.Properties()));

    public static final RegistryObject<Item> SIEVE_MESH_STRING = REGISTER.register("sieve_mesh_string",
            () -> new Item(new Item.Properties()));

    // Materials
    public static final RegistryObject<Item> PLANT_FIBER = REGISTER.register("plant_fiber",
            () -> new Item(new Item.Properties()));

    // Additional mesh tiers (nuclear/wasteland progression)
    public static final RegistryObject<Item> SIEVE_MESH_FLINT = REGISTER.register("sieve_mesh_flint",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SIEVE_MESH_IRON = REGISTER.register("sieve_mesh_iron",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SIEVE_MESH_LEAD = REGISTER.register("sieve_mesh_lead",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SIEVE_MESH_DIAMOND = REGISTER.register("sieve_mesh_diamond",
            () -> new Item(new Item.Properties()));

    // Mesh tiers (Thermal themed)
    public static final RegistryObject<Item> SIEVE_MESH_COPPER = REGISTER.register("sieve_mesh_copper",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SIEVE_MESH_TIN = REGISTER.register("sieve_mesh_tin",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SIEVE_MESH_INVAR = REGISTER.register("sieve_mesh_invar",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SIEVE_MESH_SIGNALUM = REGISTER.register("sieve_mesh_signalum",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SIEVE_MESH_ENDERIUM = REGISTER.register("sieve_mesh_enderium",
            () -> new Item(new Item.Properties()));

    // Hammers (Thermal themed)
    public static final RegistryObject<Item> HAMMER_COPPER = REGISTER.register("hammer_copper",
            () -> new HammerItem(new Item.Properties().stacksTo(1).durability(250)));
    public static final RegistryObject<Item> HAMMER_TIN = REGISTER.register("hammer_tin",
            () -> new HammerItem(new Item.Properties().stacksTo(1).durability(275)));
    public static final RegistryObject<Item> HAMMER_INVAR = REGISTER.register("hammer_invar",
            () -> new HammerItem(new Item.Properties().stacksTo(1).durability(600)));
    public static final RegistryObject<Item> HAMMER_SIGNALUM = REGISTER.register("hammer_signalum",
            () -> new HammerItem(new Item.Properties().stacksTo(1).durability(900)));
    public static final RegistryObject<Item> HAMMER_ENDERIUM = REGISTER.register("hammer_enderium",
            () -> new HammerItem(new Item.Properties().stacksTo(1).durability(1500)));
    public static final RegistryObject<Item> HAMMER_STONE = REGISTER.register("hammer_stone",
            () -> new HammerItem(new Item.Properties().stacksTo(1).durability(128)));

    // Tools
    public static final RegistryObject<Item> CROOK = REGISTER.register("crook",
            () -> new CrookItem(new Item.Properties().stacksTo(1).durability(128)));

    // Sieve catalyst
    public static final RegistryObject<Item> CERAMIC_FILTER = REGISTER.register("ceramic_filter",
            () -> new Item(new Item.Properties()));
}
