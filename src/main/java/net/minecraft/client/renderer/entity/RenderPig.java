package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.layers.LayerSaddle;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.util.ResourceLocation;

public class RenderPig extends RenderLiving<EntityPig> {
   private static final ResourceLocation pigTextures = new ResourceLocation("textures/entity/pig/pig.png");

   public RenderPig(RenderManager renderManager, ModelBase mainModel, float shadowSize) {
      super(renderManager, mainModel, shadowSize);
      this.addLayer(new LayerSaddle(this));
   }

   public ResourceLocation getEntityTexture(EntityPig entityPig) {
      return pigTextures;
   }
}
