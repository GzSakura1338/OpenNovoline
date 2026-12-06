package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelBiped extends ModelBase {
   public boolean isSneak;
   public int heldItemLeft;
   public ModelRenderer bipedRightLeg;
   public ModelRenderer bipedBody;
   public ModelRenderer bipedRightArm;
   public ModelRenderer bipedHead;
   public int heldItemRight;
   public ModelRenderer bipedHeadwear;
   public ModelRenderer bipedLeftArm;
   public boolean aimedBow;
   public ModelRenderer bipedLeftLeg;

   @Override
   public void setModelAttributes(ModelBase modelBase) {
      super.setModelAttributes(modelBase);
      if (modelBase instanceof ModelBiped) {
         ModelBiped modelBiped = (ModelBiped)modelBase;
         this.heldItemLeft = modelBiped.heldItemLeft;
         this.heldItemRight = modelBiped.heldItemRight;
         this.isSneak = modelBiped.isSneak;
         this.aimedBow = modelBiped.aimedBow;
      }
   }

   public void postRenderArm(float f) {
      this.bipedRightArm.postRender(f);
   }

   public ModelBiped() {
      this(0.0F);
   }

   public ModelBiped(float f) {
      this(f, 0.0F, 64, 32);
   }

   @Override
   public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
      GL11.glPushMatrix();
      if (this.isChild) {
         GL11.glScalef(0.75F, 0.75F, 0.75F);
         GL11.glTranslatef(0.0F, 16.0F * f6, 0.0F);
         this.bipedHead.renderWithRotation(f6);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(0.5F, 0.5F, 0.5F);
         GL11.glTranslatef(0.0F, 24.0F * f6, 0.0F);
      } else {
         if (entity.isSneaking()) {
            GL11.glTranslatef(0.0F, 0.2F, 0.0F);
         }

         this.bipedHead.renderWithRotation(f6);
      }

      this.bipedBody.renderWithRotation(f6);
      this.bipedRightArm.renderWithRotation(f6);
      this.bipedLeftArm.renderWithRotation(f6);
      this.bipedRightLeg.renderWithRotation(f6);
      this.bipedLeftLeg.renderWithRotation(f6);
      this.bipedHeadwear.renderWithRotation(f6);
      GL11.glPopMatrix();
   }

   public ModelBiped(float f, float f2, int textureWidth, int textureHeight) {
      this.textureWidth = textureWidth;
      this.textureHeight = textureHeight;
      this.bipedHead = new ModelRenderer(this, 0, 0);
      this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f);
      this.bipedHead.setRotationPoint(0.0F, 0.0F + f2, 0.0F);
      this.bipedHeadwear = new ModelRenderer(this, 32, 0);
      this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f + 0.5F);
      this.bipedHeadwear.setRotationPoint(0.0F, 0.0F + f2, 0.0F);
      this.bipedBody = new ModelRenderer(this, 16, 16);
      this.bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, f);
      this.bipedBody.setRotationPoint(0.0F, 0.0F + f2, 0.0F);
      this.bipedRightArm = new ModelRenderer(this, 40, 16);
      this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, f);
      this.bipedRightArm.setRotationPoint(-5.0F, 2.0F + f2, 0.0F);
      this.bipedLeftArm = new ModelRenderer(this, 40, 16);
      this.bipedLeftArm.mirror = true;
      this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, f);
      this.bipedLeftArm.setRotationPoint(5.0F, 2.0F + f2, 0.0F);
      this.bipedRightLeg = new ModelRenderer(this, 0, 16);
      this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
      this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F + f2, 0.0F);
      this.bipedLeftLeg = new ModelRenderer(this, 0, 16);
      this.bipedLeftLeg.mirror = true;
      this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
      this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F + f2, 0.0F);
   }

   public void setInvisible(boolean flag) {
      this.bipedHead.showModel = flag;
      this.bipedHeadwear.showModel = flag;
      this.bipedBody.showModel = flag;
      this.bipedRightArm.showModel = flag;
      this.bipedLeftArm.showModel = flag;
      this.bipedRightLeg.showModel = flag;
      this.bipedLeftLeg.showModel = flag;
   }

   @Override
   public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
      this.bipedHead.rotateAngleY = f4 / (180.0F / (float)Math.PI);
      this.bipedHead.rotateAngleX = f5 / (180.0F / (float)Math.PI);
      this.bipedRightArm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 2.0F * f2 * 0.5F;
      this.bipedLeftArm.rotateAngleX = MathHelper.cos(f * 0.6662F) * 2.0F * f2 * 0.5F;
      this.bipedRightArm.rotateAngleZ = 0.0F;
      this.bipedLeftArm.rotateAngleZ = 0.0F;
      this.bipedRightLeg.rotateAngleX = MathHelper.cos(f * 0.6662F) * 1.4F * f2;
      this.bipedLeftLeg.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * f2;
      this.bipedRightLeg.rotateAngleY = 0.0F;
      this.bipedLeftLeg.rotateAngleY = 0.0F;
      if (this.isRiding) {
         this.bipedRightArm.rotateAngleX += (float) (-Math.PI / 5);
         this.bipedLeftArm.rotateAngleX += (float) (-Math.PI / 5);
         this.bipedRightLeg.rotateAngleX = (float) (-Math.PI * 2.0 / 5.0);
         this.bipedLeftLeg.rotateAngleX = (float) (-Math.PI * 2.0 / 5.0);
         this.bipedRightLeg.rotateAngleY = (float) (Math.PI / 10);
         this.bipedLeftLeg.rotateAngleY = (float) (-Math.PI / 10);
      }

      if (this.heldItemLeft != 0) {
         this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX * 0.5F - (float) (Math.PI / 10) * this.heldItemLeft;
      }

      this.bipedRightArm.rotateAngleY = 0.0F;
      this.bipedRightArm.rotateAngleZ = 0.0F;
      switch (this.heldItemRight) {
         case 0:
         case 2:
         default:
            break;
         case 1:
            this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX * 0.5F - (float) (Math.PI / 10) * this.heldItemRight;
            break;
         case 3:
            this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX * 0.5F - (float) (Math.PI / 10) * this.heldItemRight;
            this.bipedRightArm.rotateAngleY = (float) (-Math.PI / 6);
      }

      this.bipedLeftArm.rotateAngleY = 0.0F;
      if (this.swingProgress > -9990.0F) {
         float f7 = this.swingProgress;
         this.bipedBody.rotateAngleY = MathHelper.sin((float)Math.sqrt(f7) * (float) Math.PI * 2.0F) * 0.2F;
         this.bipedRightArm.rotationPointZ = MathHelper.sin(this.bipedBody.rotateAngleY) * 5.0F;
         this.bipedRightArm.rotationPointX = -MathHelper.cos(this.bipedBody.rotateAngleY) * 5.0F;
         this.bipedLeftArm.rotationPointZ = -MathHelper.sin(this.bipedBody.rotateAngleY) * 5.0F;
         this.bipedLeftArm.rotationPointX = MathHelper.cos(this.bipedBody.rotateAngleY) * 5.0F;
         this.bipedRightArm.rotateAngleY = this.bipedRightArm.rotateAngleY + this.bipedBody.rotateAngleY;
         this.bipedLeftArm.rotateAngleY = this.bipedLeftArm.rotateAngleY + this.bipedBody.rotateAngleY;
         this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX + this.bipedBody.rotateAngleY;
         f7 = 1.0F - this.swingProgress;
         f7 *= f7;
         f7 *= f7;
         f7 = 1.0F - f7;
         float f8 = MathHelper.sin(f7 * (float) Math.PI);
         float f9 = MathHelper.sin(this.swingProgress * (float) Math.PI) * -(this.bipedHead.rotateAngleX - 0.7F) * 0.75F;
         this.bipedRightArm.rotateAngleX = (float)(this.bipedRightArm.rotateAngleX - (f8 * 1.2 + f9));
         this.bipedRightArm.rotateAngleY = this.bipedRightArm.rotateAngleY + this.bipedBody.rotateAngleY * 2.0F;
         this.bipedRightArm.rotateAngleZ = this.bipedRightArm.rotateAngleZ + MathHelper.sin(this.swingProgress * (float) Math.PI) * -0.4F;
      }

      if (this.isSneak) {
         this.bipedBody.rotateAngleX = 0.5F;
         this.bipedRightArm.rotateAngleX += 0.4F;
         this.bipedLeftArm.rotateAngleX += 0.4F;
         this.bipedRightLeg.rotationPointZ = 4.0F;
         this.bipedLeftLeg.rotationPointZ = 4.0F;
         this.bipedRightLeg.rotationPointY = 9.0F;
         this.bipedLeftLeg.rotationPointY = 9.0F;
         this.bipedHead.rotationPointY = 1.0F;
      } else {
         this.bipedBody.rotateAngleX = 0.0F;
         this.bipedRightLeg.rotationPointZ = 0.1F;
         this.bipedLeftLeg.rotationPointZ = 0.1F;
         this.bipedRightLeg.rotationPointY = 12.0F;
         this.bipedLeftLeg.rotationPointY = 12.0F;
         this.bipedHead.rotationPointY = 0.0F;
      }

      this.bipedRightArm.rotateAngleZ = this.bipedRightArm.rotateAngleZ + (MathHelper.cos(f3 * 0.09F) * 0.05F + 0.05F);
      this.bipedLeftArm.rotateAngleZ = this.bipedLeftArm.rotateAngleZ - (MathHelper.cos(f3 * 0.09F) * 0.05F + 0.05F);
      this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX + MathHelper.sin(f3 * 0.067F) * 0.05F;
      this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX - MathHelper.sin(f3 * 0.067F) * 0.05F;
      if (this.aimedBow) {
         float f10 = 0.0F;
         float f11 = 0.0F;
         this.bipedRightArm.rotateAngleZ = 0.0F;
         this.bipedLeftArm.rotateAngleZ = 0.0F;
         this.bipedRightArm.rotateAngleY = -(0.1F - f10 * 0.6F) + this.bipedHead.rotateAngleY;
         this.bipedLeftArm.rotateAngleY = 0.1F - f10 * 0.6F + this.bipedHead.rotateAngleY + 0.4F;
         this.bipedRightArm.rotateAngleX = (float) (-Math.PI / 2) + this.bipedHead.rotateAngleX;
         this.bipedLeftArm.rotateAngleX = (float) (-Math.PI / 2) + this.bipedHead.rotateAngleX;
         this.bipedRightArm.rotateAngleX -= f10 * 1.2F - f11 * 0.4F;
         this.bipedLeftArm.rotateAngleX -= f10 * 1.2F - f11 * 0.4F;
         this.bipedRightArm.rotateAngleZ = this.bipedRightArm.rotateAngleZ + (MathHelper.cos(f3 * 0.09F) * 0.05F + 0.05F);
         this.bipedLeftArm.rotateAngleZ = this.bipedLeftArm.rotateAngleZ - (MathHelper.cos(f3 * 0.09F) * 0.05F + 0.05F);
         this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX + MathHelper.sin(f3 * 0.067F) * 0.05F;
         this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX - MathHelper.sin(f3 * 0.067F) * 0.05F;
      }

      ModelBase.copyModelAngles(this.bipedHead, this.bipedHeadwear);
   }
}
