package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelBook extends ModelBase {
   public ModelRenderer pagesRight;
   public ModelRenderer coverLeft;
   public ModelRenderer flippingPageRight;
   public ModelRenderer flippingPageLeft;
   public ModelRenderer coverRight = new ModelRenderer(this).setTextureOffset(0, 0).addBox(-6.0F, -5.0F, 0.0F, 6, 10, 0);
   public ModelRenderer pagesLeft;
   public ModelRenderer bookSpine;

   @Override
   public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
      float f7 = (MathHelper.sin(f * 0.02F) * 0.1F + 1.25F) * f4;
      this.coverRight.rotateAngleY = (float) Math.PI + f7;
      this.coverLeft.rotateAngleY = -f7;
      this.pagesRight.rotateAngleY = f7;
      this.pagesLeft.rotateAngleY = -f7;
      this.flippingPageRight.rotateAngleY = f7 - f7 * 2.0F * f2;
      this.flippingPageLeft.rotateAngleY = f7 - f7 * 2.0F * f3;
      this.pagesRight.rotationPointX = MathHelper.sin(f7);
      this.pagesLeft.rotationPointX = MathHelper.sin(f7);
      this.flippingPageRight.rotationPointX = MathHelper.sin(f7);
      this.flippingPageLeft.rotationPointX = MathHelper.sin(f7);
   }

   public ModelBook() {
      this.coverLeft = new ModelRenderer(this).setTextureOffset(16, 0).addBox(0.0F, -5.0F, 0.0F, 6, 10, 0);
      this.pagesRight = new ModelRenderer(this).setTextureOffset(0, 10).addBox(0.0F, -4.0F, -0.99F, 5, 8, 1);
      this.pagesLeft = new ModelRenderer(this).setTextureOffset(12, 10).addBox(0.0F, -4.0F, -0.01F, 5, 8, 1);
      this.flippingPageRight = new ModelRenderer(this).setTextureOffset(24, 10).addBox(0.0F, -4.0F, 0.0F, 5, 8, 0);
      this.flippingPageLeft = new ModelRenderer(this).setTextureOffset(24, 10).addBox(0.0F, -4.0F, 0.0F, 5, 8, 0);
      this.bookSpine = new ModelRenderer(this).setTextureOffset(12, 0).addBox(-1.0F, -5.0F, 0.0F, 2, 10, 0);
      this.coverRight.setRotationPoint(0.0F, 0.0F, -1.0F);
      this.coverLeft.setRotationPoint(0.0F, 0.0F, 1.0F);
      this.bookSpine.rotateAngleY = (float) (Math.PI / 2);
   }

   @Override
   public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
      this.coverRight.renderWithRotation(f6);
      this.coverLeft.renderWithRotation(f6);
      this.bookSpine.renderWithRotation(f6);
      this.pagesRight.renderWithRotation(f6);
      this.pagesLeft.renderWithRotation(f6);
      this.flippingPageRight.renderWithRotation(f6);
      this.flippingPageLeft.renderWithRotation(f6);
   }
}
