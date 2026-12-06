package wtf.novoline.bends.animation.attack;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSword;
import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;
import wtf.novoline.bends.util.GUtil;

public class AttackCombo0 {
   public static void animate(EntityPlayer entityPlayer, ModelBendsPlayer modelBendsPlayer, BendsPlayerData bendsPlayerData) {
      if (bendsPlayerData.ticksAfterPunch < 0.5F) {
         modelBendsPlayer.swordTrail.reset();
      }

      if (entityPlayer.getCurrentEquippedItem() != null && bendsPlayerData.ticksAfterPunch < 4.0F & entityPlayer.getCurrentEquippedItem().getItem() instanceof ItemSword) {
         modelBendsPlayer.swordTrail.add(modelBendsPlayer);
      }

      float f = bendsPlayerData.ticksAfterPunch / 10.0F;
      float f2 = f * 3.0F;
      f2 = GUtil.min(f2, 1.0F);
      if (!entityPlayer.isRiding()) {
         modelBendsPlayer.renderRotation.setSmoothY(30.0F, 0.7F);
      }

      Vector3f vector3f = new Vector3f(0.0F, 0.0F, 0.0F);
      vector3f.x = 20.0F - f2 * 20.0F;
      vector3f.y = -90.0F * f2;
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmooth(vector3f, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).preRotation.setSmoothX(-modelBendsPlayer.bipedBody.rotateAngleX, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).preRotation.setSmoothY(-modelBendsPlayer.bipedBody.rotateAngleY - 30.0F, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothZ(60.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-20.0F + f2 * 100.0F, 3.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(60.0F - f2 * 180.0F, 3.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothY(0.0F, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(0.0F, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(20.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothZ(-80.0F, 0.3F);
      modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(-20.0F, 0.3F);
      modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(-60.0F, 0.3F);
      if (bendsPlayerData.vector3f3.x == 0.0F & bendsPlayerData.vector3f3.z == 0.0F) {
         ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-30.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(-30.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothY(0.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothY(-25.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(10.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-10.0F);
         modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(30.0F, 0.3F);
         modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(30.0F, 0.3F);
         if (!entityPlayer.isRiding()) {
            modelBendsPlayer.renderOffset.setSmoothY(-2.0F);
         }
      } else {
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(-70.0F * f2, 0.9F);
      }

      modelBendsPlayer.renderItemRotation.setSmoothX(180.0F, 0.9F);
   }
}
