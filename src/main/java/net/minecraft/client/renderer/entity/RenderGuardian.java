package net.minecraft.client.renderer.entity;

import wtf.novoline.utils.Vec3d;
import net.minecraft.client.model.ModelGuardian;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderGuardian extends RenderLiving<EntityGuardian> {
   private static final ResourceLocation GUARDIAN_TEXTURE = new ResourceLocation("textures/entity/guardian.png");
   private static final ResourceLocation GUARDIAN_ELDER_TEXTURE = new ResourceLocation("textures/entity/guardian_elder.png");
   private static final ResourceLocation GUARDIAN_BEAM_TEXTURE = new ResourceLocation("textures/entity/guardian_beam.png");
   public int beamTextureVersion = ((ModelGuardian)this.mainModel).getModelVersion();

   public RenderGuardian(RenderManager renderManager) {
      super(renderManager, new ModelGuardian(), 0.5F);
   }

   private Vec3d getInterpolatedPosition(EntityLivingBase entityLivingBase, double d, float f) {
      double d2 = entityLivingBase.lastTickPosX + (entityLivingBase.posX - entityLivingBase.lastTickPosX) * f;
      double d3 = d + entityLivingBase.lastTickPosY + (entityLivingBase.posY - entityLivingBase.lastTickPosY) * f;
      double d4 = entityLivingBase.lastTickPosZ + (entityLivingBase.posZ - entityLivingBase.lastTickPosZ) * f;
      return new Vec3d(d2, d3, d4);
   }

   public boolean shouldRender(EntityGuardian entityGuardian, ICamera iCamera, double d, double d2, double d3) {
      if (super.shouldRender((EntityGuardian)entityGuardian, iCamera, d, d2, d3)) {
         return true;
      } else {
         if (entityGuardian.hasTargetedEntity()) {
            EntityLivingBase targetedEntity = entityGuardian.getTargetedEntity();
            if (targetedEntity != null) {
               Vec3d vec3d = this.getInterpolatedPosition(targetedEntity, targetedEntity.height * 0.5, 1.0F);
               Vec3d vec3d2 = this.getInterpolatedPosition(entityGuardian, entityGuardian.getEyeHeight(), 1.0F);
               return iCamera.isBoundingBoxInFrustum(
                  AxisAlignedBB.fromBounds(vec3d2.doubleValue, vec3d2.doubleValue3, vec3d2.doubleValue2, vec3d.doubleValue, vec3d.doubleValue3, vec3d.doubleValue2)
               );
            }
         }

         return false;
      }
   }

   public void preRenderCallback(EntityGuardian entityGuardian, float f) {
      if (entityGuardian.isElder()) {
         GL11.glScalef(2.35F, 2.35F, 2.35F);
      }
   }

   public ResourceLocation getEntityTexture(EntityGuardian entityGuardian) {
      return entityGuardian.isElder() ? GUARDIAN_ELDER_TEXTURE : GUARDIAN_TEXTURE;
   }

   public void doRender(EntityGuardian entityGuardian, double d, double d2, double d3, float f, float f2) {
      if (this.beamTextureVersion != ((ModelGuardian)this.mainModel).getModelVersion()) {
         this.mainModel = new ModelGuardian();
         this.beamTextureVersion = ((ModelGuardian)this.mainModel).getModelVersion();
      }

      super.doRender((EntityGuardian)entityGuardian, d, d2, d3, f, f2);
      EntityLivingBase targetedEntity = entityGuardian.getTargetedEntity();
      if (targetedEntity != null) {
         float f3 = entityGuardian.getAttackAnimationScale(f2);
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         this.bindTexture(GUARDIAN_BEAM_TEXTURE);
         GL11.glTexParameterf(3553, 10242, 10497.0F);
         GL11.glTexParameterf(3553, 10243, 10497.0F);
         GlStateManager.disableLighting();
         GlStateManager.disableCull();
         GlStateManager.disableBlend();
         GlStateManager.depthMask(true);
         float f4 = 240.0F;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, f4, f4);
         GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
         float f5 = (float)entityGuardian.worldObj.getTotalWorldTime() + f2;
         float f6 = f5 * 0.5F % 1.0F;
         float eyeHeight = entityGuardian.getEyeHeight();
         GL11.glPushMatrix();
         GL11.glTranslatef((float)d, (float)d2 + eyeHeight, (float)d3);
         Vec3d vec3d = this.getInterpolatedPosition(targetedEntity, targetedEntity.height * 0.5, f2);
         Vec3d vec3d2 = this.getInterpolatedPosition(entityGuardian, eyeHeight, f2);
         Vec3d vec3d3 = vec3d.computeVec3d3(vec3d2);
         double d4 = vec3d3.getAmount4() + 1.0;
         vec3d3 = vec3d3.getVec3d();
         float f8 = (float)Math.acos(vec3d3.doubleValue3);
         float f9 = (float)Math.atan2(vec3d3.doubleValue2, vec3d3.doubleValue);
         GL11.glRotatef(((float) (Math.PI / 2) + -f9) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(f8 * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         int n = 1;
         double d5 = f5 * 0.05 * (1.0 - (n & 1) * 2.5);
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         float f10 = f3 * f3;
         int n2 = 64 + (int)(f10 * 240.0F);
         int n3 = 32 + (int)(f10 * 192.0F);
         int n4 = 128 - (int)(f10 * 64.0F);
         double d6 = n * 0.2;
         double d7 = d6 * 1.41;
         double d8 = 0.0 + MathHelper.calculateAmount2(d5 + (Math.PI * 3.0 / 4.0)) * d7;
         double d9 = 0.0 + MathHelper.calculateAmount(d5 + (Math.PI * 3.0 / 4.0)) * d7;
         double d10 = 0.0 + MathHelper.calculateAmount2(d5 + (Math.PI / 4)) * d7;
         double d11 = 0.0 + MathHelper.calculateAmount(d5 + (Math.PI / 4)) * d7;
         double d12 = 0.0 + MathHelper.calculateAmount2(d5 + (Math.PI * 5.0 / 4.0)) * d7;
         double d13 = 0.0 + MathHelper.calculateAmount(d5 + (Math.PI * 5.0 / 4.0)) * d7;
         double d14 = 0.0 + MathHelper.calculateAmount2(d5 + (Math.PI * 7.0 / 4.0)) * d7;
         double d15 = 0.0 + MathHelper.calculateAmount(d5 + (Math.PI * 7.0 / 4.0)) * d7;
         double d16 = 0.0 + MathHelper.calculateAmount2(d5 + Math.PI) * d6;
         double d17 = 0.0 + MathHelper.calculateAmount(d5 + Math.PI) * d6;
         double d18 = 0.0 + MathHelper.calculateAmount2(d5 + 0.0) * d6;
         double d19 = 0.0 + MathHelper.calculateAmount(d5 + 0.0) * d6;
         double d20 = 0.0 + MathHelper.calculateAmount2(d5 + (Math.PI / 2)) * d6;
         double d21 = 0.0 + MathHelper.calculateAmount(d5 + (Math.PI / 2)) * d6;
         double d22 = 0.0 + MathHelper.calculateAmount2(d5 + (Math.PI * 3.0 / 2.0)) * d6;
         double d23 = 0.0 + MathHelper.calculateAmount(d5 + (Math.PI * 3.0 / 2.0)) * d6;
         double d24 = -1.0F + f6;
         double d25 = d4 * (0.5 / d6) + d24;
         worldRenderer.pos(d16, d4, d17).tex(0.4999, d25).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d16, 0.0, d17).tex(0.4999, d24).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d18, 0.0, d19).tex(0.0, d24).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d18, d4, d19).tex(0.0, d25).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d20, d4, d21).tex(0.4999, d25).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d20, 0.0, d21).tex(0.4999, d24).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d22, 0.0, d23).tex(0.0, d24).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d22, d4, d23).tex(0.0, d25).color(n2, n3, n4, 255).endVertex();
         double d26 = 0.0;
         if (entityGuardian.ticksExisted % 2 == 0) {
            d26 = 0.5;
         }

         worldRenderer.pos(d8, d4, d9).tex(0.5, d26 + 0.5).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d10, d4, d11).tex(1.0, d26 + 0.5).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d14, d4, d15).tex(1.0, d26).color(n2, n3, n4, 255).endVertex();
         worldRenderer.pos(d12, d4, d13).tex(0.5, d26).color(n2, n3, n4, 255).endVertex();
         tessellator.draw();
         GL11.glPopMatrix();
      }
   }
}
