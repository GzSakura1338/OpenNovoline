package wtf.novoline.bends.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import wtf.novoline.bends.SmoothVector3f;
import wtf.novoline.bends.SwordTrail;
import wtf.novoline.bends.data.BendsPlayerData;

public class ModelBendsPlayerArmor extends ModelBiped {
   public ModelRendererBends modelRendererBends;
   public ModelRendererBends modelRendererBends2;
   public float floatValue;
   public ModelRendererBends modelRendererBends3;
   public float floatValue2;
   public ModelRendererBends modelRendererBends4;
   public SwordTrail swordTrail;
   public SmoothVector3f smoothVector3f = new SmoothVector3f();
   public SmoothVector3f smoothVector3f2 = new SmoothVector3f();
   public ModelRendererBends modelRendererBends5;
   public SmoothVector3f smoothVector3f3 = new SmoothVector3f();
   public float floatValue3;
   public ModelRendererBends modelRendererBends6;
   public float floatValue4;

   public void setAmount(float f) {
      GL11.glTranslatef(this.smoothVector3f.current.x * f, -this.smoothVector3f.current.y * f, this.smoothVector3f.current.z * f);
      GL11.glRotatef(this.smoothVector3f2.getX(), 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(this.smoothVector3f2.getY(), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.smoothVector3f2.getZ(), 0.0F, 0.0F, 1.0F);
   }

   @Override
   public void render(Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
      this.setRotationAngles(f, f2, f3, f4, f5, f6, entity);
      GL11.glPushMatrix();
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
         GL11.glPushMatrix();
         this.bipedBody.postRender(f6);
         this.bipedHead.renderWithRotation(f6);
         GL11.glPopMatrix();
      }

      GL11.glPopMatrix();
   }

   public void setAmount2(float f) {
      GL11.glTranslatef(this.smoothVector3f.current.x * f, -this.smoothVector3f.current.y * f, this.smoothVector3f.current.z * f);
   }

