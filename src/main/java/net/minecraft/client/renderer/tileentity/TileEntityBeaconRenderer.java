/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.tileentity;

import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityBeaconRenderer
extends TileEntitySpecialRenderer<TileEntityBeacon> {
    private static final ResourceLocation beaconBeam = new ResourceLocation("textures/entity/beacon_beam.png");

    @Override
    public void renderTileEntityAt(TileEntityBeacon tileEntityBeacon, double d, double d2, double d3, float f, int n) {
        float f2 = tileEntityBeacon.shouldBeamRender();
        GlStateManager.alphaFunc(516, 0.1f);
        if (f2 > 0.0f) {
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            GlStateManager.disableFog();
            List<TileEntityBeacon.BeamSegment> beamSegments = tileEntityBeacon.getBeamSegments();
            int n2 = 0;
            for (TileEntityBeacon.BeamSegment beamSegment : beamSegments) {
                int n3 = n2 + beamSegment.getHeight();
                this.bindTexture(beaconBeam);
                GL11.glTexParameterf(3553, 10242, 10497.0f);
                GL11.glTexParameterf(3553, 10243, 10497.0f);
                GlStateManager.disableLighting();
                GlStateManager.disableCull();
                GlStateManager.disableBlend();
                GlStateManager.depthMask(true);
                GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
                double d4 = (double)tileEntityBeacon.getWorld().getTotalWorldTime() + (double)f;
                double d5 = MathHelper.frac(-d4 * 0.2 - (double)MathHelper.floor_double(-d4 * 0.1));
                float f3 = beamSegment.getColors()[0];
                float f4 = beamSegment.getColors()[1];
                float f5 = beamSegment.getColors()[2];
                double d6 = d4 * 0.025 * -1.5;
                double d7 = 0.5 + (double)MathHelper.calculateAmount2(d6 + 2.356194490192345) * 0.2;
                double d8 = 0.5 + (double)MathHelper.calculateAmount(d6 + 2.356194490192345) * 0.2;
                double d9 = 0.5 + (double)MathHelper.calculateAmount2(d6 + 0.7853981633974483) * 0.2;
                double d10 = 0.5 + (double)MathHelper.calculateAmount(d6 + 0.7853981633974483) * 0.2;
                double d11 = 0.5 + (double)MathHelper.calculateAmount2(d6 + 3.9269908169872414) * 0.2;
                double d12 = 0.5 + (double)MathHelper.calculateAmount(d6 + 3.9269908169872414) * 0.2;
                double d13 = 0.5 + (double)MathHelper.calculateAmount2(d6 + 5.497787143782138) * 0.2;
                double d14 = 0.5 + (double)MathHelper.calculateAmount(d6 + 5.497787143782138) * 0.2;
                double d15 = -1.0 + d5;
                double d16 = (double)((float)beamSegment.getHeight() * f2) * 2.5 + d15;
                worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
                worldRenderer.pos(d + d7, d2 + (double)n3, d3 + d8).tex(1.0, d16).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d7, d2 + (double)n2, d3 + d8).tex(1.0, d15).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d9, d2 + (double)n2, d3 + d10).tex(0.0, d15).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d9, d2 + (double)n3, d3 + d10).tex(0.0, d16).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d13, d2 + (double)n3, d3 + d14).tex(1.0, d16).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d13, d2 + (double)n2, d3 + d14).tex(1.0, d15).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d11, d2 + (double)n2, d3 + d12).tex(0.0, d15).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d11, d2 + (double)n3, d3 + d12).tex(0.0, d16).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d9, d2 + (double)n3, d3 + d10).tex(1.0, d16).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d9, d2 + (double)n2, d3 + d10).tex(1.0, d15).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d13, d2 + (double)n2, d3 + d14).tex(0.0, d15).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d13, d2 + (double)n3, d3 + d14).tex(0.0, d16).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d11, d2 + (double)n3, d3 + d12).tex(1.0, d16).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d11, d2 + (double)n2, d3 + d12).tex(1.0, d15).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d7, d2 + (double)n2, d3 + d8).tex(0.0, d15).color(f3, f4, f5, 1.0f).endVertex();
                worldRenderer.pos(d + d7, d2 + (double)n3, d3 + d8).tex(0.0, d16).color(f3, f4, f5, 1.0f).endVertex();
                tessellator.draw();
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                GlStateManager.depthMask(false);
                double d17 = -1.0 + d5;
                double d18 = (double)((float)beamSegment.getHeight() * f2) + d17;
                worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
                worldRenderer.pos(d + 0.2, d2 + (double)n3, d3 + 0.2).tex(1.0, d18).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.2, d2 + (double)n2, d3 + 0.2).tex(1.0, d17).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.8, d2 + (double)n2, d3 + 0.2).tex(0.0, d17).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.8, d2 + (double)n3, d3 + 0.2).tex(0.0, d18).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.8, d2 + (double)n3, d3 + 0.8).tex(1.0, d18).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.8, d2 + (double)n2, d3 + 0.8).tex(1.0, d17).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.2, d2 + (double)n2, d3 + 0.8).tex(0.0, d17).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.2, d2 + (double)n3, d3 + 0.8).tex(0.0, d18).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.8, d2 + (double)n3, d3 + 0.2).tex(1.0, d18).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.8, d2 + (double)n2, d3 + 0.2).tex(1.0, d17).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.8, d2 + (double)n2, d3 + 0.8).tex(0.0, d17).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.8, d2 + (double)n3, d3 + 0.8).tex(0.0, d18).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.2, d2 + (double)n3, d3 + 0.8).tex(1.0, d18).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.2, d2 + (double)n2, d3 + 0.8).tex(1.0, d17).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.2, d2 + (double)n2, d3 + 0.2).tex(0.0, d17).color(f3, f4, f5, 0.125f).endVertex();
                worldRenderer.pos(d + 0.2, d2 + (double)n3, d3 + 0.2).tex(0.0, d18).color(f3, f4, f5, 0.125f).endVertex();
                tessellator.draw();
                GlStateManager.enableLighting();
                GlStateManager.enableTexture2D();
                GlStateManager.depthMask(true);
                n2 = n3;
            }
            GlStateManager.enableFog();
        }
    }

    @Override
    public boolean forceTileEntityRender() {
        return true;
    }
}

