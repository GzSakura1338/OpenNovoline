package net.optifine.model;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelSprite {
   private float minV;
   private int textureOffsetY;
   private int sizeY;
   private int sizeX;
   private float maxU;
   private int sizeZ;
   private float sizeAdd;
   private ModelRenderer modelRenderer = null;
   private float posZ;
   private float posY;
   private float minU;
   private float posX;
   private int textureOffsetX = 0;
   private float maxV;

   public void render(Tessellator tessellator, float f) {
      GL11.glTranslatef(this.posX * f, this.posY * f, this.posZ * f);
      float f2 = this.minU;
      float f3 = this.maxU;
      float f4 = this.minV;
      float f5 = this.maxV;
      if (this.modelRenderer.mirror) {
         f2 = this.maxU;
         f3 = this.minU;
      }

      if (this.modelRenderer.mirrorV) {
         f4 = this.maxV;
         f5 = this.minV;
      }

      renderItemIn2D(tessellator, f2, f4, f3, f5, this.sizeX, this.sizeY, f * this.sizeZ, this.modelRenderer.textureWidth, this.modelRenderer.textureHeight);
      GL11.glTranslatef(-this.posX * f, -this.posY * f, -this.posZ * f);
   }

   public static void renderItemIn2D(Tessellator tessellator, float f, float f2, float f3, float f4, int n, int n2, float f5, float f6, float f7) {
      if (f5 < 6.25E-4F) {
         f5 = 6.25E-4F;
      }

      float f8 = f3 - f;
      float f9 = f4 - f2;
      double d = MathHelper.abs(f8) * (f6 / 16.0F);
      double d2 = MathHelper.abs(f9) * (f7 / 16.0F);
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GL11.glNormal3f(0.0F, 0.0F, -1.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(0.0, d2, 0.0).tex(f, f4).endVertex();
      worldRenderer.pos(d, d2, 0.0).tex(f3, f4).endVertex();
      worldRenderer.pos(d, 0.0, 0.0).tex(f3, f2).endVertex();
      worldRenderer.pos(0.0, 0.0, 0.0).tex(f, f2).endVertex();
      tessellator.draw();
      GL11.glNormal3f(0.0F, 0.0F, 1.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(0.0, 0.0, f5).tex(f, f2).endVertex();
      worldRenderer.pos(d, 0.0, f5).tex(f3, f2).endVertex();
      worldRenderer.pos(d, d2, f5).tex(f3, f4).endVertex();
      worldRenderer.pos(0.0, d2, f5).tex(f, f4).endVertex();
      tessellator.draw();
      float f10 = 0.5F * f8 / n;
      float f11 = 0.5F * f9 / n2;
      GL11.glNormal3f(-1.0F, 0.0F, 0.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);

      for (int i = 0; i < n; i++) {
         float f12 = (float)i / n;
         float f13 = f + f8 * f12 + f10;
         worldRenderer.pos(f12 * d, d2, f5).tex(f13, f4).endVertex();
         worldRenderer.pos(f12 * d, d2, 0.0).tex(f13, f4).endVertex();
         worldRenderer.pos(f12 * d, 0.0, 0.0).tex(f13, f2).endVertex();
         worldRenderer.pos(f12 * d, 0.0, f5).tex(f13, f2).endVertex();
      }

      tessellator.draw();
      GL11.glNormal3f(1.0F, 0.0F, 0.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);

      for (int j = 0; j < n; j++) {
         float f14 = (float)j / n;
         float f15 = f + f8 * f14 + f10;
         float f16 = f14 + 1.0F / n;
         worldRenderer.pos(f16 * d, 0.0, f5).tex(f15, f2).endVertex();
         worldRenderer.pos(f16 * d, 0.0, 0.0).tex(f15, f2).endVertex();
         worldRenderer.pos(f16 * d, d2, 0.0).tex(f15, f4).endVertex();
         worldRenderer.pos(f16 * d, d2, f5).tex(f15, f4).endVertex();
      }

      tessellator.draw();
      GL11.glNormal3f(0.0F, 1.0F, 0.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);

      for (int k = 0; k < n2; k++) {
         float f17 = (float)k / n2;
         float f18 = f2 + f9 * f17 + f11;
         float f19 = f17 + 1.0F / n2;
         worldRenderer.pos(0.0, f19 * d2, f5).tex(f, f18).endVertex();
         worldRenderer.pos(d, f19 * d2, f5).tex(f3, f18).endVertex();
         worldRenderer.pos(d, f19 * d2, 0.0).tex(f3, f18).endVertex();
         worldRenderer.pos(0.0, f19 * d2, 0.0).tex(f, f18).endVertex();
      }

      tessellator.draw();
      GL11.glNormal3f(0.0F, -1.0F, 0.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);

      for (int l = 0; l < n2; l++) {
         float f20 = (float)l / n2;
         float f21 = f2 + f9 * f20 + f11;
         worldRenderer.pos(d, f20 * d2, f5).tex(f3, f21).endVertex();
         worldRenderer.pos(0.0, f20 * d2, f5).tex(f, f21).endVertex();
         worldRenderer.pos(0.0, f20 * d2, 0.0).tex(f, f21).endVertex();
         worldRenderer.pos(d, f20 * d2, 0.0).tex(f3, f21).endVertex();
      }

      tessellator.draw();
   }

   public ModelSprite(ModelRenderer modelRenderer, int n, int n2, float posX, float posY, float posZ, int n3, int n4, int sizeZ, float sizeAdd) {
      this.textureOffsetY = 0;
      this.posX = 0.0F;
      this.posY = 0.0F;
      this.posZ = 0.0F;
      this.sizeX = 0;
      this.sizeY = 0;
      this.sizeZ = 0;
      this.sizeAdd = 0.0F;
      this.minU = 0.0F;
      this.minV = 0.0F;
      this.maxU = 0.0F;
      this.maxV = 0.0F;
      this.modelRenderer = modelRenderer;
      this.textureOffsetX = n;
      this.textureOffsetY = n2;
      this.posX = posX;
      this.posY = posY;
      this.posZ = posZ;
      this.sizeX = n3;
      this.sizeY = n4;
      this.sizeZ = sizeZ;
      this.sizeAdd = sizeAdd;
      this.minU = n / modelRenderer.textureWidth;
      this.minV = n2 / modelRenderer.textureHeight;
      this.maxU = (n + n3) / modelRenderer.textureWidth;
      this.maxV = (n2 + n4) / modelRenderer.textureHeight;
   }
}
