package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerWolfCollar;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;

public class RenderWolf extends RenderLiving<EntityWolf> {
   private static final ResourceLocation wolfTextures = new ResourceLocation("textures/entity/wolf/wolf.png");
   private static final ResourceLocation tamedWolfTextures = new ResourceLocation("textures/entity/wolf/wolf_tame.png");
   private static final ResourceLocation anrgyWolfTextures = new ResourceLocation("textures/entity/wolf/wolf_angry.png");

   public RenderWolf(RenderManager renderManager, ModelBase mainModel, float shadowSize) {
      super(renderManager, mainModel, shadowSize);
      this.addLayer(new LayerWolfCollar(this));
   }

   public void doRender(EntityWolf entityWolf, double d, double d2, double d3, float f, float f2) {
      if (entityWolf.isWolfWet()) {
         float f3 = entityWolf.getBrightness(f2) * entityWolf.getShadingWhileWet(f2);
         GlStateManager.color(f3, f3, f3, 1.0F);
      }

      super.doRender((EntityWolf)entityWolf, d, d2, d3, f, f2);
   }

   public ResourceLocation getEntityTexture(EntityWolf entityWolf) {
      return entityWolf.isTamed() ? tamedWolfTextures : (entityWolf.isAngry() ? anrgyWolfTextures : wolfTextures);
   }

   public float handleRotationFloat(EntityWolf entityWolf, float f) {
      return entityWolf.getTailRotation();
   }
}
