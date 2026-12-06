package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBat;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderBat extends RenderLiving<EntityBat> {
   private static final ResourceLocation batTextures = new ResourceLocation("textures/entity/bat.png");

   public void preRenderCallback(EntityBat entityBat, float f) {
      GL11.glScalef(0.35F, 0.35F, 0.35F);
   }

   public void rotateCorpse(EntityBat entityBat, float f, float f2, float f3) {
      if (!entityBat.getIsBatHanging()) {
         GL11.glTranslatef(0.0F, MathHelper.cos(f * 0.3F) * 0.1F, 0.0F);
      } else {
         GL11.glTranslatef(0.0F, -0.1F, 0.0F);
      }

      super.rotateCorpse(entityBat, f, f2, f3);
   }

   public RenderBat(RenderManager renderManager) {
      super(renderManager, new ModelBat(), 0.25F);
   }

   public ResourceLocation getEntityTexture(EntityBat entityBat) {
      return batTextures;
   }
}
