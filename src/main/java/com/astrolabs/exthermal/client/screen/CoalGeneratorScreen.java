package com.astrolabs.exthermal.client.screen;

import com.astrolabs.exthermal.ExThermal;
import com.astrolabs.exthermal.content.menu.CoalGeneratorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class CoalGeneratorScreen extends AbstractContainerScreen<CoalGeneratorMenu> {
    private static final ResourceLocation BG = ResourceLocation.fromNamespaceAndPath(ExThermal.MODID, "textures/gui/coal_generator.png");

    public CoalGeneratorScreen(CoalGeneratorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        g.blit(BG, x, y, 0, 0, this.imageWidth, this.imageHeight, 176, 166);

        // Energy bar (blue), same spot as other machines
        int energyH = (menu.getEnergy() * 50) / Math.max(1, menu.getMaxEnergy());
        if (energyH > 0) {
            int ex = x + 12;
            int ey = y + 16 + (50 - energyH);
            g.fill(ex, ey, ex + 8, y + 66, 0xFF3BA3FF);
        }

        // Burn progress flame (orange)
        if (menu.getBurn() > 0) {
            int flameH = (menu.getBurn() * 14) / Math.max(1, menu.getBurnMax());
            int fx = x + 80;
            int fy = y + 52 + (14 - flameH);
            g.fill(fx, fy, fx + 14, y + 66, 0xFFFFA000);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        // Energy tooltip
        int ex1 = x + 12, ey1 = y + 16, ex2 = ex1 + 8, ey2 = y + 66;
        if (mouseX >= ex1 && mouseX < ex2 && mouseY >= ey1 && mouseY < ey2) {
            g.renderTooltip(this.font,
                    Component.translatable("screen.exthermal.coal_generator.energy", menu.getEnergy(), menu.getMaxEnergy()),
                    mouseX, mouseY);
        }
        // Burn tooltip
        int bx1 = x + 80, by1 = y + 52, bx2 = bx1 + 14, by2 = y + 66;
        if (mouseX >= bx1 && mouseX < bx2 && mouseY >= by1 && mouseY < by2) {
            int pct = (menu.getBurn() * 100) / Math.max(1, menu.getBurnMax());
            g.renderTooltip(this.font,
                    Component.translatable("screen.exthermal.coal_generator.burn", pct),
                    mouseX, mouseY);
        }
    }
}
