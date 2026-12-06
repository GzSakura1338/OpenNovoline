package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class JumpAnimation extends BendsAnimation {
   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      BendsPlayerData bendsPlayerData = (BendsPlayerData)bendsEntityData;
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(0.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(0.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothZ(0.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(45.0F, 0.05F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(-45.0F, 0.05F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(0.0F, 0.5F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(0.0F, 0.5F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(10.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-10.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-20.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(-20.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-45.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(-45.0F, 0.1F);
      modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(50.0F, 0.1F);
      modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(50.0F, 0.1F);
      modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(0.0F, 0.3F);
      modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(0.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX - modelBendsPlayer.bipedBody.rotateAngleX);
      boolean flag = true;
      if (bendsPlayerData.floatValue5 < 2.0F) {
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(20.0F, 2.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(0.0F, 2.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(0.0F, 2.0F);
         modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(0.0F, 2.0F);
         modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(0.0F, 2.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(2.0F, 2.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(-2.0F, 2.0F);
         modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(-20.0F, 2.0F);
         modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(-20.0F, 2.0F);
      }

      if (bendsEntityData.vector3f3.x != 0.0F | bendsEntityData.vector3f3.z != 0.0F) {
         if (entityLivingBase.isSprinting()) {
            float f = bendsEntityData.vector3f3.y;
            if (f < -0.2F) {
               f = -0.2F;
            }

            if (f > 0.2F) {
               f = 0.2F;
            }

            f = f * -100.0F + 20.0F;
            ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(f, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(5.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-5.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(10.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(-10.0F, 0.3F);
            float f2;
            if (bendsPlayerData.flag4) {
               ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-45.0F, 0.4F);
               ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(45.0F, 0.4F);
               ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(50.0F, 0.3F);
               ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-50.0F, 0.3F);
               f2 = 20.0F;
            } else {
               ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(45.0F, 0.4F);
               ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(-45.0F, 0.4F);
               ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-50.0F, 0.3F);
               ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(50.0F, 0.3F);
               f2 = -20.0F;
            }

            ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(f2, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY - f2);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX - 20.0F);
            float f3 = modelBendsPlayer.bipedRightLeg.rotateAngleX;
            modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(f3 < 0.0F ? 45 : 2, 0.3F);
            modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(f3 < 0.0F ? 2 : 45, 0.3F);
         } else {
            ((ModelRendererBends)modelBendsPlayer.bipedRightLeg)
               .rotation
               .setSmoothX(-5.0F + 0.5F * (float)(MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F) * 1.4F * modelBendsPlayer.floatValue4 / Math.PI * 180.0), 1.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg)
               .rotation
               .setSmoothX(
                  -5.0F + 0.5F * (float)(MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F + (float) Math.PI) * 1.4F * modelBendsPlayer.floatValue4 / Math.PI * 180.0), 1.0F
               );
            float f4 = (float)(modelBendsPlayer.floatValue2 * 0.6662F / Math.PI) % 2.0F;
            modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(f4 > 1.0F ? 45 : 0, 0.3F);
            modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(f4 > 1.0F ? 0 : 45, 0.3F);
            modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX((float)(Math.cos(modelBendsPlayer.floatValue2 * 0.6662F + (Math.PI / 2)) + 1.0) / 2.0F * -20.0F, 1.0F);
            modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX((float)(Math.cos(modelBendsPlayer.floatValue2 * 0.6662F) + 1.0) / 2.0F * -20.0F, 0.3F);
         }
      }
   }

   @Override
   public String getName() {
      return "jump";
   }
}
