package com.astrolabs.exthermal.registry;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.recipe.SieveRecipe;
import com.astrolabs.exthermal.content.recipe.PulverizerRecipe;
import com.astrolabs.exthermal.content.recipe.AtmosphericExtractorRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTER = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ExThermal.MODID);

    public static final RegistryObject<RecipeSerializer<SieveRecipe>> SIEVING = REGISTER.register("sieving", SieveRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<PulverizerRecipe>> PULVERIZING = REGISTER.register("pulverizing", PulverizerRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<AtmosphericExtractorRecipe>> ATMOSPHERIC_EXTRACTING = REGISTER.register("atmospheric_extracting", AtmosphericExtractorRecipe.Serializer::new);
}
