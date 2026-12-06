package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MathHelper;
import net.optifine.shaders.Shaders;

public abstract class RenderLiving<T extends EntityLiving> extends RendererLivingEntity<T> {
   private double interpolateValue(double d, double d2, double d3) {
      return d + (d2 - d) * d3;
   }

   public void setLightmap(T t, float f) {
      int n = t.getBrightnessForRender(f);
      int n2 = n % 65536;
      int n3 = n / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, n2, n3);
   }

   public boolean canRenderName(T t) {
      return super.canRenderName((T)t) && (t.getAlwaysRenderNameTagForRender() || t.hasCustomName() && t == this.renderManager.pointedEntity);
   }

   public RenderLiving(RenderManager renderManager, ModelBase mainModel, float shadowSize) {
      super(renderManager, mainModel, shadowSize);
   }

   public boolean shouldRender(T t, ICamera iCamera, double d, double d2, double d3) {
      if (super.shouldRender((T)t, iCamera, d, d2, d3)) {
         return true;
      } else if (t.getLeashed() && t.getLeashedToEntity() != null) {
         Entity leashedToEntity = t.getLeashedToEntity();
         return iCamera.isBoundingBoxInFrustum(leashedToEntity.getEntityBoundingBox());
      } else {
         return false;
      }
   }

   public void renderLeash(T t, double d, double d2, double d3, float f, float f2) {
      if (!Shaders.shaderPackLoaded || !Shaders.isShadowPass) {
         Entity leashedToEntity = t.getLeashedToEntity();
         if (leashedToEntity != null) {
            d2 -= (1.6 - t.height) * 0.5;
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            double d4 = this.interpolateValue(leashedToEntity.prevRotationYaw, leashedToEntity.rotationYaw, f2 * 0.5F) * (float) (Math.PI / 180.0);
            double d5 = this.interpolateValue(leashedToEntity.prevRotationPitch, leashedToEntity.rotationPitch, f2 * 0.5F) * (float) (Math.PI / 180.0);
            double d6 = MathHelper.calculateAmount2(d4);
            double d7 = MathHelper.calculateAmount(d4);
            double d8 = MathHelper.calculateAmount(d5);
            if (leashedToEntity instanceof EntityHanging) {
               d6 = 0.0;
               d7 = 0.0;
               d8 = -1.0;
            }

            double d9 = MathHelper.calculateAmount2(d5);
            double d10 = this.interpolateValue(leashedToEntity.prevPosX, leashedToEntity.posX, f2) - d6 * 0.7 - d7 * 0.5 * d9;
            double d11 = this.interpolateValue(leashedToEntity.prevPosY + leashedToEntity.getEyeHeight() * 0.7, leashedToEntity.posY + leashedToEntity.getEyeHeight() * 0.7, f2)
               - d8 * 0.5
               - 0.25;
            double d12 = this.interpolateValue(leashedToEntity.prevPosZ, leashedToEntity.posZ, f2) - d7 * 0.7 + d6 * 0.5 * d9;
            double d13 = this.interpolateValue(t.prevRenderYawOffset, t.renderYawOffset, f2) * (float) (Math.PI / 180.0) + (Math.PI / 2);
            d6 = (double)MathHelper.calculateAmount2(d13) * t.width * 0.4;
            d7 = (double)MathHelper.calculateAmount(d13) * t.width * 0.4;
            double d14 = this.interpolateValue(t.prevPosX, t.posX, f2) + d6;
            double d15 = this.interpolateValue(t.prevPosY, t.posY, f2);
            double d16 = this.interpolateValue(t.prevPosZ, t.posZ, f2) + d7;
            d += d6;
            d3 += d7;
            double d17 = (float)(d10 - d14);
            double d18 = (float)(d11 - d15);
            double d19 = (float)(d12 - d16);
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            if (Shaders.shaderPackLoaded) {
               Shaders.handleNumber(1);
            }

            worldRenderer.begin(5, DefaultVertexFormats.POSITION_COLOR);

            for (int i = 0; i <= 24; i++) {
               float f3 = 0.5F;
               float f4 = 0.4F;
               float f5 = 0.3F;
               if (i % 2 == 0) {
                  f3 *= 0.7F;
                  f4 *= 0.7F;
                  f5 *= 0.7F;
               }

               float f6 = i / 24.0F;
               worldRenderer.pos(d + d17 * f6 + 0.0, d2 + d18 * (f6 * f6 + f6) * 0.5 + ((24.0F - i) / 18.0F + 0.125F), d3 + d19 * f6)
                  .color(f3, f4, f5, 1.0F)
                  .endVertex();
               worldRenderer.pos(
                     d + d17 * f6 + 0.025,
                     d2 + d18 * (f6 * f6 + f6) * 0.5 + ((24.0F - i) / 18.0F + 0.125F) + 0.025,
                     d3 + d19 * f6
                  )
                  .color(f3, f4, f5, 1.0F)
                  .endVertex();
            }

            tessellator.draw();
            worldRenderer.begin(5, DefaultVertexFormats.POSITION_COLOR);

            for (int j = 0; j <= 24; j++) {
               float f7 = 0.5F;
               float f8 = 0.4F;
               float f9 = 0.3F;
               if (j % 2 == 0) {
                  f7 *= 0.7F;
                  f8 *= 0.7F;
                  f9 *= 0.7F;
               }

               float f10 = j / 24.0F;
               worldRenderer.pos(
                     d + d17 * f10 + 0.0,
                     d2 + d18 * (f10 * f10 + f10) * 0.5 + ((24.0F - j) / 18.0F + 0.125F) + 0.025,
                     d3 + d19 * f10
                  )
                  .color(f7, f8, f9, 1.0F)
                  .endVertex();
               worldRenderer.pos(
                     d + d17 * f10 + 0.025,
                     d2 + d18 * (f10 * f10 + f10) * 0.5 + ((24.0F - j) / 18.0F + 0.125F),
                     d3 + d19 * f10 + 0.025
                  )
                  .color(f7, f8, f9, 1.0F)
                  .endVertex();
            }

            tessellator.draw();
            if (Shaders.shaderPackLoaded) {
               Shaders.handleNumber(16);
            }

            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.enableCull();
         }
      }
   }

   public void doRender(T t, double d, double d2, double d3, float f, float f2) {
      super.doRender((T)t, d, d2, d3, f, f2);
      this.renderLeash((T)t, d, d2, d3, f, f2);
   }
}
