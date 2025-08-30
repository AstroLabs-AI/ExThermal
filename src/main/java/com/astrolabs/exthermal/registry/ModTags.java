package com.astrolabs.exthermal.registry;

import com.astrolabs.exthermal.ExThermal;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static final TagKey<Item> SIEVE_MESHES = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":sieve_meshes"));
    // Optional mesh tier gating (future use)
    public static final TagKey<Item> MESH_TIER_STRING   = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/string"));
    public static final TagKey<Item> MESH_TIER_COPPER   = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/copper"));
    public static final TagKey<Item> MESH_TIER_TIN      = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/tin"));
    public static final TagKey<Item> MESH_TIER_INVAR    = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/invar"));
    public static final TagKey<Item> MESH_TIER_SIGNALUM = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/signalum"));
    public static final TagKey<Item> MESH_TIER_ENDERIUM = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/enderium"));
    public static final TagKey<Item> MESH_TIER_FLINT    = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/flint"));
    public static final TagKey<Item> MESH_TIER_IRON     = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/iron"));
    public static final TagKey<Item> MESH_TIER_LEAD     = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/lead"));
    public static final TagKey<Item> MESH_TIER_DIAMOND  = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":mesh_tier/diamond"));

    // Catalyst(s) for sieve
    public static final TagKey<Item> SIEVE_CATALYSTS = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":sieve_catalysts"));

    // Radiation/contamination tags
    public static final TagKey<Item> RADIATION_SAFE_MESHES = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":radiation_safe_meshes"));
    public static final TagKey<Item> CONTAMINATING_INPUTS  = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":contaminating_inputs"));

    // Barrel compostables
    public static final TagKey<Item> COMPOSTABLES = TagKey.create(Registries.ITEM, ResourceLocation.parse(ExThermal.MODID + ":compostables"));
}
