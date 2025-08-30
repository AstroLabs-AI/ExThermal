package com.astrolabs.exthermal.integration.jei.category;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.recipe.SieveRecipe;
import com.astrolabs.exthermal.registry.ModItems;
import com.astrolabs.exthermal.registry.ModTags;
import com.astrolabs.exthermal.registry.ModConfigs;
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

public class SieveRecipeCategory implements IRecipeCategory<SieveRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(ExThermal.MODID, "sieving");
    public static final RecipeType<SieveRecipe> RECIPE_TYPE =
            RecipeType.create(ExThermal.MODID, "sieving", SieveRecipe.class);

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

    // Optional catalyst slot (bottom-left)
    private static final int CATALYST_X = 20;
    private static final int CATALYST_Y = 40;
    private static final int SLOT_SIZE = 18;

    // Info tooltip area for contamination rules (top of progress bar)
    private static final int INFO_X = 68;
    private static final int INFO_Y = 2;
    private static final int INFO_W = 24;
    private static final int INFO_H = 16;

    public SieveRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.SIEVE.get()));
    }

    @Override
    public RecipeType<SieveRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.exthermal.category.sieving");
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
    public void setRecipe(IRecipeLayoutBuilder builder, SieveRecipe recipe, IFocusGroup focuses) {

        // Mesh requirement slot (top-left)
        IRecipeSlotBuilder meshSlot = builder.addSlot(RecipeIngredientRole.INPUT, 20, 2)
                .setSlotName("mesh")
                .addIngredients(recipe.getMeshRequirement());
        meshSlot.addTooltipCallback((view, tooltip) -> {
            // Show required mesh and gating guidance
            ItemStack[] meshes = recipe.getMeshRequirement().getItems();
            String reqName = null;
            for (ItemStack s : meshes) {
                if (!s.isEmpty()) { reqName = s.getHoverName().getString(); break; }
            }
            if (reqName != null && !reqName.isEmpty()) {
                tooltip.add(Component.translatable("jei.exthermal.sieve.mesh.requires", reqName));
            } else {
                tooltip.add(Component.translatable("jei.exthermal.sieve.mesh.requires_generic"));
            }
            tooltip.add(Component.translatable("jei.exthermal.sieve.mesh.gating.header"));
            tooltip.add(Component.translatable("jei.exthermal.sieve.mesh.gating.string"));
            tooltip.add(Component.translatable("jei.exthermal.sieve.mesh.gating.copper"));
            tooltip.add(Component.translatable("jei.exthermal.sieve.mesh.gating.tin"));
        });

        // Input slot (center-left)
        builder.addSlot(RecipeIngredientRole.INPUT, 20, 21)
                .setSlotName("input")
                .addIngredients(recipe.getInput());

        // Output slots (right). If multi-results, display up to 4 results; otherwise single result
        if (recipe.hasMultiResults()) {
            List<SieveRecipe.ResultEntry> results = recipe.getResults();
            int n = Math.min(results.size(), OUT_COORDS.length);
            for (int i = 0; i < n; i++) {
                int x = OUT_COORDS[i][0];
                int y = OUT_COORDS[i][1];
                SieveRecipe.ResultEntry re = results.get(i);
                IRecipeSlotBuilder out = builder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                        .setSlotName("output_" + i)
                        .addItemStack(re.getStack());
                out.addTooltipCallback((view, tooltip) -> {
                    int pct = Math.round(re.getChance() * 100f);
                    tooltip.add(Component.translatable("jei.exthermal.sieve.chance", String.valueOf(pct)));
                });
            }
        } else {
            builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_COORDS[0][0], OUT_COORDS[0][1])
                    .setSlotName("output")
                    .addItemStack(recipe.getResultItemSample());
        }

        // Optional catalyst slot shows any valid catalyst via tag
        IRecipeSlotBuilder catalyst = builder.addSlot(RecipeIngredientRole.INPUT, CATALYST_X, CATALYST_Y)
                .setSlotName("catalyst")
                .addIngredients(Ingredient.of(ModTags.SIEVE_CATALYSTS));
        catalyst.addTooltipCallback((view, tooltip) -> {
            double mul = ModConfigs.SIEVE_CATALYST_TIME_MULTIPLIER.get();
            int speed = Math.max(0, Math.min(100, Math.round((1.0f - (float) mul) * 100f)));
            tooltip.add(Component.translatable("jei.exthermal.sieve.catalyst"));
            tooltip.add(Component.translatable("jei.exthermal.sieve.catalyst.speed", String.valueOf(speed)));
        });

        // Focus link so focusing input narrows output rotation if needed
        builder.createFocusLink(meshSlot);
    }

    @Override
    public void draw(SieveRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics g, double mouseX, double mouseY) {
        // Simple animated progress bar (green), loop every ~2 seconds visually
        int max = PROG_W;
        long t = System.currentTimeMillis() / 100L; // 10 ticks per second
        int w = (int) (t % (max + 1));
        if (w > 0) {
            g.fill(PROG_X, PROG_Y, PROG_X + w, PROG_Y + PROG_H, 0xFF6CC04A);
        }

        // Catalyst slot border highlight
        boolean hoverCatalyst = mouseX >= CATALYST_X && mouseX < CATALYST_X + SLOT_SIZE && mouseY >= CATALYST_Y && mouseY < CATALYST_Y + SLOT_SIZE;
        int catBorder = hoverCatalyst ? 0xFFFFFFFF : 0x80FFFFFF;
        int bx = CATALYST_X - 1;
        int by = CATALYST_Y - 1;
        int bs = SLOT_SIZE + 2;
        // top/bottom
        g.fill(bx, by, bx + bs, by + 1, catBorder);
        g.fill(bx, by + bs - 1, bx + bs, by + bs, catBorder);
        // left/right
        g.fill(bx, by, bx + 1, by + bs, catBorder);
        g.fill(bx + bs - 1, by, bx + bs, by + bs, catBorder);

        // Contamination info area: border + 'i' glyph
        boolean hoverInfo = mouseX >= INFO_X && mouseX < INFO_X + INFO_W && mouseY >= INFO_Y && mouseY < INFO_Y + INFO_H;
        int infoBorder = hoverInfo ? 0xFFFFFFFF : 0x80FFFFFF;
        // border
        g.fill(INFO_X, INFO_Y, INFO_X + INFO_W, INFO_Y + 1, infoBorder);
        g.fill(INFO_X, INFO_Y + INFO_H - 1, INFO_X + INFO_W, INFO_Y + INFO_H, infoBorder);
        g.fill(INFO_X, INFO_Y, INFO_X + 1, INFO_Y + INFO_H, infoBorder);
        g.fill(INFO_X + INFO_W - 1, INFO_Y, INFO_X + INFO_W, INFO_Y + INFO_H, infoBorder);
        // glyph
        Font font = Minecraft.getInstance().font;
        String glyph = "i";
        int gx = INFO_X + (INFO_W - font.width(glyph)) / 2;
        int gy = INFO_Y + (INFO_H - font.lineHeight) / 2;
        g.drawString(font, glyph, gx, gy, 0xFFFFFFFF, false);
    }

    @Override
    @SuppressWarnings("removal")
    public List<Component> getTooltipStrings(SieveRecipe r, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX >= PROG_X && mouseX < PROG_X + PROG_W && mouseY >= PROG_Y && mouseY < PROG_Y + PROG_H) {
            return List.of(
                    Component.translatable("jei.exthermal.sieve.energy", r.getEnergy()),
                    Component.translatable("jei.exthermal.sieve.time", r.getTime())
            );
        }
        // Contamination rules tooltip
        if (mouseX >= INFO_X && mouseX < INFO_X + INFO_W && mouseY >= INFO_Y && mouseY < INFO_Y + INFO_H) {
            return List.of(Component.translatable("jei.exthermal.sieve.contamination"));
        }
        return List.of();
    }
}
