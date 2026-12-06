package net.minecraft.client.renderer.entity;

import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCaveSpider extends RenderSpider<EntityCaveSpider> {
   private static final ResourceLocation caveSpiderTextures = new ResourceLocation("textures/entity/spider/cave_spider.png");

   public ResourceLocation getEntityTexture(EntityCaveSpider entityCaveSpider) {
      return caveSpiderTextures;
   }

   public RenderCaveSpider(RenderManager renderManager) {
      super(renderManager);
      this.shadowSize *= 0.7F;
   }

   public void preRenderCallback(EntityCaveSpider entityCaveSpider, float f) {
      GL11.glScalef(0.7F, 0.7F, 0.7F);
   }
}
