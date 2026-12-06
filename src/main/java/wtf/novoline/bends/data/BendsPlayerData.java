package wtf.novoline.bends.data;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import wtf.novoline.bends.SmoothVector3f;
import wtf.novoline.bends.SwordTrail;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class BendsPlayerData extends BendsEntityData {
   public static List<BendsPlayerData> list = new ArrayList();
   public ModelRendererBends modelRendererBends;
   public ModelRendererBends modelRendererBends2;
   public ModelRendererBends modelRendererBends3;
   public boolean flag4;
   public int intValue2;
   public ModelRendererBends modelRendererBends4;
   public ModelRendererBends modelRendererBends5;
   public ModelRendererBends modelRendererBends6;
   public SmoothVector3f smoothVector3f;
   public SmoothVector3f smoothVector3f2;
   public ModelRendererBends modelRendererBends7;
   public ModelRendererBends modelRendererBends8;
   public ModelRendererBends modelRendererBends9;
   public ModelRendererBends modelRendererBends10;
   public ModelRendererBends modelRendererBends11;
   public ModelRendererBends modelRendererBends12;
   public SwordTrail swordTrail;
   public SmoothVector3f smoothVector3f3 = new SmoothVector3f();
   public ModelRendererBends modelRendererBends13;
   public boolean flag5;

   public void setModelBendsPlayer(ModelBendsPlayer modelBendsPlayer) {
      if (this.modelRendererBends5 == null) {
         this.modelRendererBends5 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends5.setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedHead);
      if (this.modelRendererBends12 == null) {
         this.modelRendererBends12 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends12.setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedHeadwear);
      if (this.modelRendererBends9 == null) {
         this.modelRendererBends9 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends9.setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedBody);
      if (this.modelRendererBends8 == null) {
         this.modelRendererBends8 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends8.setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedRightArm);
      if (this.modelRendererBends6 == null) {
         this.modelRendererBends6 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends6.setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedLeftArm);
      if (this.modelRendererBends2 == null) {
         this.modelRendererBends2 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends2.setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedRightLeg);
      if (this.modelRendererBends == null) {
         this.modelRendererBends = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends.setModelRendererBends((ModelRendererBends)modelBendsPlayer.bipedLeftLeg);
      if (this.modelRendererBends3 == null) {
         this.modelRendererBends3 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends3.setModelRendererBends(modelBendsPlayer.bipedRightForeArm);
      if (this.modelRendererBends11 == null) {
         this.modelRendererBends11 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends11.setModelRendererBends(modelBendsPlayer.bipedLeftForeArm);
      if (this.modelRendererBends4 == null) {
         this.modelRendererBends4 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends4.setModelRendererBends(modelBendsPlayer.bipedRightForeLeg);
      if (this.modelRendererBends7 == null) {
         this.modelRendererBends7 = new ModelRendererBends(modelBendsPlayer);
      }

      this.modelRendererBends7.setModelRendererBends(modelBendsPlayer.bipedLeftForeLeg);
      this.smoothVector3f3.set(modelBendsPlayer.renderOffset);
      this.smoothVector3f2.set(modelBendsPlayer.renderRotation);
      this.smoothVector3f.set(modelBendsPlayer.renderItemRotation);
      this.swordTrail = modelBendsPlayer.swordTrail;
   }

   @Override
   public void resetTicksAfterPunch() {
      if (this.getEntityLivingBase().getHeldItem() != null) {
         if (this.ticksAfterPunch > 6.0F) {
            if (this.intValue2 == 0) {
               this.intValue2 = 1;
               this.ticksAfterPunch = 0.0F;
            } else if (this.ticksAfterPunch < 15.0F) {
               if (this.intValue2 == 1) {
                  this.intValue2 = 2;
               } else if (this.intValue2 == 2) {
                  this.intValue2 = 3;
               } else if (this.intValue2 == 3) {
                  this.intValue2 = 1;
               }

               this.ticksAfterPunch = 0.0F;
            }
         }
      } else {
         this.flag5 = !this.flag5;
         this.ticksAfterPunch = 0.0F;
      }
   }

   @Override
   public void update(float f) {
      super.update(f);
      if (this.ticksAfterPunch > 20.0F) {
         this.intValue2 = 0;
      }

      if (this.floatValue3 - this.ticksPerFrame == 0.0F) {
         this.flag4 = !this.flag4;
      }
   }

   public BendsPlayerData(int n) {
      super(n);
      this.smoothVector3f2 = new SmoothVector3f();
      this.smoothVector3f = new SmoothVector3f();
      this.swordTrail = new SwordTrail();
      this.flag4 = false;
      this.flag5 = false;
      this.intValue2 = 0;
   }

   @Override
   public void run3() {
      super.run3();
   }

   public static void handleBendsPlayerData(BendsPlayerData bendsPlayerData) {
      list.add(bendsPlayerData);
   }

   public static BendsPlayerData createBendsPlayerData(int n) {
      for (int i = 0; i < list.size(); i++) {
         if (((BendsPlayerData)list.get(i)).entityId == n) {
            return (BendsPlayerData)list.get(i);
         }
      }

      BendsPlayerData bendsPlayerData = new BendsPlayerData(n);
      if (Minecraft.getMinecraft().theWorld.getEntityByID(n) != null) {
         list.add(bendsPlayerData);
      }

      return bendsPlayerData;
   }
}
