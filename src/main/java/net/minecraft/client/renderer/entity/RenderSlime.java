package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.layers.LayerSlimeGel;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSlime extends RenderLiving<EntitySlime> {
   private static final ResourceLocation slimeTextures = new ResourceLocation("textures/entity/slime/slime.png");

   public void doRender(EntitySlime entitySlime, double d, double d2, double d3, float f, float f2) {
      this.shadowSize = 0.25F * entitySlime.getSlimeSize();
      super.doRender((EntitySlime)entitySlime, d, d2, d3, f, f2);
   }

   public RenderSlime(RenderManager renderManager, ModelBase mainModel, float shadowSize) {
      super(renderManager, mainModel, shadowSize);
      this.addLayer(new LayerSlimeGel(this));
   }

   public ResourceLocation getEntityTexture(EntitySlime entitySlime) {
      return slimeTextures;
   }

   public void preRenderCallback(EntitySlime entitySlime, float f) {
      float slimeSize = entitySlime.getSlimeSize();
      float f3 = (entitySlime.prevSquishFactor + (entitySlime.squishFactor - entitySlime.prevSquishFactor) * f) / (slimeSize * 0.5F + 1.0F);
      float f4 = 1.0F / (f3 + 1.0F);
      GL11.glScalef(f4 * slimeSize, 1.0F / f4 * slimeSize, f4 * slimeSize);
   }
}
