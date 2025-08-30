package com.astrolabs.exthermal.integration.jei.category;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.recipe.PulverizerRecipe;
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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PulverizerRecipeCategory implements IRecipeCategory<PulverizerRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(ExThermal.MODID, "pulverizing");
    public static final RecipeType<PulverizerRecipe> RECIPE_TYPE =
            RecipeType.create(ExThermal.MODID, "pulverizing", PulverizerRecipe.class);

    private static final int WIDTH = 150;
    private static final int HEIGHT = 60;

    private final IDrawable background;
    private final IDrawable icon;

    // Progress bar area (for tooltips & drawing)
    private static final int PROG_X = 68;
    private static final int PROG_Y = 22;
    private static final int PROG_W = 24;
    private static final int PROG_H = 16;

    // Slot positions
    private static final int IN_X = 20, IN_Y = 21;
    private static final int OUT1_X = 108, OUT1_Y = 21; // primary
    private static final int OUT2_X = 126, OUT2_Y = 21; // secondary (optional)

    public PulverizerRecipeCategory(@NotNull IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.PULVERIZER.get()));
    }

    @Override
    public @NotNull RecipeType<PulverizerRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.exthermal.category.pulverizing");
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
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull PulverizerRecipe recipe, @NotNull IFocusGroup focuses) {
        // Input
        builder.addSlot(RecipeIngredientRole.INPUT, IN_X, IN_Y)
                .setSlotName("input")
                .addIngredients(recipe.getInput());

        // Primary output
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUT1_X, OUT1_Y)
                .setSlotName("primary")
                .addItemStack(recipe.getPrimaryResult());

        // Secondary output (optional)
        recipe.getSecondary().ifPresent(sec -> {
            IRecipeSlotBuilder out = builder.addSlot(RecipeIngredientRole.OUTPUT, OUT2_X, OUT2_Y)
                    .setSlotName("secondary")
                    .addItemStack(sec.getStack());
            out.addTooltipCallback((view, tooltip) -> {
                int pct = Math.round(sec.getChance() * 100f);
                tooltip.add(Component.translatable("jei.exthermal.pulverizer.chance", String.valueOf(pct)));
            });
        });
    }

    @Override
    public void draw(@NotNull PulverizerRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics g, double mouseX, double mouseY) {
        // Simple animated progress bar (green), loop visually
        int max = PROG_W;
        long t = System.currentTimeMillis() / 100L; // 10 ticks per second
        int w = (int) (t % (max + 1));
        if (w > 0) {
            g.fill(PROG_X, PROG_Y, PROG_X + w, PROG_Y + PROG_H, 0xFF6CC04A);
        }
    }

    @Override
    @SuppressWarnings("removal")
    public @NotNull List<Component> getTooltipStrings(@NotNull PulverizerRecipe r, @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX >= PROG_X && mouseX < PROG_X + PROG_W && mouseY >= PROG_Y && mouseY < PROG_Y + PROG_H) {
            return List.of(
                    Component.translatable("jei.exthermal.pulverizer.energy", r.getEnergy()),
                    Component.translatable("jei.exthermal.pulverizer.time", r.getTime())
            );
        }
        return List.of();
    }
}
