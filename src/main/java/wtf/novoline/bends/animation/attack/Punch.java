package wtf.novoline.bends.animation.attack;

import net.minecraft.entity.player.EntityPlayer;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class Punch {
   public static void animate(EntityPlayer entityPlayer, ModelBendsPlayer modelBendsPlayer, BendsPlayerData bendsPlayerData) {
      if (bendsPlayerData.vector3f3.x == 0.0F & bendsPlayerData.vector3f3.z == 0.0F) {
         modelBendsPlayer.renderRotation.setSmoothY(20.0F);
         modelBendsPlayer.renderOffset.setSmoothY(-2.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-90.0F, 0.3F);
         modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(-80.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-90.0F, 0.3F);
         modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(-80.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(20.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(-20.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(10.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-30.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(-30.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothY(-25.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(10.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-10.0F);
         modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(30.0F, 0.3F);
         modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(30.0F, 0.3F);
         if (bendsPlayerData.flag5) {
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothZ(100.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-90.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothX(modelBendsPlayer.headRotationX, 0.9F);
            modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(0.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(-20.0F, 0.6F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead)
               .rotation
               .setY(modelBendsPlayer.headRotationY - ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.getY() - 20.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX - 10.0F);
         } else {
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothZ(-100.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothY(30.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-90.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothX(modelBendsPlayer.headRotationX, 0.9F);
            modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(0.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(20.0F, 0.6F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead)
               .rotation
               .setY(modelBendsPlayer.headRotationY - 20.0F - ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.getY());
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX - 10.0F);
         }
      } else {
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-90.0F, 0.3F);
         modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(-80.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-90.0F, 0.3F);
         modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(-80.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(20.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(-20.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(10.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(0.0F, 0.3F);
         if (bendsPlayerData.flag5) {
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothZ(100.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-90.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothX(-20.0F + modelBendsPlayer.headRotationX, 0.9F);
            modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(0.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(-20.0F, 0.6F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY + 20.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX - 10.0F);
         } else {
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothZ(-100.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothY(-15.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-90.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothX(-20.0F + modelBendsPlayer.headRotationX, 0.9F);
            modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(0.0F, 0.9F);
            ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(20.0F, 0.6F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY - 20.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX - 10.0F);
         }
      }
   }
}
