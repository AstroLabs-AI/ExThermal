package com.astrolabs.exthermal.client.render;

import com.astrolabs.exthermal.content.blockentity.BarrelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

public class BarrelRenderer implements BlockEntityRenderer<BarrelBlockEntity> {
    private static final ResourceLocation WATER_STILL = new ResourceLocation("minecraft", "block/water_still");
    private static final ResourceLocation DIRT = new ResourceLocation("minecraft", "block/dirt");

    public BarrelRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(BarrelBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        // Compute inner bounds (match wooden_barrel.json ring: rim thickness = 2 px, bottom thickness = 2 px)
        final float min = 2f / 16f;
        final float max = 14f / 16f;
        final float baseY = 2f / 16f; // bottom height inside

        // Decide what to render: water has priority
        int fluid = be.getFluidAmount();
        int capacity = be.getFluidCapacity();

        if (fluid > 0 && be.isWater()) {
            float fill = Math.min(1f, fluid / (float) capacity);
            float y = baseY + (12f / 16f) * fill;
            TextureAtlasSprite sprite = atlasSprite(WATER_STILL);
            VertexConsumer vc = buffer.getBuffer(RenderType.translucent());
            drawTexturedQuadTop(poseStack, vc, sprite, min, y, min, max, max, 1f, 1f, 1f, packedLight);
            return;
        }

        // Otherwise, show compost/dirt height based on compost units (0..8)
        int compost = be.getCompostUnits();
        if (compost > 0) {
            float fill = Math.min(1f, compost / 8f);
            float y = baseY + (12f / 16f) * fill;
            TextureAtlasSprite sprite = atlasSprite(DIRT);
            VertexConsumer vc = buffer.getBuffer(RenderType.solid());
            drawTexturedQuadTop(poseStack, vc, sprite, min, y, min, max, max, 1f, 1f, 1f, packedLight);
        }
    }

    private static TextureAtlasSprite atlasSprite(ResourceLocation loc) {
        return Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(loc);
    }

    // Draw a single textured top face (facing up). Coordinates are in block space (0..1)
    private static void drawTexturedQuadTop(PoseStack poseStack,
                                            VertexConsumer vc,
                                            TextureAtlasSprite sprite,
                                            float x1, float y, float z1,
                                            float x2, float z2,
                                            float r, float g, float b,
                                            int packedLight) {
        float u1 = sprite.getU0();
        float v1 = sprite.getV0();
        float u2 = sprite.getU1();
        float v2 = sprite.getV1();

        var last = poseStack.last();
        var mat = last.pose();
        var normal = last.normal();

        vc.vertex(mat, x1, y, z1).color(r, g, b, 1f).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0f, 1f, 0f).endVertex();
        vc.vertex(mat, x1, y, z2).color(r, g, b, 1f).uv(u1, v2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0f, 1f, 0f).endVertex();
        vc.vertex(mat, x2, y, z2).color(r, g, b, 1f).uv(u2, v2).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0f, 1f, 0f).endVertex();
        vc.vertex(mat, x2, y, z1).color(r, g, b, 1f).uv(u2, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0f, 1f, 0f).endVertex();
    }
}
