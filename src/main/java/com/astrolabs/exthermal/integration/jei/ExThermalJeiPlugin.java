package com.astrolabs.exthermal.integration.jei;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.client.screen.SieveScreen;
import com.astrolabs.exthermal.client.screen.PulverizerScreen;
import com.astrolabs.exthermal.client.screen.AtmosphericExtractorScreen;
import com.astrolabs.exthermal.integration.jei.category.SieveRecipeCategory;
import com.astrolabs.exthermal.integration.jei.category.PulverizerRecipeCategory;
import com.astrolabs.exthermal.integration.jei.category.AtmosphericExtractorRecipeCategory;
import com.astrolabs.exthermal.integration.jei.category.BarrelRecipeCategory;
import com.astrolabs.exthermal.registry.ModItems;
import com.astrolabs.exthermal.registry.ModRecipeTypes;
import com.astrolabs.exthermal.registry.ModTags;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;
import mezz.jei.api.constants.VanillaTypes;
import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class ExThermalJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(ExThermal.MODID, "jei_plugin");

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new SieveRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new PulverizerRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AtmosphericExtractorRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new BarrelRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        var mc = Minecraft.getInstance();
        var level = mc.level;
        if (level == null) {
            return; // no world yet
        }
        var manager = level.getRecipeManager();
        var sieveRecipes = manager.getAllRecipesFor(ModRecipeTypes.SIEVING.get());
        registration.addRecipes(SieveRecipeCategory.RECIPE_TYPE, sieveRecipes);

        // Ingredient info: show mesh gating/progression when hovering meshes in JEI
        registration.addIngredientInfo(
                new ItemStack(ModItems.SIEVE_MESH_STRING.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.sieve.mesh.gating.header"),
                Component.translatable("jei.exthermal.sieve.mesh.gating.string")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.SIEVE_MESH_COPPER.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.sieve.mesh.gating.header"),
                Component.translatable("jei.exthermal.sieve.mesh.gating.copper")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.SIEVE_MESH_TIN.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.sieve.mesh.gating.header"),
                Component.translatable("jei.exthermal.sieve.mesh.gating.tin")
        );

        // Ingredient info: Hammers - show crushing chains
        registration.addIngredientInfo(
                new ItemStack(ModItems.HAMMER_STONE.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.hammer.info.header"),
                Component.translatable("jei.exthermal.hammer.info.chain1"),
                Component.translatable("jei.exthermal.hammer.info.chain2"),
                Component.translatable("jei.exthermal.hammer.info.chain3"),
                Component.translatable("jei.exthermal.hammer.info.wasteland"),
                Component.translatable("jei.exthermal.hammer.info.usage")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.HAMMER_COPPER.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.hammer.info.header"),
                Component.translatable("jei.exthermal.hammer.info.chain1"),
                Component.translatable("jei.exthermal.hammer.info.chain2"),
                Component.translatable("jei.exthermal.hammer.info.chain3"),
                Component.translatable("jei.exthermal.hammer.info.wasteland"),
                Component.translatable("jei.exthermal.hammer.info.usage")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.HAMMER_TIN.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.hammer.info.header"),
                Component.translatable("jei.exthermal.hammer.info.chain1"),
                Component.translatable("jei.exthermal.hammer.info.chain2"),
                Component.translatable("jei.exthermal.hammer.info.chain3"),
                Component.translatable("jei.exthermal.hammer.info.wasteland"),
                Component.translatable("jei.exthermal.hammer.info.usage")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.HAMMER_INVAR.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.hammer.info.header"),
                Component.translatable("jei.exthermal.hammer.info.chain1"),
                Component.translatable("jei.exthermal.hammer.info.chain2"),
                Component.translatable("jei.exthermal.hammer.info.chain3"),
                Component.translatable("jei.exthermal.hammer.info.wasteland"),
                Component.translatable("jei.exthermal.hammer.info.usage")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.HAMMER_SIGNALUM.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.hammer.info.header"),
                Component.translatable("jei.exthermal.hammer.info.chain1"),
                Component.translatable("jei.exthermal.hammer.info.chain2"),
                Component.translatable("jei.exthermal.hammer.info.chain3"),
                Component.translatable("jei.exthermal.hammer.info.wasteland"),
                Component.translatable("jei.exthermal.hammer.info.usage")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.HAMMER_ENDERIUM.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.hammer.info.header"),
                Component.translatable("jei.exthermal.hammer.info.chain1"),
                Component.translatable("jei.exthermal.hammer.info.chain2"),
                Component.translatable("jei.exthermal.hammer.info.chain3"),
                Component.translatable("jei.exthermal.hammer.info.wasteland"),
                Component.translatable("jei.exthermal.hammer.info.usage")
        );

        // Ingredient info: Crook - early-game Plant Fiber and saplings
        registration.addIngredientInfo(
                new ItemStack(ModItems.CROOK.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.crook.info.header"),
                Component.translatable("jei.exthermal.crook.info.dead_bush"),
                Component.translatable("jei.exthermal.crook.info.leaves"),
                Component.translatable("jei.exthermal.crook.info.usage")
        );

        // Ingredient info: Wooden Barrel - usage overview
        registration.addIngredientInfo(
                new ItemStack(ModItems.WOODEN_BARREL.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.exthermal.barrel.info.header"),
                Component.translatable("jei.exthermal.barrel.info.water"),
                Component.translatable("jei.exthermal.barrel.info.compost"),
                Component.translatable("jei.exthermal.barrel.info.clay"),
                Component.translatable("jei.exthermal.barrel.info.usage")
        );

        // Barrel: show compost and clay mixing as JEI display entries
        List<BarrelRecipeCategory.BarrelRecipe> barrel = new ArrayList<>();
        barrel.add(BarrelRecipeCategory.BarrelRecipe.compost(
                Ingredient.of(ModTags.COMPOSTABLES),
                8,
                new ItemStack(Blocks.DIRT),
                200
        ));
        barrel.add(BarrelRecipeCategory.BarrelRecipe.clay(
                Ingredient.of(ModItems.DUST.get()),
                Ingredient.of(Items.WATER_BUCKET),
                new ItemStack(Blocks.CLAY),
                40
        ));
        registration.addRecipes(BarrelRecipeCategory.RECIPE_TYPE, barrel);

        var pulvRecipes = manager.getAllRecipesFor(ModRecipeTypes.PULVERIZING.get());
        registration.addRecipes(PulverizerRecipeCategory.RECIPE_TYPE, pulvRecipes);

        var atmRecipes = manager.getAllRecipesFor(ModRecipeTypes.ATMOSPHERIC_EXTRACTING.get());
        registration.addRecipes(AtmosphericExtractorRecipeCategory.RECIPE_TYPE, atmRecipes);
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.SIEVE.get()), SieveRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.PULVERIZER.get()), PulverizerRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.ATMOSPHERIC_EXTRACTOR.get()), AtmosphericExtractorRecipeCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.WOODEN_BARREL.get()), BarrelRecipeCategory.RECIPE_TYPE);
    }

    @Override
    public void registerGuiHandlers(@NotNull IGuiHandlerRegistration registration) {
        // Map the furnace-style progress arrow area on the Sieve screen to open JEI
        registration.addRecipeClickArea(SieveScreen.class, 79, 34, 24, 16, SieveRecipeCategory.RECIPE_TYPE);
        // Map the furnace-style progress arrow area on the Pulverizer screen to open JEI
        registration.addRecipeClickArea(PulverizerScreen.class, 79, 34, 24, 16, PulverizerRecipeCategory.RECIPE_TYPE);
        // Map the furnace-style progress arrow area on the Atmospheric Extractor screen to open JEI
        registration.addRecipeClickArea(AtmosphericExtractorScreen.class, 79, 34, 24, 16, AtmosphericExtractorRecipeCategory.RECIPE_TYPE);
    }
}

