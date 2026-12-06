package net.minecraft.client.model;

import net.minecraft.entity.Entity;

public class ModelSkeletonHead extends ModelBase {
   public ModelRenderer skeletonHead;

   @Override
   public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
      super.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
      this.skeletonHead.rotateAngleY = f4 / (180.0F / (float)Math.PI);
      this.skeletonHead.rotateAngleX = f5 / (180.0F / (float)Math.PI);
   }

   @Override
   public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
      this.skeletonHead.renderWithRotation(f6);
   }

   public ModelSkeletonHead() {
      this(0, 35, 64, 64);
   }

   public ModelSkeletonHead(int n, int n2, int textureWidth, int textureHeight) {
      this.textureWidth = textureWidth;
      this.textureHeight = textureHeight;
      this.skeletonHead = new ModelRenderer(this, n, n2);
      this.skeletonHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.0F);
      this.skeletonHead.setRotationPoint(0.0F, 0.0F, 0.0F);
   }
}
