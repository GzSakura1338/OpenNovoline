package net.minecraft.client.renderer.entity;

import wtf.novoline.utils.Vec3d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderFish extends Render<EntityFishHook> {
   private static final ResourceLocation FISH_PARTICLES = new ResourceLocation("textures/particle/particles.png");

   public RenderFish(RenderManager renderManager) {
      super(renderManager);
   }

   public void doRender(EntityFishHook entityFishHook, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      GlStateManager.enableRescaleNormal();
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      this.bindEntityTexture(entityFishHook);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
      worldRenderer.pos(-0.5, -0.5, 0.0).tex(0.0625, 0.1875).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(0.5, -0.5, 0.0).tex(0.125, 0.1875).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(0.5, 0.5, 0.0).tex(0.125, 0.125).normal(0.0F, 1.0F, 0.0F).endVertex();
      worldRenderer.pos(-0.5, 0.5, 0.0).tex(0.0625, 0.125).normal(0.0F, 1.0F, 0.0F).endVertex();
      tessellator.draw();
      GlStateManager.disableRescaleNormal();
      GL11.glPopMatrix();
      if (entityFishHook.angler != null) {
         float f3 = entityFishHook.angler.getSwingProgress(f2);
         float f4 = MathHelper.sin((float)Math.sqrt(f3) * (float) Math.PI);
         Vec3d vec3d = new Vec3d(-0.36, 0.03, 0.35);
         vec3d = vec3d.computeVec3d(
            -(entityFishHook.angler.prevRotationPitch + (entityFishHook.angler.rotationPitch - entityFishHook.angler.prevRotationPitch) * f2) * (float) Math.PI / 180.0F
         );
         vec3d = vec3d.computeVec3d2(
            -(entityFishHook.angler.prevRotationYaw + (entityFishHook.angler.rotationYaw - entityFishHook.angler.prevRotationYaw) * f2) * (float) Math.PI / 180.0F
         );
         vec3d = vec3d.computeVec3d2(f4 * 0.5F);
         vec3d = vec3d.computeVec3d(-f4 * 0.7F);
         double d4 = entityFishHook.angler.prevPosX + (entityFishHook.angler.posX - entityFishHook.angler.prevPosX) * f2 + vec3d.doubleValue;
         double d5 = entityFishHook.angler.prevPosY + (entityFishHook.angler.posY - entityFishHook.angler.prevPosY) * f2 + vec3d.doubleValue3;
         double d6 = entityFishHook.angler.prevPosZ + (entityFishHook.angler.posZ - entityFishHook.angler.prevPosZ) * f2 + vec3d.doubleValue2;
         double eyeHeight = entityFishHook.angler.getEyeHeight();
         if (this.renderManager.options != null && this.renderManager.options.getNumber() > 0 || entityFishHook.angler != Minecraft.getMinecraft().thePlayer) {
            float f5 = (entityFishHook.angler.prevRenderYawOffset + (entityFishHook.angler.renderYawOffset - entityFishHook.angler.prevRenderYawOffset) * f2) * (float) Math.PI / 180.0F;
            double d8 = MathHelper.sin(f5);
            double d9 = MathHelper.cos(f5);
            d4 = entityFishHook.angler.prevPosX + (entityFishHook.angler.posX - entityFishHook.angler.prevPosX) * f2 - d9 * 0.35 - d8 * 0.8;
            d5 = entityFishHook.angler.prevPosY + eyeHeight + (entityFishHook.angler.posY - entityFishHook.angler.prevPosY) * f2 - 0.45;
            d6 = entityFishHook.angler.prevPosZ + (entityFishHook.angler.posZ - entityFishHook.angler.prevPosZ) * f2 - d8 * 0.35 + d9 * 0.8;
            eyeHeight = entityFishHook.angler.isSneaking() ? -0.1875 : 0.0;
         }

         double d10 = entityFishHook.prevPosX + (entityFishHook.posX - entityFishHook.prevPosX) * f2;
         double d11 = entityFishHook.prevPosY + (entityFishHook.posY - entityFishHook.prevPosY) * f2 + 0.25;
         double d12 = entityFishHook.prevPosZ + (entityFishHook.posZ - entityFishHook.prevPosZ) * f2;
         double d13 = (float)(d4 - d10);
         double d14 = (float)(d5 - d11) + eyeHeight;
         double d15 = (float)(d6 - d12);
         GlStateManager.disableTexture2D();
         GlStateManager.disableLighting();
         worldRenderer.begin(3, DefaultVertexFormats.POSITION_COLOR);

         for (int i = 0; i <= 16; i++) {
            float f6 = i / 16.0F;
            worldRenderer.pos(d + d13 * f6, d2 + d14 * (f6 * f6 + f6) * 0.5 + 0.25, d3 + d15 * f6).color(0, 0, 0, 255).endVertex();
         }

         tessellator.draw();
         GlStateManager.enableLighting();
         GlStateManager.enableTexture2D();
         super.doRender(entityFishHook, d, d2, d3, f, f2);
      }
   }

   public ResourceLocation getEntityTexture(EntityFishHook entityFishHook) {
      return FISH_PARTICLES;
   }
}
