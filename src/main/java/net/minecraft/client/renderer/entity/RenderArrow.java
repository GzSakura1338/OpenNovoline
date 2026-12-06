package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderArrow extends Render<EntityArrow> {
   private static final ResourceLocation arrowTextures = new ResourceLocation("textures/entity/arrow.png");

   public RenderArrow(RenderManager renderManager) {
      super(renderManager);
   }

   public void doRender(EntityArrow entityArrow, double d, double d2, double d3, float f, float f2) {
      this.bindEntityTexture(entityArrow);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      GL11.glRotatef(entityArrow.prevRotationYaw + (entityArrow.rotationYaw - entityArrow.prevRotationYaw) * f2 - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entityArrow.prevRotationPitch + (entityArrow.rotationPitch - entityArrow.prevRotationPitch) * f2, 0.0F, 0.0F, 1.0F);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      int n = 0;
      float f3 = 0.0F;
      float f4 = 0.5F;
      float f5 = (0 + n * 10) / 32.0F;
      float f6 = (5 + n * 10) / 32.0F;
      float f7 = 0.0F;
      float f8 = 0.15625F;
      float f9 = (5 + n * 10) / 32.0F;
      float f10 = (10 + n * 10) / 32.0F;
      float f11 = 0.05625F;
      GlStateManager.enableRescaleNormal();
      float f12 = entityArrow.arrowShake - f2;
      if (f12 > 0.0F) {
         float f13 = -MathHelper.sin(f12 * 3.0F) * f12;
         GL11.glRotatef(f13, 0.0F, 0.0F, 1.0F);
      }

      GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(f11, f11, f11);
      GL11.glTranslatef(-4.0F, 0.0F, 0.0F);
      GL11.glNormal3f(f11, 0.0F, 0.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(-7.0, -2.0, -2.0).tex(f7, f9).endVertex();
      worldRenderer.pos(-7.0, -2.0, 2.0).tex(f8, f9).endVertex();
      worldRenderer.pos(-7.0, 2.0, 2.0).tex(f8, f10).endVertex();
      worldRenderer.pos(-7.0, 2.0, -2.0).tex(f7, f10).endVertex();
      tessellator.draw();
      GL11.glNormal3f(-f11, 0.0F, 0.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(-7.0, 2.0, -2.0).tex(f7, f9).endVertex();
      worldRenderer.pos(-7.0, 2.0, 2.0).tex(f8, f9).endVertex();
      worldRenderer.pos(-7.0, -2.0, 2.0).tex(f8, f10).endVertex();
      worldRenderer.pos(-7.0, -2.0, -2.0).tex(f7, f10).endVertex();
      tessellator.draw();

      for (int i = 0; i < 4; i++) {
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glNormal3f(0.0F, 0.0F, f11);
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
         worldRenderer.pos(-8.0, -2.0, 0.0).tex(f3, f5).endVertex();
         worldRenderer.pos(8.0, -2.0, 0.0).tex(f4, f5).endVertex();
         worldRenderer.pos(8.0, 2.0, 0.0).tex(f4, f6).endVertex();
         worldRenderer.pos(-8.0, 2.0, 0.0).tex(f3, f6).endVertex();
         tessellator.draw();
      }

      GlStateManager.disableRescaleNormal();
      GL11.glPopMatrix();
      super.doRender(entityArrow, d, d2, d3, f, f2);
   }

   public ResourceLocation getEntityTexture(EntityArrow entityArrow) {
      return arrowTextures;
   }
}
