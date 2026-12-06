package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelSnowMan;
import net.minecraft.client.renderer.entity.layers.LayerSnowmanHead;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.util.ResourceLocation;

public class RenderSnowMan extends RenderLiving<EntitySnowman> {
   private static final ResourceLocation snowManTextures = new ResourceLocation("textures/entity/snowman.png");

   public RenderSnowMan(RenderManager renderManager) {
      super(renderManager, new ModelSnowMan(), 0.5F);
      this.addLayer(new LayerSnowmanHead(this));
   }

   public ModelSnowMan getMainModel() {
      return (ModelSnowMan)super.getMainModel();
   }

   public ResourceLocation getEntityTexture(EntitySnowman entitySnowman) {
      return snowManTextures;
   }
}
