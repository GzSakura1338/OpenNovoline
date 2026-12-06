package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;
import wtf.novoline.bends.util.GUtil;

public class SwimmingAnimation extends BendsAnimation {
   @Override
   public String getName() {
      return "swimming";
   }

   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      BendsPlayerData bendsPlayerData = (BendsPlayerData)bendsEntityData;
      float f = (MathHelper.cos(bendsPlayerData.ticks * 0.1625F) + 1.0F) / 2.0F;
      float f2 = (-MathHelper.sin(bendsPlayerData.ticks * 0.1625F) + 1.0F) / 2.0F;
      float f3 = MathHelper.cos(bendsPlayerData.ticks * 0.4625F);
      float f4 = (float)(bendsPlayerData.ticks * 0.1625F % (Math.PI * 2)) / (float) (Math.PI * 2);
      float f5 = f * 2.0F;
      f5--;
      boolean flag = true;
      f5 = GUtil.max(f5, 0.0F);
      if (bendsPlayerData.vector3f3.x == 0.0F & bendsPlayerData.vector3f3.z == 0.0F) {
         f = (MathHelper.cos(bendsPlayerData.ticks * 0.0825F) + 1.0F) / 2.0F;
         f2 = (-MathHelper.sin(bendsPlayerData.ticks * 0.0825F) + 1.0F) / 2.0F;
         f3 = MathHelper.cos(bendsPlayerData.ticks * 0.2625F);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).preRotation.setSmoothX(0.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(f2 * 30.0F - 15.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(f2 * 30.0F - 15.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(-f * 30.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(f * 30.0F);
         modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(f2 * -40.0F, 0.3F);
         modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(f2 * -40.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(f3 * 40.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-f3 * 40.0F, 0.3F);
         modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(5.0F, 0.4F);
         modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(5.0F, 0.4F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(f * 10.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothX(modelBendsPlayer.headRotationX);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothY(modelBendsPlayer.headRotationY);
      } else {
         ((ModelRendererBends)modelBendsPlayer.bipedHead).preRotation.setSmoothX(-70.0F - f * -20.0F, 0.3F);
         modelBendsPlayer.renderRotation.setSmoothX(70.0F, 0.3F);
         modelBendsPlayer.renderOffset.setSmoothZ(10.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothY(90.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothY(-90.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(f * -120.0F - 45.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(f * -120.0F - 45.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothZ(f * -20.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothZ(-(f * -20.0F));
         modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(f4 < 0.55F | f4 > 0.9 ? f5 * -60.0F : -60.0F, 0.3F);
         modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(f4 < 0.55F | f4 > 0.9 ? f5 * -60.0F : -60.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(f3 * 40.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(-f3 * 40.0F, 0.3F);
         modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(5.0F, 0.4F);
         modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(5.0F, 0.4F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(f * -20.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothX(modelBendsPlayer.headRotationX);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothY(modelBendsPlayer.headRotationY);
         modelBendsPlayer.renderItemRotation.setSmoothX(f * 120.0F, 0.3F);
      }
   }
}
