package wtf.novoline.bends.model;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.bends.BendsEntityRegistry;
import wtf.novoline.bends.BendsVar;
import wtf.novoline.bends.SmoothVector3f;
import wtf.novoline.bends.SwordTrail;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.pack.BendsPack;

public class ModelBendsPlayer extends ModelPlayer {
   public float headRotationY;
   public ModelRendererBends bipedRightForeArmwear;
   public SwordTrail swordTrail;
   public ModelRendererBends bipedRightForeArm;
   public SmoothVector3f renderItemRotation;
   public float floatValue2;
   public ModelRendererBends bipedLeftForeArm;
   public ModelRendererBends bipedRightForeLeg;
   public ModelRendererBends bipedRightForeLegwear;
   private ModelRenderer bipedCape;
   public SmoothVector3f renderRotation;
   public ModelRendererBends bipedLeftForeLegwear;
   public float headRotationX;
   private ModelRenderer bipedDeadmau5Head;
   public SmoothVector3f renderOffset = new SmoothVector3f();
   public ModelRendererBends bipedLeftForeLeg;
   public float floatValue4;
   private boolean flag;
   public ModelRendererBends bipedLeftForeArmwear;

   public ModelBendsPlayer(float f, boolean flag) {
      this(f, flag, true);
   }

   public void setAmount2(float f) {
      GL11.glTranslatef(this.renderOffset.current.x * f, -this.renderOffset.current.y * f, this.renderOffset.current.z * f);
   }

   @Override
   public void setInvisible(boolean flag) {
      super.setInvisible(flag);
      this.bipedLeftArmwear.showModel = flag;
      this.bipedRightArmwear.showModel = flag;
      this.bipedLeftLegwear.showModel = flag;
      this.bipedRightLegwear.showModel = flag;
      this.bipedBodyWear.showModel = flag;
      this.bipedCape.showModel = flag;
      this.bipedDeadmau5Head.showModel = flag;
   }

   public void setAbstractClientPlayer(AbstractClientPlayer abstractClientPlayer) {
      BendsPlayerData bendsPlayerData = BendsPlayerData.createBendsPlayerData(abstractClientPlayer.getEntityId());
      if (bendsPlayerData != null) {
         this.renderOffset.set(bendsPlayerData.smoothVector3f3);
         this.renderRotation.set(bendsPlayerData.smoothVector3f2);
         this.renderItemRotation.set(bendsPlayerData.smoothVector3f);
      }
   }

