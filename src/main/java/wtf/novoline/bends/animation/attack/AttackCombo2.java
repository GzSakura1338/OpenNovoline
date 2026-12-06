package wtf.novoline.bends.animation.attack;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;
import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;
import wtf.novoline.bends.util.GUtil;

public class AttackCombo2 {
   public static void animate(EntityPlayer entityPlayer, ModelBendsPlayer modelBendsPlayer, BendsPlayerData bendsPlayerData) {
      if (bendsPlayerData.ticksAfterPunch < 0.5F) {
         modelBendsPlayer.swordTrail.reset();
      }

      if (entityPlayer.getCurrentEquippedItem() != null && entityPlayer.getCurrentEquippedItem().getItem() instanceof ItemSword) {
         modelBendsPlayer.swordTrail.add(modelBendsPlayer);
      }

      float f = bendsPlayerData.ticksAfterPunch / 10.0F;
      float f2 = f * 2.0F;
      f2 = GUtil.min(f2, 1.0F);
      float f3 = f * 1.6F;
      f3 = GUtil.min(f3, 1.0F);
      float f4 = 50.0F + 360.0F * f3;
      float f5 = 50.0F + 360.0F * f3;

      while (f5 > 360.0F) {
         f5 -= 360.0F;
      }

      if (f4 > 360.0F) {
         float f6 = (f - bendsPlayerData.ticksPerFrame / 10.0F) * 2.0F;
         f6 = GUtil.min(f6, 1.0F);
         modelBendsPlayer.renderRotation.start.y = f5;
         modelBendsPlayer.renderRotation.end.y = f5;
         modelBendsPlayer.renderRotation.completion.y = 0.0F;
      } else {
         modelBendsPlayer.renderRotation.setSmoothY(f4, 0.7F);
      }

      Vector3f vector3f = new Vector3f(0.0F, 0.0F, 0.0F);
      vector3f.x = 20.0F - f * 20.0F;
      vector3f.y = -40.0F * f;
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmooth(vector3f, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).preRotation.setSmoothX(-vector3f.x, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).preRotation.setSmoothY(-vector3f.y, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-30.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(-30.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(10.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-10.0F);
      modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(30.0F, 0.3F);
      modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(30.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothZ(-(-60.0F - f3 * 80.0F), 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-20.0F + f2 * 70.0F, 3.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothY(0.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(0.0F, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(20.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothZ(-80.0F, 0.3F);
      modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(-20.0F, 0.3F);
      modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(-60.0F, 0.3F);
      modelBendsPlayer.renderItemRotation.setSmoothX(90.0F * f, 0.9F);
      float f7 = bendsPlayerData.ticksAfterPunch * 5.0F;
      float f8 = bendsPlayerData.ticksAfterPunch * 5.0F;
      f7 = (MathHelper.cos(f7 * 0.0625F) + 1.0F) / 2.0F * 20.0F;
      f8 = (MathHelper.cos(f8 * 0.0625F) + 1.0F) / 2.0F * 20.0F;
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothY(0.0F, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothY(-25.0F, 0.9F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(f7);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-f7);
      modelBendsPlayer.renderOffset.setSmoothY(-2.0F);
   }
}
