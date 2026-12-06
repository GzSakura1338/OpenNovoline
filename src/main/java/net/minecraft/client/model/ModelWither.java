package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.util.MathHelper;

public class ModelWither extends ModelBase {
   private final ModelRenderer[] heads;
   private final ModelRenderer[] bodySegments;

   @Override
   public void setLivingAnimations(EntityLivingBase entityLivingBase, float f, float f2, float f3) {
      EntityWither entityWither = (EntityWither)entityLivingBase;

      for (int i = 1; i < 3; i++) {
         this.heads[i].rotateAngleY = (entityWither.getHeadYaw(i - 1) - entityLivingBase.renderYawOffset) / (180.0F / (float)Math.PI);
         this.heads[i].rotateAngleX = entityWither.getHeadPitch(i - 1) / (180.0F / (float)Math.PI);
      }
   }

   @Override
   public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);

      for (ModelRenderer modelRenderer : this.heads) {
         modelRenderer.renderWithRotation(f6);
      }

      for (ModelRenderer modelRenderer2 : this.bodySegments) {
         modelRenderer2.renderWithRotation(f6);
      }
   }

   @Override
   public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
      float f7 = MathHelper.cos(f3 * 0.1F);
      this.bodySegments[1].rotateAngleX = (0.065F + 0.05F * f7) * (float) Math.PI;
      this.bodySegments[2]
         .setRotationPoint(
            -2.0F,
            6.9F + MathHelper.cos(this.bodySegments[1].rotateAngleX) * 10.0F,
            -0.5F + MathHelper.sin(this.bodySegments[1].rotateAngleX) * 10.0F
         );
      this.bodySegments[2].rotateAngleX = (0.265F + 0.1F * f7) * (float) Math.PI;
      this.heads[0].rotateAngleY = f4 / (180.0F / (float)Math.PI);
      this.heads[0].rotateAngleX = f5 / (180.0F / (float)Math.PI);
   }

   public ModelWither(float f) {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.bodySegments = new ModelRenderer[3];
      this.bodySegments[0] = new ModelRenderer(this, 0, 16);
      this.bodySegments[0].addBox(-10.0F, 3.9F, -0.5F, 20, 3, 3, f);
      this.bodySegments[1] = new ModelRenderer(this).setTextureSize(this.textureWidth, this.textureHeight);
      this.bodySegments[1].setRotationPoint(-2.0F, 6.9F, -0.5F);
      this.bodySegments[1].setTextureOffset(0, 22).addBox(0.0F, 0.0F, 0.0F, 3, 10, 3, f);
      this.bodySegments[1].setTextureOffset(24, 22).addBox(-4.0F, 1.5F, 0.5F, 11, 2, 2, f);
      this.bodySegments[1].setTextureOffset(24, 22).addBox(-4.0F, 4.0F, 0.5F, 11, 2, 2, f);
      this.bodySegments[1].setTextureOffset(24, 22).addBox(-4.0F, 6.5F, 0.5F, 11, 2, 2, f);
      this.bodySegments[2] = new ModelRenderer(this, 12, 22);
      this.bodySegments[2].addBox(0.0F, 0.0F, 0.0F, 3, 6, 3, f);
      this.heads = new ModelRenderer[3];
      this.heads[0] = new ModelRenderer(this, 0, 0);
      this.heads[0].addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8, f);
      this.heads[1] = new ModelRenderer(this, 32, 0);
      this.heads[1].addBox(-4.0F, -4.0F, -4.0F, 6, 6, 6, f);
      this.heads[1].rotationPointX = -8.0F;
      this.heads[1].rotationPointY = 4.0F;
      this.heads[2] = new ModelRenderer(this, 32, 0);
      this.heads[2].addBox(-4.0F, -4.0F, -4.0F, 6, 6, 6, f);
      this.heads[2].rotationPointX = 10.0F;
      this.heads[2].rotationPointY = 4.0F;
   }
}
