package com.astrolabs.exthermal.integration.jei.category;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.recipe.AtmosphericExtractorRecipe;
import com.astrolabs.exthermal.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AtmosphericExtractorRecipeCategory implements IRecipeCategory<AtmosphericExtractorRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(ExThermal.MODID, "atmospheric_extracting");
    public static final RecipeType<AtmosphericExtractorRecipe> RECIPE_TYPE =
            RecipeType.create(ExThermal.MODID, "atmospheric_extracting", AtmosphericExtractorRecipe.class);

    private static final int WIDTH = 150;
    private static final int HEIGHT = 60;

    private final IDrawable background;
    private final IDrawable icon;

    // Progress bar area (for tooltips & drawing)
    private static final int PROG_X = 68;
    private static final int PROG_Y = 22;
    private static final int PROG_W = 24;
    private static final int PROG_H = 16;

    // Up to 4 output slot positions (2x2 grid)
    private static final int[][] OUT_COORDS = new int[][]{
            {108, 21}, {126, 21}, {108, 39}, {126, 39}
    };

    public AtmosphericExtractorRecipeCategory(@NotNull IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.ATMOSPHERIC_EXTRACTOR.get()));
    }

    @Override
    public @NotNull RecipeType<AtmosphericExtractorRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.exthermal.category.atmospheric_extracting");
    }

    @Override
    @SuppressWarnings("removal")
    public @NotNull IDrawable getBackground() {
        return background;
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return icon;
    }

    @Override
    @SuppressWarnings({"deprecation","removal"})
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull AtmosphericExtractorRecipe recipe, @NotNull IFocusGroup focuses) {
        // No inputs; only display outputs
        if (recipe.hasMultiResults()) {
            List<AtmosphericExtractorRecipe.ResultEntry> results = recipe.getResults();
            int n = Math.min(results.size(), OUT_COORDS.length);
            for (int i = 0; i < n; i++) {
                int x = OUT_COORDS[i][0];
                int y = OUT_COORDS[i][1];
                AtmosphericExtractorRecipe.ResultEntry re = results.get(i);
                IRecipeSlotBuilder out = builder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                        .setSlotName("output_" + i)
                        .addItemStack(re.getStack());
                out.addTooltipCallback((view, tooltip) -> {
                    int pct = Math.round(re.getChance() * 100f);
                    tooltip.add(Component.translatable("jei.exthermal.atmospheric_extractor.chance", String.valueOf(pct)));
                });
            }
        } else {
            IRecipeSlotBuilder out = builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_COORDS[0][0], OUT_COORDS[0][1])
                    .setSlotName("output");
            ItemStack sample = recipe.getResultItemSample();
            if (!sample.isEmpty()) {
                out.addItemStack(sample);
            }
        }
    }

    @Override
    public void draw(@NotNull AtmosphericExtractorRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics g, double mouseX, double mouseY) {
        // Simple animated progress bar (green), loop visually
        int max = PROG_W;
        long t = System.currentTimeMillis() / 100L; // 10 ticks per second
        int w = (int) (t % (max + 1));
        if (w > 0) {
            g.fill(PROG_X, PROG_Y, PROG_X + w, PROG_Y + PROG_H, 0xFF6CC04A);
        }
        // Draw short variant label (e.g., "Gusty", "Stormy")
        String label = prettyRecipeVariant(recipe.getId());
        g.drawString(Minecraft.getInstance().font, label, 6, 5, 0xFFAAAAAA, false);
    }

    @Override
    @SuppressWarnings("removal")
    public @NotNull List<Component> getTooltipStrings(@NotNull AtmosphericExtractorRecipe r, @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        // Variant tooltip on label hover
        String variant = prettyRecipeVariant(r.getId());
        int lw = Minecraft.getInstance().font.width(variant);
        if (mouseX >= 6 && mouseX < 6 + lw && mouseY >= 5 && mouseY < 15) {
            return List.of(Component.literal("Variant: " + variant));
        }
        if (mouseX >= PROG_X && mouseX < PROG_X + PROG_W && mouseY >= PROG_Y && mouseY < PROG_Y + PROG_H) {
            return List.of(
                    Component.translatable("jei.exthermal.atmospheric_extractor.energy", r.getEnergy()),
                    Component.translatable("jei.exthermal.atmospheric_extractor.time", r.getTime())
            );
        }
        return List.of();
    }

    private static String prettyRecipeVariant(@NotNull ResourceLocation id) {
        String path = id.getPath();
        int slash = path.lastIndexOf('/');
        String last = slash >= 0 ? path.substring(slash + 1) : path;
        int us = last.lastIndexOf('_');
        String variant = us >= 0 ? last.substring(us + 1) : last;
        if (variant.isEmpty()) return last;
        return Character.toUpperCase(variant.charAt(0)) + variant.substring(1);
    }
}
