package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderChicken extends RenderLiving<EntityChicken> {
   private static final ResourceLocation chickenTextures = new ResourceLocation("textures/entity/chicken.png");

   public RenderChicken(RenderManager renderManager, ModelBase mainModel, float shadowSize) {
      super(renderManager, mainModel, shadowSize);
   }

   public ResourceLocation getEntityTexture(EntityChicken entityChicken) {
      return chickenTextures;
   }

   public float handleRotationFloat(EntityChicken entityChicken, float f) {
      float f2 = entityChicken.prevWingRotation + (entityChicken.wingRotation - entityChicken.prevWingRotation) * f;
      float f3 = entityChicken.prevDestPos + (entityChicken.destPos - entityChicken.prevDestPos) * f;
      return (MathHelper.sin(f2) + 1.0F) * f3;
   }
}
