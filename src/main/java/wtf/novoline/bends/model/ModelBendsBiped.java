package wtf.novoline.bends.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import wtf.novoline.bends.SmoothVector3f;

public class ModelBendsBiped extends ModelBiped {
   public float floatValue;
   public ModelRenderer modelRenderer8;
   public SmoothVector3f smoothVector3f = new SmoothVector3f();
   public ModelRenderer modelRenderer9;
   public SmoothVector3f smoothVector3f2;
   public float floatValue2;
   public SmoothVector3f smoothVector3f3 = new SmoothVector3f();
   public ModelRenderer modelRenderer10;
   public float floatValue3;
   public float floatValue4;
   public ModelRenderer modelRenderer11;

   public ModelBendsBiped(float f) {
      this(f, 0.0F, 64, 32);
   }

   @Override
   public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
   }

   @Override
   public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      System.out.println("Rendering");
      this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
      if (this.isChild) {
         float f7 = 2.0F;
         GL11.glPushMatrix();
         GL11.glScalef(1.5F / f7, 1.5F / f7, 1.5F / f7);
         GL11.glTranslatef(0.0F, 16.0F * f6, 0.0F);
         this.bipedHead.renderWithRotation(f6);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(1.0F / f7, 1.0F / f7, 1.0F / f7);
         GL11.glTranslatef(0.0F, 24.0F * f6, 0.0F);
         this.bipedBody.renderWithRotation(f6);
         this.bipedRightArm.renderWithRotation(f6);
         this.bipedLeftArm.renderWithRotation(f6);
         this.bipedRightLeg.renderWithRotation(f6);
         this.bipedLeftLeg.renderWithRotation(f6);
         this.bipedHeadwear.renderWithRotation(f6);
         GL11.glPopMatrix();
      } else {
         this.bipedBody.renderWithRotation(f6);
         this.bipedRightLeg.renderWithRotation(f6);
         this.bipedLeftLeg.renderWithRotation(f6);
      }
   }

   public ModelBendsBiped() {
      this(0.0F);
   }

   public ModelBendsBiped(float f, float f2, int textureWidth, int textureHeight) {
      this.smoothVector3f2 = new SmoothVector3f();
      this.textureWidth = textureWidth;
      this.textureHeight = textureHeight;
      this.bipedHead = new ModelRendererBends(this, 0, 0);
      this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f);
      this.bipedHead.setRotationPoint(0.0F, 0.0F + f2 - 12.0F, 0.0F);
      this.bipedHeadwear = new ModelRendererBends(this, 32, 0);
      this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f + 0.5F);
      this.bipedHeadwear.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedBody = new ModelRendererBends(this, 16, 16).computeModelRendererBends(true);
      this.bipedBody.addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4, f);
      this.bipedBody.setRotationPoint(0.0F, 0.0F + f2 + 12.0F, 0.0F);
      this.bipedRightArm = new ModelRendererBendsChild(this, 40, 16).computeModelRendererBendsChild((ModelRendererBends)this.bipedBody);
      this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 6, 4, f);
      this.bipedRightArm.setRotationPoint(-5.0F, 2.0F + f2 - 12.0F, 0.0F);
      this.bipedLeftArm = new ModelRendererBendsChild(this, 40, 16).computeModelRendererBendsChild((ModelRendererBends)this.bipedBody);
      this.bipedLeftArm.mirror = true;
      this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 6, 4, f);
      this.bipedLeftArm.setRotationPoint(5.0F, 2.0F + f2 - 12.0F, 0.0F);
      this.bipedRightLeg = new ModelRendererBends(this, 0, 16);
      this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
      this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F + f2, 0.0F);
      this.bipedLeftLeg = new ModelRendererBends(this, 0, 16);
      this.bipedLeftLeg.mirror = true;
      this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
      this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F + f2, 0.0F);
      this.modelRenderer11 = new ModelRendererBends(this, 40, 22);
      this.modelRenderer11.addBox(0.0F, 0.0F, -4.0F, 4, 6, 4, f);
      this.modelRenderer11.setRotationPoint(-3.0F, 4.0F, 2.0F);
      ((ModelRendererBends)this.modelRenderer11).getModelBoxBends().handleModelRenderer(this.modelRenderer11, 3, 0.0F, -6.0F);
      this.modelRenderer8 = new ModelRendererBends(this, 40, 22);
      this.modelRenderer8.mirror = true;
      this.modelRenderer8.addBox(0.0F, 0.0F, -4.0F, 4, 6, 4, f);
      this.modelRenderer8.setRotationPoint(-1.0F, 4.0F, 2.0F);
      ((ModelRendererBends)this.modelRenderer8).getModelBoxBends().handleModelRenderer(this.modelRenderer11, 3, 0.0F, -6.0F);
      this.modelRenderer10 = new ModelRendererBends(this, 0, 22);
      this.modelRenderer10.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, f);
      this.modelRenderer10.setRotationPoint(0.0F, 6.0F, -2.0F);
      ((ModelRendererBends)this.modelRenderer10).getModelBoxBends().handleModelRenderer(this.modelRenderer10, 3, 0.0F, -6.0F);
      this.modelRenderer9 = new ModelRendererBends(this, 0, 22);
      this.modelRenderer9.mirror = true;
      this.modelRenderer9.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, f);
      this.modelRenderer9.setRotationPoint(0.0F, 6.0F, -2.0F);
      ((ModelRendererBends)this.modelRenderer9).getModelBoxBends().handleModelRenderer(this.modelRenderer9, 3, 0.0F, -6.0F);
      this.bipedBody.addChild(this.bipedHead);
      this.bipedBody.addChild(this.bipedRightArm);
      this.bipedBody.addChild(this.bipedLeftArm);
      this.bipedHead.addChild(this.bipedHeadwear);
      this.bipedRightArm.addChild(this.modelRenderer11);
      this.bipedLeftArm.addChild(this.modelRenderer8);
      this.bipedRightLeg.addChild(this.modelRenderer10);
      this.bipedLeftLeg.addChild(this.modelRenderer9);
      ((ModelRendererBendsChild)this.bipedRightArm).computeModelRendererBendsChild2((ModelRendererBends)this.modelRenderer11);
      ((ModelRendererBendsChild)this.bipedLeftArm).computeModelRendererBendsChild2((ModelRendererBends)this.modelRenderer8);
   }

   public void setModelBendsPlayer(ModelBendsPlayer modelBendsPlayer) {
      if (modelBendsPlayer != null) {
         ((ModelRendererBends)this.bipedHead).setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedHead);
         ((ModelRendererBends)this.bipedHeadwear).setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedHeadwear);
         ((ModelRendererBends)this.bipedBody).setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedBody);
         ((ModelRendererBends)this.bipedLeftArm).setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedLeftArm);
         ((ModelRendererBends)this.modelRenderer8).setModelRendererBends(modelBendsPlayer.bipedLeftForeArm);
         ((ModelRendererBends)this.modelRenderer9).setModelRendererBends(modelBendsPlayer.bipedLeftForeLeg);
         ((ModelRendererBends)this.bipedLeftLeg).setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedLeftLeg);
         ((ModelRendererBends)this.bipedRightArm).setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedRightArm);
         ((ModelRendererBends)this.modelRenderer11).setModelRendererBends(modelBendsPlayer.bipedRightForeArm);
         ((ModelRendererBends)this.modelRenderer10).setModelRendererBends(modelBendsPlayer.bipedRightForeLeg);
         ((ModelRendererBends)this.bipedRightLeg).setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedRightLeg);
      }
   }
}
