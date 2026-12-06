package wtf.novoline.bends.animation.attack;

import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class AttackStance {
   public static void animate(EntityPlayer entityPlayer, ModelBendsPlayer modelBendsPlayer, BendsPlayerData bendsPlayerData) {
      if (bendsPlayerData.isEnabled2()) {
         if (bendsPlayerData.vector3f3.x == 0.0F & bendsPlayerData.vector3f3.z == 0.0F) {
            modelBendsPlayer.renderRotation.setSmoothY(30.0F, 0.3F);
            Vector3f vector3f = new Vector3f(0.0F, 0.0F, 0.0F);
            vector3f.x = 20.0F;
            ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmooth(vector3f, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY - 30.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).preRotation.setSmoothX(-vector3f.x, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).preRotation.setSmoothY(-vector3f.y, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-30.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(-30.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothY(-25.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(10.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-10.0F);
            modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(30.0F, 0.3F);
            modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(30.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothZ(60.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(60.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(20.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothZ(-80.0F, 0.3F);
            modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(-20.0F, 0.3F);
            modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(-60.0F, 0.3F);
            modelBendsPlayer.renderItemRotation.setSmoothX(65.0F, 0.3F);
            modelBendsPlayer.renderOffset.setSmoothY(-2.0F);
         } else if (entityPlayer.isSprinting()) {
            ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(20.0F, 0.3F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY - 20.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX - 15.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothY(0.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothY(0.0F);
            ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(60.0F, 0.3F);
            modelBendsPlayer.renderItemRotation.setSmoothX(90.0F, 0.3F);
         }
      }
   }
}