   @Override
   public void setRotationAngles(float f, float f2, float f3, float f4, float f5, float f6, Entity entity) {
      if (Minecraft.getMinecraft().theWorld != null) {
         if (!Minecraft.getMinecraft().theWorld.isRemote || !Minecraft.getMinecraft().isGamePaused()) {
            BendsPlayerData bendsPlayerData = BendsPlayerData.createBendsPlayerData(entity.getEntityId());
            this.floatValue2 = f;
            this.floatValue4 = f2;
            this.headRotationX = f5;
            this.headRotationY = f4;
            if (Minecraft.getMinecraft().currentScreen != null) {
               this.headRotationY = 0.0F;
            }

            ((ModelRendererBends)this.bipedHead).setModelRendererBends(bendsPlayerData.modelRendererBends5);
            ((ModelRendererBends)this.bipedHeadwear).setModelRendererBends(bendsPlayerData.modelRendererBends12);
            ((ModelRendererBends)this.bipedBody).setModelRendererBends(bendsPlayerData.modelRendererBends9);
            ((ModelRendererBends)this.bipedRightArm).setModelRendererBends(bendsPlayerData.modelRendererBends8);
            ((ModelRendererBends)this.bipedLeftArm).setModelRendererBends(bendsPlayerData.modelRendererBends6);
            ((ModelRendererBends)this.bipedRightLeg).setModelRendererBends(bendsPlayerData.modelRendererBends2);
            ((ModelRendererBends)this.bipedLeftLeg).setModelRendererBends(bendsPlayerData.modelRendererBends);
            this.bipedRightForeArm.setModelRendererBends(bendsPlayerData.modelRendererBends3);
            this.bipedLeftForeArm.setModelRendererBends(bendsPlayerData.modelRendererBends11);
            this.bipedRightForeLeg.setModelRendererBends(bendsPlayerData.modelRendererBends4);
            this.bipedLeftForeLeg.setModelRendererBends(bendsPlayerData.modelRendererBends7);
            this.renderOffset.set(bendsPlayerData.smoothVector3f3);
            this.renderRotation.set(bendsPlayerData.smoothVector3f2);
            this.renderItemRotation.set(bendsPlayerData.smoothVector3f);
            this.swordTrail = bendsPlayerData.swordTrail;
            if (BendsPlayerData.createBendsPlayerData(entity.getEntityId()).isEnabled()) {
               this.renderOffset.setSmooth(new Vector3f(0.0F, -1.0F, 0.0F), 0.5F);
               this.renderRotation.setSmooth(new Vector3f(0.0F, 0.0F, 0.0F), 0.5F);
               this.renderItemRotation.setSmooth(new Vector3f(0.0F, 0.0F, 0.0F), 0.5F);
               ((ModelRendererBends)this.bipedHead).getModelRendererBends();
               ((ModelRendererBends)this.bipedHeadwear).getModelRendererBends();
               ((ModelRendererBends)this.bipedBody).getModelRendererBends();
               ((ModelRendererBends)this.bipedRightArm).getModelRendererBends();
               ((ModelRendererBends)this.bipedLeftArm).getModelRendererBends();
               ((ModelRendererBends)this.bipedRightLeg).getModelRendererBends();
               ((ModelRendererBends)this.bipedLeftLeg).getModelRendererBends();
               this.bipedRightForeArm.getModelRendererBends();
               this.bipedLeftForeArm.getModelRendererBends();
               this.bipedRightForeLeg.getModelRendererBends();
               this.bipedLeftForeLeg.getModelRendererBends();
               BendsVar.tempData = BendsPlayerData.createBendsPlayerData(entity.getEntityId());
               if (entity.isRiding()) {
                  BendsEntityRegistry.createBendsEntityRegistry(entity)
                     .computeBendsAnimation("riding")
                     .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                  BendsPack.handleModelBendsPlayer(this, "player", "riding");
               } else if (entity.isInWater()) {
                  BendsEntityRegistry.createBendsEntityRegistry(entity)
                     .computeBendsAnimation("swimming")
                     .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                  BendsPack.handleModelBendsPlayer(this, "player", "swimming");
               } else if (!BendsPlayerData.createBendsPlayerData(entity.getEntityId()).isEnabled2()
                  | BendsPlayerData.createBendsPlayerData(entity.getEntityId()).floatValue8 < 2.0F) {
                  BendsEntityRegistry.createBendsEntityRegistry(entity)
                     .computeBendsAnimation("jump")
                     .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                  BendsPack.handleModelBendsPlayer(this, "player", "jump");
               } else {
                  if (BendsPlayerData.createBendsPlayerData(entity.getEntityId()).vector3f3.x == 0.0F
                     & BendsPlayerData.createBendsPlayerData(entity.getEntityId()).vector3f3.z == 0.0F) {
                     BendsEntityRegistry.createBendsEntityRegistry(entity)
                        .computeBendsAnimation("stand")
                        .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                     BendsPack.handleModelBendsPlayer(this, "player", "stand");
                  } else if (entity.isSprinting()) {
                     BendsEntityRegistry.createBendsEntityRegistry(entity)
                        .computeBendsAnimation("sprint")
                        .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                     BendsPack.handleModelBendsPlayer(this, "player", "sprint");
                  } else {
                     BendsEntityRegistry.createBendsEntityRegistry(entity)
                        .computeBendsAnimation("walk")
                        .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                     BendsPack.handleModelBendsPlayer(this, "player", "walk");
                  }

                  if (entity.isSneaking()) {
                     BendsEntityRegistry.createBendsEntityRegistry(entity)
                        .computeBendsAnimation("sneak")
                        .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                     BendsPack.handleModelBendsPlayer(this, "player", "sneak");
                  }
               }

               if (this.aimedBow) {
                  BendsEntityRegistry.createBendsEntityRegistry(entity)
                     .computeBendsAnimation("bow")
                     .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                  BendsPack.handleModelBendsPlayer(this, "player", "bow");
               } else if ((
                     ((EntityPlayer)entity).getCurrentEquippedItem() == null || !(((EntityPlayer)entity).getCurrentEquippedItem().getItem() instanceof ItemPickaxe)
                  )
                  && (
                     ((EntityPlayer)entity).getCurrentEquippedItem() == null
                        || Block.getBlockFromItem(((EntityPlayer)entity).getCurrentEquippedItem().getItem()) == null
                  )) {
                  if (((EntityPlayer)entity).getCurrentEquippedItem() != null && ((EntityPlayer)entity).getCurrentEquippedItem().getItem() instanceof ItemAxe) {
                     BendsEntityRegistry.createBendsEntityRegistry(entity)
                        .computeBendsAnimation("axe")
                        .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                     BendsPack.handleModelBendsPlayer(this, "player", "axe");
                  } else {
                     BendsEntityRegistry.createBendsEntityRegistry(entity)
                        .computeBendsAnimation("attack")
                        .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                  }
               } else {
                  BendsEntityRegistry.createBendsEntityRegistry(entity)
                     .computeBendsAnimation("mining")
                     .handleEntityLivingBase((EntityLivingBase)entity, this, BendsPlayerData.createBendsPlayerData(entity.getEntityId()));
                  BendsPack.handleModelBendsPlayer(this, "player", "mining");
               }

               ((ModelRendererBends)this.bipedHead).setAmount(bendsPlayerData.ticksPerFrame);
               ((ModelRendererBends)this.bipedHeadwear).setAmount(bendsPlayerData.ticksPerFrame);
               ((ModelRendererBends)this.bipedBody).setAmount(bendsPlayerData.ticksPerFrame);
               ((ModelRendererBends)this.bipedLeftArm).setAmount(bendsPlayerData.ticksPerFrame);
               ((ModelRendererBends)this.bipedRightArm).setAmount(bendsPlayerData.ticksPerFrame);
               ((ModelRendererBends)this.bipedLeftLeg).setAmount(bendsPlayerData.ticksPerFrame);
               ((ModelRendererBends)this.bipedRightLeg).setAmount(bendsPlayerData.ticksPerFrame);
               this.bipedLeftForeArm.setAmount(bendsPlayerData.ticksPerFrame);
               this.bipedRightForeArm.setAmount(bendsPlayerData.ticksPerFrame);
               this.bipedLeftForeLeg.setAmount(bendsPlayerData.ticksPerFrame);
               this.bipedRightForeLeg.setAmount(bendsPlayerData.ticksPerFrame);
               this.renderOffset.update(bendsPlayerData.ticksPerFrame);
               this.renderRotation.update(bendsPlayerData.ticksPerFrame);
               this.renderItemRotation.update(bendsPlayerData.ticksPerFrame);
               this.swordTrail.setAmount(bendsPlayerData.ticksPerFrame);
               bendsPlayerData.flag = true;
            }

            BendsPlayerData.createBendsPlayerData(entity.getEntityId()).setModelBendsPlayer(this);
         }
      }
   }

