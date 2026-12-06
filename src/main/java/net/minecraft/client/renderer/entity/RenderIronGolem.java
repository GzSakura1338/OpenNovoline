package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelIronGolem;
import net.minecraft.client.renderer.entity.layers.LayerIronGolemFlower;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderIronGolem extends RenderLiving<EntityIronGolem> {
   private static final ResourceLocation ironGolemTextures = new ResourceLocation("textures/entity/iron_golem.png");

   public ResourceLocation getEntityTexture(EntityIronGolem entityIronGolem) {
      return ironGolemTextures;
   }

   public void rotateCorpse(EntityIronGolem entityIronGolem, float f, float f2, float f3) {
      super.rotateCorpse(entityIronGolem, f, f2, f3);
      if (entityIronGolem.limbSwingAmount >= 0.01) {
         float f4 = 13.0F;
         float f5 = entityIronGolem.limbSwing - entityIronGolem.limbSwingAmount * (1.0F - f3) + 6.0F;
         float f6 = (Math.abs(f5 % f4 - f4 * 0.5F) - f4 * 0.25F) / (f4 * 0.25F);
         GL11.glRotatef(6.5F * f6, 0.0F, 0.0F, 1.0F);
      }
   }

   public RenderIronGolem(RenderManager renderManager) {
      super(renderManager, new ModelIronGolem(), 0.5F);
      this.addLayer(new LayerIronGolemFlower(this));
   }
}
