package com.astrolabs.exthermal.client.screen;

import com.astrolabs.exthermal.content.menu.PulverizerMenu;
import com.astrolabs.exthermal.ExThermal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class PulverizerScreen extends AbstractContainerScreen<PulverizerMenu> {
    private static final ResourceLocation BG = ResourceLocation.fromNamespaceAndPath(ExThermal.MODID, "textures/gui/pulverizer.png");

    public PulverizerScreen(@NotNull PulverizerMenu menu, @NotNull Inventory inv, @NotNull Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        // Our GUI texture is 176x166, not 256x256; pass explicit texture size to avoid distortion
        g.blit(BG, x, y, 0, 0, this.imageWidth, this.imageHeight, 176, 166);

        // Progress (green) and energy (blue) bars
        int progW = (menu.getProgress() * 24) / Math.max(1, menu.getMaxProgress());
        if (progW > 0) {
            g.fill(x + 79, y + 34, x + 79 + progW, y + 34 + 16, 0xFF6CC04A);
        }

        int energyH = (menu.getEnergy() * 50) / Math.max(1, menu.getMaxEnergy());
        if (energyH > 0) {
            int ex = x + 12;
            int ey = y + 16 + (50 - energyH);
            g.fill(ex, ey, ex + 8, y + 66, 0xFF3BA3FF);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        // Energy bar tooltip
        int ex1 = x + 12, ey1 = y + 16, ex2 = ex1 + 8, ey2 = y + 66;
        if (mouseX >= ex1 && mouseX < ex2 && mouseY >= ey1 && mouseY < ey2) {
            g.renderTooltip(this.font,
                    Component.translatable("screen.exthermal.pulverizer.energy", menu.getEnergy(), menu.getMaxEnergy()),
                    mouseX, mouseY);
        }
        // Progress bar tooltip
        int px1 = x + 79, py1 = y + 34, px2 = px1 + 24, py2 = py1 + 16;
        if (mouseX >= px1 && mouseX < px2 && mouseY >= py1 && mouseY < py2) {
            int pct = (menu.getProgress() * 100) / Math.max(1, menu.getMaxProgress());
            g.renderTooltip(this.font,
                    Component.translatable("screen.exthermal.pulverizer.progress", pct),
                    mouseX, mouseY);
        }
    }
}