   @Override
   public void renderLeftArm() {
      this.bipedLeftArm.renderWithRotation(0.0625F);
      this.bipedLeftArmwear.renderWithRotation(0.0625F);
   }

   public void setAmount(float f) {
      GL11.glTranslatef(this.renderOffset.current.x * f, -this.renderOffset.current.y * f, this.renderOffset.current.z * f);
      GL11.glRotatef(this.renderRotation.getX(), 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(this.renderRotation.getY(), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.renderRotation.getZ(), 0.0F, 0.0F, 1.0F);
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
      }

      GL11.glPopMatrix();
   }

   public ModelBendsPlayer(float f, boolean flag2, boolean flag) {
      super(f, flag2);
      this.renderRotation = new SmoothVector3f();
      this.renderItemRotation = new SmoothVector3f();
      this.swordTrail = new SwordTrail();
      this.textureWidth = 64;
      this.textureHeight = flag ? 64 : 32;
      this.flag = flag2;
      this.bipedDeadmau5Head = new ModelRendererBends(this, 24, 0);
      this.bipedDeadmau5Head.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, f);
      this.bipedCape = new ModelRendererBends(this, 0, 0);
      this.bipedCape.setTextureSize(64, 32);
      this.bipedCape.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, f);
      this.bipedHeadwear = new ModelRendererBends(this, 32, 0);
      this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f + 0.5F);
      this.bipedHeadwear.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedBody = new ModelRendererBends(this, 16, 16);
      this.bipedBody.addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4, f);
      this.bipedBody.setRotationPoint(0.0F, 12.0F, 0.0F);
      this.bipedHead = new ModelRendererBends(this, 0, 0).computeModelRendererBends(true);
      this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f);
      this.bipedHead.setRotationPoint(0.0F, -12.0F, 0.0F);
      if (flag2) {
         this.bipedLeftArm = new ModelRendererBendsChild(this, 32, 48)
            .computeModelRendererBendsChild((ModelRendererBends)this.bipedBody)
            .computeModelRendererBends(true);
         this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 3, 6, 4, f);
         this.bipedLeftArm.setRotationPoint(5.0F, -9.5F, 0.0F);
         this.bipedRightArm = new ModelRendererBendsChild(this, 40, 16)
            .computeModelRendererBendsChild((ModelRendererBends)this.bipedBody)
            .computeModelRendererBends(true);
         this.bipedRightArm.addBox(-2.0F, -2.0F, -2.0F, 3, 6, 4, f);
         this.bipedRightArm.setRotationPoint(-5.0F, -9.5F, 0.0F);
         this.bipedLeftArmwear = new ModelRendererBends(this, 48, 48);
         this.bipedLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 3, 6, 4, f + 0.25F);
         ((ModelRendererBends)this.bipedLeftArmwear).getModelBoxBends().floatValue3 -= 0.25F;
         ((ModelRendererBends)this.bipedLeftArmwear).getModelBoxBends().setModelRenderer(this.bipedLeftArmwear);
         this.bipedLeftArmwear.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.bipedRightArmwear = new ModelRendererBends(this, 40, 32);
         this.bipedRightArmwear.addBox(-2.0F, -2.0F, -2.0F, 3, 6, 4, f + 0.25F);
         ((ModelRendererBends)this.bipedRightArmwear).getModelBoxBends().floatValue3 -= 0.25F;
         ((ModelRendererBends)this.bipedRightArmwear).getModelBoxBends().setModelRenderer(this.bipedRightArmwear);
         this.bipedRightArmwear.setRotationPoint(0.0F, 0.0F, 0.0F);
         ((ModelRendererBends)this.bipedRightArm)
            .computeModelRendererBends3(-0.01F, 0.0F, -0.01F)
            .computeModelRendererBends5(3.02F, 6.0F, 4.02F)
            .getModelRendererBends2();
         ((ModelRendererBends)this.bipedLeftArm)
            .computeModelRendererBends3(-0.01F, 0.0F, -0.01F)
            .computeModelRendererBends5(3.02F, 6.0F, 4.02F)
            .getModelRendererBends2();
         this.bipedLeftForeArm = new ModelRendererBends(this, 32, 54);
         this.bipedLeftForeArm.addBox(-1.0F, 0.0F, -4.0F, 3, 6, 4, f);
         this.bipedLeftForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
         this.bipedLeftForeArm.getModelBoxBends().handleModelRenderer(this.bipedLeftForeArm, 3, 0.0F, -6.0F);
         this.bipedRightForeArm = new ModelRendererBends(this, 40, 22);
         this.bipedRightForeArm.addBox(-2.0F, 0.0F, -4.0F, 3, 6, 4, f);
         this.bipedRightForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
         this.bipedRightForeArm.getModelBoxBends().handleModelRenderer(this.bipedRightForeArm, 3, 0.0F, -6.0F);
         this.bipedLeftForeArmwear = new ModelRendererBends(this, 48, 54);
         this.bipedLeftForeArmwear.addBox(-1.0F, 0.0F, -4.0F, 3, 6, 4, f + 0.25F);
         this.bipedLeftForeArmwear.getModelBoxBends().floatValue3 -= 0.25F;
         this.bipedLeftForeArmwear.getModelBoxBends().floatValue9 += 0.25F;
         this.bipedLeftForeArmwear.getModelBoxBends().setModelRenderer(this.bipedLeftForeArmwear);
         this.bipedLeftForeArmwear.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.bipedLeftForeArmwear.getModelBoxBends().handleModelRenderer(this.bipedLeftForeArmwear, 3, 0.0F, -6.0F);
         this.bipedRightForeArmwear = new ModelRendererBends(this, 40, 38);
         this.bipedRightForeArmwear.addBox(-2.0F, 0.0F, -4.0F, 3, 6, 4, f + 0.25F);
         this.bipedRightForeArmwear.getModelBoxBends().floatValue3 -= 0.25F;
         this.bipedRightForeArmwear.getModelBoxBends().floatValue9 += 0.25F;
         this.bipedRightForeArmwear.getModelBoxBends().setModelRenderer(this.bipedRightForeArmwear);
         this.bipedRightForeArmwear.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.bipedRightForeArmwear.getModelBoxBends().handleModelRenderer(this.bipedRightForeArmwear, 3, 0.0F, -6.0F);
      } else {
         this.bipedLeftArm = new ModelRendererBendsChild(this, 32, 48)
            .computeModelRendererBendsChild((ModelRendererBends)this.bipedBody)
            .computeModelRendererBends(true);
         this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 6, 4, f);
         this.bipedLeftArm.setRotationPoint(5.0F, -10.0F, 0.0F);
         this.bipedRightArm = new ModelRendererBendsChild(this, 40, 16)
            .computeModelRendererBendsChild((ModelRendererBends)this.bipedBody)
            .computeModelRendererBends(true);
         this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 6, 4, f);
         this.bipedRightArm.setRotationPoint(-5.0F, -10.0F, 0.0F);
         this.bipedLeftArmwear = new ModelRendererBends(this, 48, 48);
         this.bipedLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 4, 6, 4, f + 0.25F);
         ((ModelRendererBends)this.bipedLeftArmwear).getModelBoxBends().floatValue3 -= 0.25F;
         ((ModelRendererBends)this.bipedLeftArmwear).getModelBoxBends().setModelRenderer(this.bipedLeftArmwear);
         this.bipedLeftArmwear.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.bipedRightArmwear = new ModelRendererBends(this, 40, 32);
         this.bipedRightArmwear.addBox(-3.0F, -2.0F, -2.0F, 4, 6, 4, f + 0.25F);
         this.bipedRightArmwear.setRotationPoint(0.0F, 0.0F, 0.0F);
         ((ModelRendererBends)this.bipedRightArm)
            .computeModelRendererBends3(-0.01F, 0.0F, -0.01F)
            .computeModelRendererBends5(4.02F, 6.0F, 4.02F)
            .getModelRendererBends2();
         ((ModelRendererBends)this.bipedLeftArm)
            .computeModelRendererBends3(-0.01F, 0.0F, -0.01F)
            .computeModelRendererBends5(4.02F, 6.0F, 4.02F)
            .getModelRendererBends2();
         this.bipedLeftForeArm = new ModelRendererBends(this, 32, 54);
         this.bipedLeftForeArm.addBox(-1.0F, 0.0F, -4.0F, 4, 6, 4, f);
         this.bipedLeftForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
         this.bipedLeftForeArm.getModelBoxBends().handleModelRenderer(this.bipedLeftForeArm, 3, 0.0F, -6.0F);
         this.bipedRightForeArm = new ModelRendererBends(this, 40, 22);
         this.bipedRightForeArm.addBox(-3.0F, 0.0F, -4.0F, 4, 6, 4, f);
         this.bipedRightForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
         this.bipedRightForeArm.getModelBoxBends().handleModelRenderer(this.bipedRightForeArm, 3, 0.0F, -6.0F);
         this.bipedLeftForeArmwear = new ModelRendererBends(this, 48, 54);
         this.bipedLeftForeArmwear.addBox(-1.0F, 0.0F, -4.0F, 4, 6, 4, f + 0.25F);
         this.bipedLeftForeArmwear.getModelBoxBends().floatValue3 -= 0.25F;
         this.bipedLeftForeArmwear.getModelBoxBends().floatValue9 += 0.25F;
         this.bipedLeftForeArmwear.getModelBoxBends().setModelRenderer(this.bipedLeftForeArmwear);
         this.bipedLeftForeArmwear.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.bipedLeftForeArmwear.getModelBoxBends().handleModelRenderer(this.bipedLeftForeArmwear, 3, 0.0F, -6.0F);
         this.bipedRightForeArmwear = new ModelRendererBends(this, 40, 38);
         this.bipedRightForeArmwear.addBox(-3.0F, 0.0F, -4.0F, 4, 6, 4, f + 0.25F);
         this.bipedRightForeArmwear.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.bipedRightForeArmwear.getModelBoxBends().handleModelRenderer(this.bipedRightForeArmwear, 3, 0.0F, -6.0F);
      }

      this.bipedRightLeg = new ModelRendererBends(this, 0, 16);
      this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
      this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
      this.bipedLeftLeg = new ModelRendererBends(this, 16, 48);
      this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
      this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
      this.bipedLeftLegwear = new ModelRendererBends(this, 0, 48);
      this.bipedLeftLegwear.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f + 0.25F);
      ((ModelRendererBends)this.bipedLeftLegwear).getModelBoxBends().floatValue3 -= 0.25F;
      ((ModelRendererBends)this.bipedLeftLegwear).getModelBoxBends().setModelRenderer(this.bipedLeftLegwear);
      this.bipedLeftLegwear.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedRightLegwear = new ModelRendererBends(this, 0, 32);
      this.bipedRightLegwear.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f + 0.25F);
      ((ModelRendererBends)this.bipedRightLegwear).getModelBoxBends().floatValue3 -= 0.25F;
      ((ModelRendererBends)this.bipedRightLegwear).getModelBoxBends().setModelRenderer(this.bipedRightLegwear);
      this.bipedRightLegwear.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedBodyWear = new ModelRendererBends(this, 16, 32);
      this.bipedBodyWear.addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4, f + 0.25F);
      this.bipedBodyWear.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedRightForeLeg = new ModelRendererBends(this, 0, 22);
      this.bipedRightForeLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, f);
      this.bipedRightForeLeg.setRotationPoint(0.0F, 6.0F, -2.0F);
      this.bipedRightForeLeg.getModelBoxBends().handleModelRenderer(this.bipedRightForeLeg, 3, 0.0F, -6.0F);
      this.bipedLeftForeLeg = new ModelRendererBends(this, 16, 54);
      this.bipedLeftForeLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, f);
      this.bipedLeftForeLeg.setRotationPoint(0.0F, 6.0F, -2.0F);
      this.bipedLeftForeLeg.getModelBoxBends().handleModelRenderer(this.bipedLeftForeLeg, 3, 0.0F, -6.0F);
      this.bipedRightForeLegwear = new ModelRendererBends(this, 0, 38);
      this.bipedRightForeLegwear.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, f + 0.25F);
      this.bipedRightForeLegwear.getModelBoxBends().floatValue3 -= 0.25F;
      this.bipedRightForeLegwear.getModelBoxBends().floatValue9 += 0.25F;
      this.bipedRightForeLegwear.getModelBoxBends().setModelRenderer(this.bipedRightForeLegwear);
      this.bipedRightForeLegwear.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedRightForeLegwear.getModelBoxBends().handleModelRenderer(this.bipedRightForeLegwear, 3, 0.0F, -6.0F);
      this.bipedLeftForeLegwear = new ModelRendererBends(this, 0, 54);
      this.bipedLeftForeLegwear.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, f + 0.25F);
      this.bipedLeftForeLegwear.getModelBoxBends().floatValue3 -= 0.25F;
      this.bipedLeftForeLegwear.getModelBoxBends().floatValue9 += 0.25F;
      this.bipedLeftForeLegwear.getModelBoxBends().setModelRenderer(this.bipedLeftForeLegwear);
      this.bipedLeftForeLegwear.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedLeftForeLegwear.getModelBoxBends().handleModelRenderer(this.bipedLeftForeLegwear, 3, 0.0F, -6.0F);
      this.bipedBody.addChild(this.bipedRightArm);
      this.bipedBody.addChild(this.bipedLeftArm);
      this.bipedBody.addChild(this.bipedHead);
      this.bipedBody.addChild(this.bipedBodyWear);
      this.bipedHead.addChild(this.bipedHeadwear);
      this.bipedRightArm.addChild(this.bipedRightForeArm);
      this.bipedLeftArm.addChild(this.bipedLeftForeArm);
      this.bipedRightArm.addChild(this.bipedRightArmwear);
      this.bipedLeftArm.addChild(this.bipedLeftArmwear);
      this.bipedRightForeArm.addChild(this.bipedRightForeArmwear);
      this.bipedLeftForeArm.addChild(this.bipedLeftForeArmwear);
      this.bipedRightLeg.addChild(this.bipedRightForeLeg);
      this.bipedLeftLeg.addChild(this.bipedLeftForeLeg);
      this.bipedRightLeg.addChild(this.bipedRightLegwear);
      this.bipedLeftLeg.addChild(this.bipedLeftLegwear);
      this.bipedRightForeLeg.addChild(this.bipedRightForeLegwear);
      this.bipedLeftForeLeg.addChild(this.bipedLeftForeLegwear);
      ((ModelRendererBendsChild)this.bipedRightArm).computeModelRendererBendsChild2(this.bipedRightForeArm);
      ((ModelRendererBendsChild)this.bipedLeftArm).computeModelRendererBendsChild2(this.bipedLeftForeArm);
      ((ModelRendererBends)this.bipedRightLeg).computeModelRendererBends3(-0.01F, 0.0F, -0.01F).computeModelRendererBends5(4.02F, 6.0F, 4.02F).getModelRendererBends2();
      ((ModelRendererBends)this.bipedLeftLeg)
         .computeModelRendererBends3(-0.01F, 0.0F, -0.01F)
         .computeModelRendererBends5(4.02F, 6.0F, 4.02F)
         .getModelRendererBends2();
   }

   @Override
   public void postRenderArm(float f) {
      if (this.flag) {
         this.bipedRightArm.rotationPointX++;
         this.bipedRightArm.postRender(f);
         this.bipedRightArm.rotationPointX--;
      } else {
         this.bipedRightArm.postRender(f);
      }
   }

   @Override
   public void renderRightArm() {
      this.bipedRightArm.renderWithRotation(0.0625F);
      this.bipedRightArmwear.renderWithRotation(0.0625F);
   }

   public void setAmount3(float f) {
      GL11.glRotatef(this.renderRotation.getX(), 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(this.renderRotation.getY(), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.renderRotation.getZ(), 0.0F, 0.0F, 1.0F);
   }
}
