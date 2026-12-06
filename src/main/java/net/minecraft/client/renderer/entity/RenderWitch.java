package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelWitch;
import net.minecraft.client.renderer.entity.layers.LayerHeldItemWitch;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderWitch extends RenderLiving<EntityWitch> {
   private static final ResourceLocation witchTextures = new ResourceLocation("textures/entity/witch.png");

   public void doRender(EntityWitch entityWitch, double d, double d2, double d3, float f, float f2) {
      ((ModelWitch)this.mainModel).holdingItem = entityWitch.getHeldItem() != null;
      super.doRender((EntityWitch)entityWitch, d, d2, d3, f, f2);
   }

   @Override
   public void transformHeldFull3DItemLayer() {
      GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
   }

   public RenderWitch(RenderManager renderManager) {
      super(renderManager, new ModelWitch(0.0F), 0.5F);
      this.addLayer(new LayerHeldItemWitch(this));
   }

   public ResourceLocation getEntityTexture(EntityWitch entityWitch) {
      return witchTextures;
   }

   public void preRenderCallback(EntityWitch entityWitch, float f) {
      float f2 = 0.9375F;
      GL11.glScalef(f2, f2, f2);
   }
}
