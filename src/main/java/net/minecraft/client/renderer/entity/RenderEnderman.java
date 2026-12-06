package net.minecraft.client.renderer.entity;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.model.ModelEnderman;
import net.minecraft.client.renderer.entity.layers.LayerEndermanEyes;
import net.minecraft.client.renderer.entity.layers.LayerHeldBlock;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.util.ResourceLocation;

public class RenderEnderman extends RenderLiving<EntityEnderman> {
   private static final ResourceLocation endermanTextures = new ResourceLocation("textures/entity/enderman/enderman.png");
   private Random rnd = new Random();
   private ModelEnderman endermanModel = (ModelEnderman)this.mainModel;

   public ResourceLocation getEntityTexture(EntityEnderman entityEnderman) {
      return endermanTextures;
   }

   public void doRender(EntityEnderman entityEnderman, double d, double d2, double d3, float f, float f2) {
      this.endermanModel.isCarrying = entityEnderman.getHeldBlockState().getBlock().getMaterial() != Material.air;
      this.endermanModel.isAttacking = entityEnderman.isScreaming();
      if (entityEnderman.isScreaming()) {
         double d4 = 0.02;
         d += this.rnd.nextGaussian() * d4;
         d3 += this.rnd.nextGaussian() * d4;
      }

      super.doRender((EntityEnderman)entityEnderman, d, d2, d3, f, f2);
   }

   public RenderEnderman(RenderManager renderManager) {
      super(renderManager, new ModelEnderman(0.0F), 0.5F);
      this.addLayer(new LayerEndermanEyes(this));
      this.addLayer(new LayerHeldBlock(this));
   }
}
