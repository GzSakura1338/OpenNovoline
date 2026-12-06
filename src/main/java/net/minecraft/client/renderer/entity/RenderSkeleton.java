package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelSkeleton;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSkeleton extends RenderBiped<EntitySkeleton> {
   private static final ResourceLocation skeletonTextures = new ResourceLocation("textures/entity/skeleton/skeleton.png");
   private static final ResourceLocation witherSkeletonTextures = new ResourceLocation("textures/entity/skeleton/wither_skeleton.png");

   public void preRenderCallback(EntitySkeleton entitySkeleton, float f) {
      if (entitySkeleton.getSkeletonType() == 1) {
         GL11.glScalef(1.2F, 1.2F, 1.2F);
      }
   }

   public RenderSkeleton(RenderManager renderManager) {
      super(renderManager, new ModelSkeleton(), 0.5F);
      this.addLayer(new LayerHeldItem(this));
      this.addLayer(new LayerBipedArmor(this) {
         @Override
         public void initArmor() {
            this.modelLeggings = new ModelSkeleton(0.5F, true);
            this.modelArmor = new ModelSkeleton(1.0F, true);
         }
      });
   }

   @Override
   public void transformHeldFull3DItemLayer() {
      GL11.glTranslatef(0.09375F, 0.1875F, 0.0F);
   }

   public ResourceLocation getEntityTexture(EntitySkeleton entitySkeleton) {
      return entitySkeleton.getSkeletonType() == 1 ? witherSkeletonTextures : skeletonTextures;
   }
}
