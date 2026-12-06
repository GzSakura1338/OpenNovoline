package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelMagmaCube;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderMagmaCube extends RenderLiving<EntityMagmaCube> {
   private static final ResourceLocation magmaCubeTextures = new ResourceLocation("textures/entity/slime/magmacube.png");

   public RenderMagmaCube(RenderManager renderManager) {
      super(renderManager, new ModelMagmaCube(), 0.25F);
   }

   public ResourceLocation getEntityTexture(EntityMagmaCube entityMagmaCube) {
      return magmaCubeTextures;
   }

   public void preRenderCallback(EntityMagmaCube entityMagmaCube, float f) {
      int slimeSize = entityMagmaCube.getSlimeSize();
      float f2 = (entityMagmaCube.prevSquishFactor + (entityMagmaCube.squishFactor - entityMagmaCube.prevSquishFactor) * f) / (slimeSize * 0.5F + 1.0F);
      float f3 = 1.0F / (f2 + 1.0F);
      float f4 = slimeSize;
      GL11.glScalef(f3 * f4, 1.0F / f3 * f4, f3 * f4);
   }
}
