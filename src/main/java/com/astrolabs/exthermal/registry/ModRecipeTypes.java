package com.astrolabs.exthermal.registry;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.recipe.SieveRecipe;
import com.astrolabs.exthermal.content.recipe.PulverizerRecipe;
import com.astrolabs.exthermal.content.recipe.AtmosphericExtractorRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> REGISTER = DeferredRegister.create(Registries.RECIPE_TYPE, ExThermal.MODID);

    public static final RegistryObject<RecipeType<SieveRecipe>> SIEVING = REGISTER.register("sieving", () -> new RecipeType<SieveRecipe>() {
        public String toString() { return ExThermal.MODID + ":sieving"; }
    });

    public static final RegistryObject<RecipeType<PulverizerRecipe>> PULVERIZING = REGISTER.register("pulverizing", () -> new RecipeType<PulverizerRecipe>() {
        public String toString() { return ExThermal.MODID + ":pulverizing"; }
    });

    public static final RegistryObject<RecipeType<AtmosphericExtractorRecipe>> ATMOSPHERIC_EXTRACTING = REGISTER.register("atmospheric_extracting", () -> new RecipeType<AtmosphericExtractorRecipe>() {
        public String toString() { return ExThermal.MODID + ":atmospheric_extracting"; }
    });
}
