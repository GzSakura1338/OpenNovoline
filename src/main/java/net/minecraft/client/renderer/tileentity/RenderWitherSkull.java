package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.model.ModelSkeletonHead;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderWitherSkull extends Render<EntityWitherSkull> {
   private static final ResourceLocation invulnerableWitherTextures = new ResourceLocation("textures/entity/wither/wither_invulnerable.png");
   private static final ResourceLocation witherTextures = new ResourceLocation("textures/entity/wither/wither.png");
   private final ModelSkeletonHead skeletonHeadModel = new ModelSkeletonHead();

   private float interpolateRotation(float f, float f2, float f3) {
      float f4 = f2 - f;

      while (f4 < -180.0F) {
         f4 += 360.0F;
      }

      while (f4 >= 180.0F) {
         f4 -= 360.0F;
      }

      return f + f3 * f4;
   }

   public RenderWitherSkull(RenderManager renderManager) {
      super(renderManager);
   }

   public void doRender(EntityWitherSkull entityWitherSkull, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      GlStateManager.disableCull();
      float f3 = this.interpolateRotation(entityWitherSkull.prevRotationYaw, entityWitherSkull.rotationYaw, f2);
      float f4 = entityWitherSkull.prevRotationPitch + (entityWitherSkull.rotationPitch - entityWitherSkull.prevRotationPitch) * f2;
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      float f5 = 0.0625F;
      GlStateManager.enableRescaleNormal();
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      GlStateManager.enableAlpha();
      this.bindEntityTexture(entityWitherSkull);
      this.skeletonHeadModel.render(entityWitherSkull, 0.0F, 0.0F, 0.0F, f3, f4, f5);
      GL11.glPopMatrix();
      super.doRender(entityWitherSkull, d, d2, d3, f, f2);
   }

   public ResourceLocation getEntityTexture(EntityWitherSkull entityWitherSkull) {
      return entityWitherSkull.isInvulnerable() ? invulnerableWitherTextures : witherTextures;
   }
}
