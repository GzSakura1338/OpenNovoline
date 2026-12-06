package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSnowMan extends ModelBase {
   public ModelRenderer head = new ModelRenderer(this, 0, 0).setTextureSize(64, 64);
   public ModelRenderer leftHand;
   public ModelRenderer body;
   public ModelRenderer rightHand;
   public ModelRenderer bottomBody;

   @Override
   public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
      this.body.renderWithRotation(f6);
      this.bottomBody.renderWithRotation(f6);
      this.head.renderWithRotation(f6);
      this.rightHand.renderWithRotation(f6);
      this.leftHand.renderWithRotation(f6);
   }

   public ModelSnowMan() {
      this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, -0.5F);
      this.head.setRotationPoint(0.0F, 4.0F, 0.0F);
      this.rightHand = new ModelRenderer(this, 32, 0).setTextureSize(64, 64);
      this.rightHand.addBox(-1.0F, 0.0F, -1.0F, 12, 2, 2, -0.5F);
      this.rightHand.setRotationPoint(0.0F, 6.0F, 0.0F);
      this.leftHand = new ModelRenderer(this, 32, 0).setTextureSize(64, 64);
      this.leftHand.addBox(-1.0F, 0.0F, -1.0F, 12, 2, 2, -0.5F);
      this.leftHand.setRotationPoint(0.0F, 6.0F, 0.0F);
      this.body = new ModelRenderer(this, 0, 16).setTextureSize(64, 64);
      this.body.addBox(-5.0F, -10.0F, -5.0F, 10, 10, 10, -0.5F);
      this.body.setRotationPoint(0.0F, 13.0F, 0.0F);
      this.bottomBody = new ModelRenderer(this, 0, 36).setTextureSize(64, 64);
      this.bottomBody.addBox(-6.0F, -12.0F, -6.0F, 12, 12, 12, -0.5F);
      this.bottomBody.setRotationPoint(0.0F, 24.0F, 0.0F);
   }

   @Override
   public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
      super.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
      this.head.rotateAngleY = f4 / (180.0F / (float)Math.PI);
      this.head.rotateAngleX = f5 / (180.0F / (float)Math.PI);
      this.body.rotateAngleY = f4 / (180.0F / (float)Math.PI) * 0.25F;
      float f7 = MathHelper.sin(this.body.rotateAngleY);
      float f8 = MathHelper.cos(this.body.rotateAngleY);
      this.rightHand.rotateAngleZ = 1.0F;
      this.leftHand.rotateAngleZ = -1.0F;
      this.rightHand.rotateAngleY = 0.0F + this.body.rotateAngleY;
      this.leftHand.rotateAngleY = (float) Math.PI + this.body.rotateAngleY;
      this.rightHand.rotationPointX = f8 * 5.0F;
      this.rightHand.rotationPointZ = -f7 * 5.0F;
      this.leftHand.rotationPointX = -f8 * 5.0F;
      this.leftHand.rotationPointZ = f7 * 5.0F;
   }
}
