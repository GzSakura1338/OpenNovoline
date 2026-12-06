package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class RidingAnimation extends BendsAnimation {
   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      BendsPlayerData bendsPlayerData = (BendsPlayerData)bendsEntityData;
      EntityPlayer entityPlayer = (EntityPlayer)entityLivingBase;
      modelBendsPlayer.renderOffset.setSmoothY(1.5F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(0.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothZ(0.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-85.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothY(45.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(-85.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothY(-45.0F, 0.3F);
      modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(60.0F);
      modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(60.0F);
      boolean flag = true;
      if (bendsEntityData.vector3f3.x == 0.0F & bendsEntityData.vector3f3.z == 0.0F) {
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-10.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-10.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothY(-10.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothY(10.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(0.0F, 0.3F);
         modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(-20.0F, 0.3F);
         modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(-20.0F, 0.3F);
      } else {
         float f = MathHelper.cos(entityPlayer.ticksExisted * 0.6F) * modelBendsPlayer.floatValue4;
         float f2 = MathHelper.cos(entityPlayer.ticksExisted * 0.3F) * modelBendsPlayer.floatValue4;
         if (f2 < 0.0F) {
            f2 = -f2;
         }

         modelBendsPlayer.renderOffset.setSmoothY(1.5F + f2 * 20.0F, 0.7F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(40.0F + f * 300.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-45.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-45.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothY(-10.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothY(10.0F, 0.3F);
         modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(-30.0F, 0.3F);
         modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(-30.0F, 0.3F);
      }

      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothY(modelBendsPlayer.headRotationY, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedHead)
         .rotation
         .setSmoothX(modelBendsPlayer.headRotationX - modelBendsPlayer.bipedBody.rotateAngleX / (float) Math.PI * 180.0F, 0.3F);
   }

   @Override
   public String getName() {
      return "riding";
   }
}