   @Override
   public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
      if (Minecraft.getMinecraft().theWorld != null) {
         if (!Minecraft.getMinecraft().theWorld.isRemote || !Minecraft.getMinecraft().isGamePaused()) {
            BendsPlayerData bendsPlayerData = BendsPlayerData.createBendsPlayerData(entity.getEntityId());
            this.floatValue = f;
            this.floatValue3 = f2;
            this.floatValue4 = f5;
            this.floatValue2 = f4;
            if (Minecraft.getMinecraft().currentScreen != null) {
               this.floatValue2 = 0.0F;
            }

            ((ModelRendererBends)this.bipedHead).setModelRendererBends(bendsPlayerData.modelRendererBends5);
            ((ModelRendererBends)this.bipedHeadwear).setModelRendererBends(bendsPlayerData.modelRendererBends12);
            ((ModelRendererBends)this.bipedBody).setModelRendererBends(bendsPlayerData.modelRendererBends9);
            ((ModelRendererBends)this.bipedRightArm).setModelRendererBends(bendsPlayerData.modelRendererBends8);
            ((ModelRendererBends)this.bipedLeftArm).setModelRendererBends(bendsPlayerData.modelRendererBends6);
            ((ModelRendererBends)this.bipedRightLeg).setModelRendererBends(bendsPlayerData.modelRendererBends2);
            ((ModelRendererBends)this.bipedLeftLeg).setModelRendererBends(bendsPlayerData.modelRendererBends);
            this.modelRendererBends2.setModelRendererBends(bendsPlayerData.modelRendererBends3);
            this.modelRendererBends.setModelRendererBends(bendsPlayerData.modelRendererBends11);
            this.modelRendererBends6.setModelRendererBends(bendsPlayerData.modelRendererBends4);
            this.modelRendererBends5.setModelRendererBends(bendsPlayerData.modelRendererBends7);
            this.smoothVector3f.set(bendsPlayerData.smoothVector3f3);
            this.smoothVector3f2.set(bendsPlayerData.smoothVector3f2);
            this.smoothVector3f3.set(bendsPlayerData.smoothVector3f);
            this.swordTrail = bendsPlayerData.swordTrail;
         }
      }
   }

   public void setAmount3(float f) {
      GL11.glRotatef(this.smoothVector3f2.getX(), 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(this.smoothVector3f2.getY(), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.smoothVector3f2.getZ(), 0.0F, 0.0F, 1.0F);
   }

   public void setAbstractClientPlayer(AbstractClientPlayer abstractClientPlayer) {
      BendsPlayerData bendsPlayerData = BendsPlayerData.createBendsPlayerData(abstractClientPlayer.getEntityId());
      if (bendsPlayerData != null) {
         this.smoothVector3f.set(bendsPlayerData.smoothVector3f3);
         this.smoothVector3f2.set(bendsPlayerData.smoothVector3f2);
         this.smoothVector3f3.set(bendsPlayerData.smoothVector3f);
      }
   }

   public ModelBendsPlayerArmor(float f) {
      super(f);
      this.swordTrail = new SwordTrail();
      this.textureWidth = 64;
      this.textureHeight = 32;
      this.modelRendererBends4 = new ModelRendererBends(this, 24, 0);
      this.modelRendererBends4.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, f);
      this.modelRendererBends3 = new ModelRendererBends(this, 0, 0);
      this.modelRendererBends3.setTextureSize(64, 32);
      this.modelRendererBends3.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, f);
      this.bipedHead = new ModelRendererBends(this, 0, 0).computeModelRendererBends(true);
      this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f);
      this.bipedHead.setRotationPoint(0.0F, -12.0F, 0.0F);
      this.bipedHeadwear = new ModelRendererBends(this, 32, 0);
      this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f + 0.5F);
      this.bipedHeadwear.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedBody = new ModelRendererBends(this, 16, 16);
      this.bipedBody.addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4, f);
      this.bipedBody.setRotationPoint(0.0F, 12.0F, 0.0F);
      this.bipedLeftArm = new ModelRendererBendsChild(this, 40, 16)
         .computeModelRendererBendsChild((ModelRendererBends)this.bipedBody)
         .computeModelRendererBends(true);
      this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 6, 4, f);
      this.bipedLeftArm.setRotationPoint(5.0F, -10.0F, 0.0F);
      this.bipedLeftArm.mirror = true;
      this.bipedRightArm = new ModelRendererBendsChild(this, 40, 16)
         .computeModelRendererBendsChild((ModelRendererBends)this.bipedBody)
         .computeModelRendererBends(true);
      this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 6, 4, f);
      this.bipedRightArm.setRotationPoint(-5.0F, -10.0F, 0.0F);
      ((ModelRendererBends)this.bipedRightArm)
         .computeModelRendererBends3(-0.01F, 0.0F, -0.01F)
         .computeModelRendererBends5(4.02F, 6.0F, 4.02F)
         .getModelRendererBends2();
      ((ModelRendererBends)this.bipedLeftArm)
         .computeModelRendererBends3(-0.01F, 0.0F, -0.01F)
         .computeModelRendererBends5(4.02F, 6.0F, 4.02F)
         .getModelRendererBends2();
      this.modelRendererBends = new ModelRendererBends(this, 40, 22);
      this.modelRendererBends.addBox(-1.0F, 0.0F, -4.0F, 4, 6, 4, f);
      this.modelRendererBends.setRotationPoint(0.0F, 4.0F, 2.0F);
      this.modelRendererBends.mirror = true;
      this.modelRendererBends.getModelBoxBends().handleModelRenderer(this.modelRendererBends, 3, 0.0F, -6.0F);
      this.modelRendererBends2 = new ModelRendererBends(this, 40, 22);
      this.modelRendererBends2.addBox(-3.0F, 0.0F, -4.0F, 4, 6, 4, f);
      this.modelRendererBends2.setRotationPoint(0.0F, 4.0F, 2.0F);
      this.modelRendererBends2.getModelBoxBends().handleModelRenderer(this.modelRendererBends2, 3, 0.0F, -6.0F);
      this.bipedRightLeg = new ModelRendererBends(this, 0, 16);
      this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
      this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
      this.bipedLeftLeg = new ModelRendererBends(this, 0, 16);
      this.bipedLeftLeg.mirror = true;
      this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
      this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
      this.modelRendererBends6 = new ModelRendererBends(this, 0, 22);
      this.modelRendererBends6.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, f);
      this.modelRendererBends6.setRotationPoint(0.0F, 6.0F, -2.0F);
      this.modelRendererBends6.getModelBoxBends().handleModelRenderer(this.modelRendererBends6, 3, 0.0F, -6.0F);
      this.modelRendererBends5 = new ModelRendererBends(this, 0, 22);
      this.modelRendererBends5.mirror = true;
      this.modelRendererBends5.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, f);
      this.modelRendererBends5.setRotationPoint(0.0F, 6.0F, -2.0F);
      this.modelRendererBends5.getModelBoxBends().handleModelRenderer(this.modelRendererBends5, 3, 0.0F, -6.0F);
      this.bipedBody.addChild(this.bipedRightArm);
      this.bipedBody.addChild(this.bipedLeftArm);
      this.bipedHead.addChild(this.bipedHeadwear);
      this.bipedRightArm.addChild(this.modelRendererBends2);
      this.bipedLeftArm.addChild(this.modelRendererBends);
      this.bipedRightLeg.addChild(this.modelRendererBends6);
      this.bipedLeftLeg.addChild(this.modelRendererBends5);
      ((ModelRendererBendsChild)this.bipedRightArm).computeModelRendererBendsChild2(this.modelRendererBends2);
      ((ModelRendererBendsChild)this.bipedLeftArm).computeModelRendererBendsChild2(this.modelRendererBends);
      ((ModelRendererBends)this.bipedRightLeg).computeModelRendererBends3(-0.01F, 0.0F, -0.01F).computeModelRendererBends5(4.02F, 6.0F, 4.02F).getModelRendererBends2();
      ((ModelRendererBends)this.bipedLeftLeg)
         .computeModelRendererBends3(-0.01F, 0.0F, -0.01F)
         .computeModelRendererBends5(4.02F, 6.0F, 4.02F)
         .getModelRendererBends2();
   }
}
