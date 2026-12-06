package net.minecraft.client.gui;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class Gui {
   public static final ResourceLocation optionsBackground = new ResourceLocation("textures/gui/options_background.png");
   public static final ResourceLocation statIcons = new ResourceLocation("textures/gui/container/stats_icons.png");
   public static final ResourceLocation icons = new ResourceLocation("textures/gui/icons.png");
   public static float zLevel;
   public static boolean flag2;

   public static void handleNumber2(int n, int n2, int n3, int n4, int n5, int n6) {
      float f = 0.00390625F;
      float f2 = 0.00390625F;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(n, n2 + n6, zLevel).tex(n3 * f, (n4 + n6) * f2).endVertex();
      worldRenderer.pos(n + n5, n2 + n6, zLevel).tex((n3 + n5) * f, (n4 + n6) * f2).endVertex();
      worldRenderer.pos(n + n5, n2, zLevel).tex((n3 + n5) * f, n4 * f2).endVertex();
      worldRenderer.pos(n, n2, zLevel).tex(n3 * f, n4 * f2).endVertex();
      tessellator.draw();
   }

   public static void drawScaledCustomSizeModalRect(int n, int n2, float f, float f2, int n3, int n4, int n5, int n6, float f3, float f4) {
      float f5 = 1.0F / f3;
      float f6 = 1.0F / f4;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(n, n2 + n6, 0.0).tex(f * f5, (f2 + n4) * f6).endVertex();
      worldRenderer.pos(n + n5, n2 + n6, 0.0).tex((f + n3) * f5, (f2 + n4) * f6).endVertex();
      worldRenderer.pos(n + n5, n2, 0.0).tex((f + n3) * f5, f2 * f6).endVertex();
      worldRenderer.pos(n, n2, 0.0).tex(f * f5, f2 * f6).endVertex();
      tessellator.draw();
   }

   public void drawString(FontRenderer fontRenderer, String string, int n, int n2, int n3) {
      fontRenderer.drawStringWithShadow(string, n, n2, n3);
   }

   public void drawVerticalLine(int n, int n2, int n3, int n4) {
      if (n3 < n2) {
         int n5 = n2;
         n2 = n3;
         n3 = n5;
      }

      this.handleNumber(n, n2 + 1, n + 1, n3, n4);
   }

   public static void drawModalRectWithCustomSizedTexture(int n, int n2, float f, float f2, int n3, int n4, float f3, float f4) {
      float f5 = 1.0F / f3;
      float f6 = 1.0F / f4;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(n, n2 + n4, 0.0).tex(f * f5, (f2 + n4) * f6).endVertex();
      worldRenderer.pos(n + n3, n2 + n4, 0.0).tex((f + n3) * f5, (f2 + n4) * f6).endVertex();
      worldRenderer.pos(n + n3, n2, 0.0).tex((f + n3) * f5, f2 * f6).endVertex();
      worldRenderer.pos(n, n2, 0.0).tex(f * f5, f2 * f6).endVertex();
      tessellator.draw();
   }

   public void handleAmount(double d, double d2, double d3, double d4, int n, int n2) {
      float f = (n >> 24 & 0xFF) / 255.0F;
      float f2 = (n >> 16 & 0xFF) / 255.0F;
      float f3 = (n >> 8 & 0xFF) / 255.0F;
      float f4 = (n & 0xFF) / 255.0F;
      float f5 = (n2 >> 24 & 0xFF) / 255.0F;
      float f6 = (n2 >> 16 & 0xFF) / 255.0F;
      float f7 = (n2 >> 8 & 0xFF) / 255.0F;
      float f8 = (n2 & 0xFF) / 255.0F;
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.shadeModel(7425);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
      worldRenderer.pos(d3, d2, zLevel).color(f2, f3, f4, f).endVertex();
      worldRenderer.pos(d, d2, zLevel).color(f2, f3, f4, f).endVertex();
      worldRenderer.pos(d, d4, zLevel).color(f6, f7, f8, f5).endVertex();
      worldRenderer.pos(d3, d4, zLevel).color(f6, f7, f8, f5).endVertex();
      tessellator.draw();
      GlStateManager.shadeModel(7424);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.enableTexture2D();
   }

   public static void handleAmount2(double d, double d2, int n, int n2, int n3, int n4) {
      float f = 0.00390625F;
      float f2 = 0.00390625F;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(d, d2 + n4, zLevel).tex(n * f, (n2 + n4) * f2).endVertex();
      worldRenderer.pos(d + n3, d2 + n4, zLevel).tex((n + n3) * f, (n2 + n4) * f2).endVertex();
      worldRenderer.pos(d + n3, d2, zLevel).tex((n + n3) * f, n2 * f2).endVertex();
      worldRenderer.pos(d, d2, zLevel).tex(n * f, n2 * f2).endVertex();
      tessellator.draw();
   }

   public void handleAmount2(double d, double d2, double d3, double d4, int n) {
      if (d < d3) {
         double d5 = d;
         d = d3;
         d3 = d5;
      }

      if (d2 < d4) {
         double d6 = d2;
         d2 = d4;
         d4 = d6;
      }

      float f = (n >> 24 & 0xFF) / 255.0F;
      float f2 = (n >> 16 & 0xFF) / 255.0F;
      float f3 = (n >> 8 & 0xFF) / 255.0F;
      float f4 = (n & 0xFF) / 255.0F;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(f2, f3, f4, f);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION);
      worldRenderer.pos(d, d4, 0.0).endVertex();
      worldRenderer.pos(d3, d4, 0.0).endVertex();
      worldRenderer.pos(d3, d2, 0.0).endVertex();
      worldRenderer.pos(d, d2, 0.0).endVertex();
      tessellator.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public void drawTexturedModalRect(int n, int n2, TextureAtlasSprite textureAtlasSprite, int n3, int n4) {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(n, n2 + n4, zLevel).tex(textureAtlasSprite.getMinU(), textureAtlasSprite.getMaxV()).endVertex();
      worldRenderer.pos(n + n3, n2 + n4, zLevel).tex(textureAtlasSprite.getMaxU(), textureAtlasSprite.getMaxV()).endVertex();
      worldRenderer.pos(n + n3, n2, zLevel).tex(textureAtlasSprite.getMaxU(), textureAtlasSprite.getMinV()).endVertex();
      worldRenderer.pos(n, n2, zLevel).tex(textureAtlasSprite.getMinU(), textureAtlasSprite.getMinV()).endVertex();
      tessellator.draw();
   }

   public void drawGradientRect(int n, int n2, int n3, int n4, int n5, int n6) {
      float f = (n5 >> 24 & 0xFF) / 255.0F;
      float f2 = (n5 >> 16 & 0xFF) / 255.0F;
      float f3 = (n5 >> 8 & 0xFF) / 255.0F;
      float f4 = (n5 & 0xFF) / 255.0F;
      float f5 = (n6 >> 24 & 0xFF) / 255.0F;
      float f6 = (n6 >> 16 & 0xFF) / 255.0F;
      float f7 = (n6 >> 8 & 0xFF) / 255.0F;
      float f8 = (n6 & 0xFF) / 255.0F;
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.shadeModel(7425);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
      worldRenderer.pos(n3, n2, zLevel).color(f2, f3, f4, f).endVertex();
      worldRenderer.pos(n, n2, zLevel).color(f2, f3, f4, f).endVertex();
      worldRenderer.pos(n, n4, zLevel).color(f6, f7, f8, f5).endVertex();
      worldRenderer.pos(n3, n4, zLevel).color(f6, f7, f8, f5).endVertex();
      tessellator.draw();
      GlStateManager.shadeModel(7424);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.enableTexture2D();
   }

   public void drawTexturedModalRect(float f, float f2, int n, int n2, int n3, int n4) {
      float f3 = 0.00390625F;
      float f4 = 0.00390625F;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(f + 0.0F, f2 + n4, zLevel).tex(n * f3, (n2 + n4) * f4).endVertex();
      worldRenderer.pos(f + n3, f2 + n4, zLevel).tex((n + n3) * f3, (n2 + n4) * f4).endVertex();
      worldRenderer.pos(f + n3, f2 + 0.0F, zLevel).tex((n + n3) * f3, n2 * f4).endVertex();
      worldRenderer.pos(f + 0.0F, f2 + 0.0F, zLevel).tex(n * f3, n2 * f4).endVertex();
      tessellator.draw();
   }

   public void drawHorizontalLine(int n, int n2, int n3, int n4) {
      if (n2 < n) {
         int n5 = n;
         n = n2;
         n2 = n5;
      }

      this.handleNumber(n, n3, n2 + 1, n3 + 1, n4);
   }

   public void handleNumber(int n, int n2, int n3, int n4, int n5) {
      if (n < n3) {
         int n6 = n;
         n = n3;
         n3 = n6;
      }

      if (n2 < n4) {
         int n7 = n2;
         n2 = n4;
         n4 = n7;
      }

      float f = (n5 >> 24 & 0xFF) / 255.0F;
      float f2 = (n5 >> 16 & 0xFF) / 255.0F;
      float f3 = (n5 >> 8 & 0xFF) / 255.0F;
      float f4 = (n5 & 0xFF) / 255.0F;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(f2, f3, f4, f);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION);
      worldRenderer.pos(n, n4, 0.0).endVertex();
      worldRenderer.pos(n3, n4, 0.0).endVertex();
      worldRenderer.pos(n3, n2, 0.0).endVertex();
      worldRenderer.pos(n, n2, 0.0).endVertex();
      tessellator.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public static void handleAmount(double d, double d2, double d3, double d4, int n) {
      if (d < d3) {
         double d5 = d;
         d = d3;
         d3 = d5;
      }

      if (d2 < d4) {
         double d6 = d2;
         d2 = d4;
         d4 = d6;
      }

      float f = (n >> 24 & 0xFF) / 255.0F;
      float f2 = (n >> 16 & 0xFF) / 255.0F;
      float f3 = (n >> 8 & 0xFF) / 255.0F;
      float f4 = (n & 0xFF) / 255.0F;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(f2, f3, f4, f);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION);
      worldRenderer.pos(d, d4, 0.0).endVertex();
      worldRenderer.pos(d3, d4, 0.0).endVertex();
      worldRenderer.pos(d3, d2, 0.0).endVertex();
      worldRenderer.pos(d, d2, 0.0).endVertex();
      tessellator.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public static void handleAmount(double d, double d2, float f, float f2, int n, int n2, double d3, double d4, float f3, float f4) {
      float f5 = 1.0F / f3;
      float f6 = 1.0F / f4;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(d, d2 + d4, 0.0).tex(f * f5, (f2 + n2) * f6).endVertex();
      worldRenderer.pos(d + d3, d2 + d4, 0.0).tex((f + n) * f5, (f2 + n2) * f6).endVertex();
      worldRenderer.pos(d + d3, d2, 0.0).tex((f + n) * f5, f2 * f6).endVertex();
      worldRenderer.pos(d, d2, 0.0).tex(f * f5, f2 * f6).endVertex();
      tessellator.draw();
   }

   public void drawCenteredString(FontRenderer fontRenderer, String string, int n, int n2, int n3) {
      fontRenderer.drawStringWithShadow(string, n - fontRenderer.calculateNumber(string) / 2, n2, n3);
   }

   public static void handleAmount(double d, double d2, int n, int n2, int n3, int n4) {
      float f = 0.00390625F;
      float f2 = 0.00390625F;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(d + 0.0, d2 + n4, zLevel).tex(n * f, (n2 + n4) * f2).endVertex();
      worldRenderer.pos(d + n3, d2 + n4, zLevel).tex((n + n3) * f, (n2 + n4) * f2).endVertex();
      worldRenderer.pos(d + n3, d2 + 0.0, zLevel).tex((n + n3) * f, n2 * f2).endVertex();
      worldRenderer.pos(d + 0.0, d2 + 0.0, zLevel).tex(n * f, n2 * f2).endVertex();
      tessellator.draw();
   }

   public void drawTexturedModalRect(int n, int n2, int n3, int n4, int n5, int n6) {
      float f = 0.00390625F;
      float f2 = 0.00390625F;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(n, n2 + n6, zLevel).tex(n3 * f, (n4 + n6) * f2).endVertex();
      worldRenderer.pos(n + n5, n2 + n6, zLevel).tex((n3 + n5) * f, (n4 + n6) * f2).endVertex();
      worldRenderer.pos(n + n5, n2, zLevel).tex((n3 + n5) * f, n4 * f2).endVertex();
      worldRenderer.pos(n, n2, zLevel).tex(n3 * f, n4 * f2).endVertex();
      tessellator.draw();
   }
}
