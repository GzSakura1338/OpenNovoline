package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderPainting extends Render<EntityPainting> {
   private static final ResourceLocation KRISTOFFER_PAINTING_TEXTURE = new ResourceLocation("textures/painting/paintings_kristoffer_zetterstrand.png");

   public void doRender(EntityPainting entityPainting, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      GL11.glTranslated(d, d2, d3);
      GL11.glRotatef(180.0F - f, 0.0F, 1.0F, 0.0F);
      GlStateManager.enableRescaleNormal();
      this.bindEntityTexture(entityPainting);
      EntityPainting.EnumArt enumArt = entityPainting.art;
      float f3 = 0.0625F;
      GL11.glScalef(f3, f3, f3);
      this.renderPainting(entityPainting, enumArt.sizeX, enumArt.sizeY, enumArt.offsetX, enumArt.offsetY);
      GlStateManager.disableRescaleNormal();
      GL11.glPopMatrix();
      super.doRender(entityPainting, d, d2, d3, f, f2);
   }

   private void renderPainting(EntityPainting entityPainting, int n, int n2, int n3, int n4) {
      float f = -n / 2.0F;
      float f2 = -n2 / 2.0F;
      float f3 = 0.5F;
      float f4 = 0.75F;
      float f5 = 0.8125F;
      float f6 = 0.0F;
      float f7 = 0.0625F;
      float f8 = 0.75F;
      float f9 = 0.8125F;
      float f10 = 0.001953125F;
      float f11 = 0.001953125F;
      float f12 = 0.7519531F;
      float f13 = 0.7519531F;
      float f14 = 0.0F;
      float f15 = 0.0625F;

      for (int i = 0; i < n / 16; i++) {
         for (int j = 0; j < n2 / 16; j++) {
            float f16 = f + (i + 1) * 16;
            float f17 = f + i * 16;
            float f18 = f2 + (j + 1) * 16;
            float f19 = f2 + j * 16;
            this.setLightmap(entityPainting, (f16 + f17) / 2.0F, (f18 + f19) / 2.0F);
            float f20 = (n3 + n - i * 16) / 256.0F;
            float f21 = (n3 + n - (i + 1) * 16) / 256.0F;
            float f22 = (n4 + n2 - j * 16) / 256.0F;
            float f23 = (n4 + n2 - (j + 1) * 16) / 256.0F;
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
            worldRenderer.pos(f16, f19, -f3).tex(f21, f22).normal(0.0F, 0.0F, -1.0F).endVertex();
            worldRenderer.pos(f17, f19, -f3).tex(f20, f22).normal(0.0F, 0.0F, -1.0F).endVertex();
            worldRenderer.pos(f17, f18, -f3).tex(f20, f23).normal(0.0F, 0.0F, -1.0F).endVertex();
            worldRenderer.pos(f16, f18, -f3).tex(f21, f23).normal(0.0F, 0.0F, -1.0F).endVertex();
            worldRenderer.pos(f16, f18, f3).tex(f4, f6).normal(0.0F, 0.0F, 1.0F).endVertex();
            worldRenderer.pos(f17, f18, f3).tex(f5, f6).normal(0.0F, 0.0F, 1.0F).endVertex();
            worldRenderer.pos(f17, f19, f3).tex(f5, f7).normal(0.0F, 0.0F, 1.0F).endVertex();
            worldRenderer.pos(f16, f19, f3).tex(f4, f7).normal(0.0F, 0.0F, 1.0F).endVertex();
            worldRenderer.pos(f16, f18, -f3).tex(f8, f10).normal(0.0F, 1.0F, 0.0F).endVertex();
            worldRenderer.pos(f17, f18, -f3).tex(f9, f10).normal(0.0F, 1.0F, 0.0F).endVertex();
            worldRenderer.pos(f17, f18, f3).tex(f9, f11).normal(0.0F, 1.0F, 0.0F).endVertex();
            worldRenderer.pos(f16, f18, f3).tex(f8, f11).normal(0.0F, 1.0F, 0.0F).endVertex();
            worldRenderer.pos(f16, f19, f3).tex(f8, f10).normal(0.0F, -1.0F, 0.0F).endVertex();
            worldRenderer.pos(f17, f19, f3).tex(f9, f10).normal(0.0F, -1.0F, 0.0F).endVertex();
            worldRenderer.pos(f17, f19, -f3).tex(f9, f11).normal(0.0F, -1.0F, 0.0F).endVertex();
            worldRenderer.pos(f16, f19, -f3).tex(f8, f11).normal(0.0F, -1.0F, 0.0F).endVertex();
            worldRenderer.pos(f16, f18, f3).tex(f13, f14).normal(-1.0F, 0.0F, 0.0F).endVertex();
            worldRenderer.pos(f16, f19, f3).tex(f13, f15).normal(-1.0F, 0.0F, 0.0F).endVertex();
            worldRenderer.pos(f16, f19, -f3).tex(f12, f15).normal(-1.0F, 0.0F, 0.0F).endVertex();
            worldRenderer.pos(f16, f18, -f3).tex(f12, f14).normal(-1.0F, 0.0F, 0.0F).endVertex();
            worldRenderer.pos(f17, f18, -f3).tex(f13, f14).normal(1.0F, 0.0F, 0.0F).endVertex();
            worldRenderer.pos(f17, f19, -f3).tex(f13, f15).normal(1.0F, 0.0F, 0.0F).endVertex();
            worldRenderer.pos(f17, f19, f3).tex(f12, f15).normal(1.0F, 0.0F, 0.0F).endVertex();
            worldRenderer.pos(f17, f18, f3).tex(f12, f14).normal(1.0F, 0.0F, 0.0F).endVertex();
            tessellator.draw();
         }
      }
   }

   private void setLightmap(EntityPainting entityPainting, float f, float f2) {
      int n = MathHelper.floor_double(entityPainting.posX);
      int n2 = MathHelper.floor_double(entityPainting.posY + f2 / 16.0F);
      int n3 = MathHelper.floor_double(entityPainting.posZ);
      EnumFacing enumFacing = entityPainting.facingDirection;
      if (enumFacing == EnumFacing.NORTH) {
         n = MathHelper.floor_double(entityPainting.posX + f / 16.0F);
      }

      if (enumFacing == EnumFacing.WEST) {
         n3 = MathHelper.floor_double(entityPainting.posZ - f / 16.0F);
      }

      if (enumFacing == EnumFacing.SOUTH) {
         n = MathHelper.floor_double(entityPainting.posX - f / 16.0F);
      }

      if (enumFacing == EnumFacing.EAST) {
         n3 = MathHelper.floor_double(entityPainting.posZ + f / 16.0F);
      }

      int n4 = this.renderManager.worldObj.getCombinedLight(new BlockPos(n, n2, n3), 0);
      int n5 = n4 % 65536;
      int n6 = n4 / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n5, n6);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public RenderPainting(RenderManager renderManager) {
      super(renderManager);
   }

   public ResourceLocation getEntityTexture(EntityPainting entityPainting) {
      return KRISTOFFER_PAINTING_TEXTURE;
   }
}
