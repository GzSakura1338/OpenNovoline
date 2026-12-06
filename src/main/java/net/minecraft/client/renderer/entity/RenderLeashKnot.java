package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelLeashKnot;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderLeashKnot extends Render<EntityLeashKnot> {
   private static final ResourceLocation leashKnotTextures = new ResourceLocation("textures/entity/lead_knot.png");
   private ModelLeashKnot leashKnotModel = new ModelLeashKnot();

   public void doRender(EntityLeashKnot entityLeashKnot, double d, double d2, double d3, float f, float f2) {
      GL11.glPushMatrix();
      GlStateManager.disableCull();
      GL11.glTranslatef((float)d, (float)d2, (float)d3);
      float f3 = 0.0625F;
      GlStateManager.enableRescaleNormal();
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      GlStateManager.enableAlpha();
      this.bindEntityTexture(entityLeashKnot);
      this.leashKnotModel.render(entityLeashKnot, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, f3);
      GL11.glPopMatrix();
      super.doRender(entityLeashKnot, d, d2, d3, f, f2);
   }

   public ResourceLocation getEntityTexture(EntityLeashKnot entityLeashKnot) {
      return leashKnotTextures;
   }

   public RenderLeashKnot(RenderManager renderManager) {
      super(renderManager);
   }
}
