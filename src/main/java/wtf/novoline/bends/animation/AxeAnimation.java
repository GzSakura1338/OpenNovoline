package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class AxeAnimation extends BendsAnimation {
   @Override
   public String getName() {
      return "axe";
   }

   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      BendsPlayerData bendsPlayerData = (BendsPlayerData)bendsEntityData;
      EntityPlayer entityPlayer = (EntityPlayer)entityLivingBase;
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZero(0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZero(0.3F);
      modelBendsPlayer.bipedRightForeArm.rotation.setSmoothZero(0.3F);
      modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothZero(0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(10.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-10.0F, 0.3F);
      modelBendsPlayer.renderOffset.setSmoothY(-1.5F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothY(90.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothY(0.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothX(-80.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothY(90.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothY(-40.0F, 0.3F);
      boolean flag = true;
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothX(-70.0F, 0.3F);
      if (entityPlayer.isSwingInProgress) {
         float f = 1.8F;
         float f2 = entityPlayer.ticksExisted * f / 20.0F % 1.0F;
         float f3 = (entityPlayer.ticksExisted - 2) * f / 20.0F % 1.0F;
         float f4 = (MathHelper.cos(f2 * (float) Math.PI * 2.0F) + 1.0F) / 2.0F * 2.0F;
         if (f4 > 1.0F) {
            f4 = 1.0F;
         }

         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothY(90.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothY(40.0F - 90.0F * f4, 0.7F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothX(-80.0F, 0.7F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothY(90.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothY(0.0F - 70.0F * f4, 0.7F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothX(-70.0F, 0.7F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(f4 * 20.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX - f4 * 20.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY - f4 * 20.0F);
      }
   }
}
