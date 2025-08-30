package com.astrolabs.exthermal.integration.jei.category;

import com.astrolabs.exthermal.ExThermal;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class BarrelRecipeCategory implements IRecipeCategory<BarrelRecipeCategory.BarrelRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(ExThermal.MODID, "barreling");
    public static final RecipeType<BarrelRecipe> RECIPE_TYPE =
            RecipeType.create(ExThermal.MODID, "barreling", BarrelRecipe.class);

    private static final int WIDTH = 150;
    private static final int HEIGHT = 60;

    private final IDrawable background;
    private final IDrawable icon;

    // Progress bar area
    private static final int PROG_X = 68;
    private static final int PROG_Y = 22;
    private static final int PROG_W = 24;
    private static final int PROG_H = 16;

    // Slot positions
    private static final int IN_A_X = 20, IN_A_Y = 21; // main input
    private static final int IN_B_X = 20, IN_B_Y = 2;  // optional secondary input (e.g., water bucket)
    private static final int OUT_X = 108, OUT_Y = 21;  // output

    public BarrelRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.WOODEN_BARREL.get()));
    }

    @Override
    public RecipeType<BarrelRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.exthermal.category.barreling");
    }

    @Override
    @SuppressWarnings("removal")
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    @SuppressWarnings({"deprecation","removal"})
    public void setRecipe(IRecipeLayoutBuilder builder, BarrelRecipe recipe, IFocusGroup focuses) {
        if (recipe.kind == BarrelRecipe.Kind.COMPOST) {
            IRecipeSlotBuilder in = builder.addSlot(RecipeIngredientRole.INPUT, IN_A_X, IN_A_Y)
                    .setSlotName("compost")
                    .addIngredients(recipe.inputA);
            int cnt = Math.max(1, recipe.count);
            in.addTooltipCallback((view, tooltip) -> {
                tooltip.add(Component.translatable("jei.exthermal.barrel.compost.count", String.valueOf(cnt)));
            });
        } else if (recipe.kind == BarrelRecipe.Kind.CLAY) {
            builder.addSlot(RecipeIngredientRole.INPUT, IN_A_X, IN_A_Y)
                    .setSlotName("dust")
                    .addIngredients(recipe.inputA);
            builder.addSlot(RecipeIngredientRole.INPUT, IN_B_X, IN_B_Y)
                    .setSlotName("water")
                    .addIngredients(recipe.inputB);
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_X, OUT_Y)
                .setSlotName("output")
                .addItemStack(recipe.output.copy());
    }

    @Override
    public void draw(BarrelRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics g, double mouseX, double mouseY) {
        // Simple animated progress bar
        int max = PROG_W;
        long t = System.currentTimeMillis() / 100L; // 10 ticks per second
        int w = (int) (t % (max + 1));
        if (w > 0) {
            g.fill(PROG_X, PROG_Y, PROG_X + w, PROG_Y + PROG_H, 0xFF6CC04A);
        }

        // If compost, draw small "xN" overlay near the input
        if (recipe.kind == BarrelRecipe.Kind.COMPOST) {
            Font font = Minecraft.getInstance().font;
            String txt = "x" + Math.max(1, recipe.count);
            int tx = IN_A_X + 10;
            int ty = IN_A_Y - 8;
            g.drawString(font, txt, tx, ty, 0xFFFFFFFF, false);
        }
    }

    @Override
    @SuppressWarnings("removal")
    public List<Component> getTooltipStrings(BarrelRecipe r, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX >= PROG_X && mouseX < PROG_X + PROG_W && mouseY >= PROG_Y && mouseY < PROG_Y + PROG_H) {
            return List.of(
                    Component.translatable("jei.exthermal.barrel.time", r.time)
            );
        }
        return List.of();
    }

    public static class BarrelRecipe {
        public enum Kind { COMPOST, CLAY }
        public final Kind kind;
        public final Ingredient inputA;
        public final Ingredient inputB; // optional
        public final ItemStack output;
        public final int time;
        public final int count; // used for compost

        private BarrelRecipe(Kind kind, Ingredient a, Ingredient b, ItemStack out, int time, int count) {
            this.kind = kind;
            this.inputA = a;
            this.inputB = b;
            this.output = out;
            this.time = time;
            this.count = count;
        }

        public static BarrelRecipe compost(Ingredient compostables, int count, ItemStack output, int time) {
            return new BarrelRecipe(Kind.COMPOST, compostables, Ingredient.EMPTY, output, time, count);
        }

        public static BarrelRecipe clay(Ingredient dust, Ingredient water, ItemStack output, int time) {
            return new BarrelRecipe(Kind.CLAY, dust, water, output, time, 1);
        }
    }
}
