package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class MiningAnimation extends BendsAnimation {
   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      BendsPlayerData bendsPlayerData = (BendsPlayerData)bendsEntityData;
      EntityPlayer entityPlayer = (EntityPlayer)entityLivingBase;
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(10.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-10.0F, 0.3F);
      modelBendsPlayer.renderOffset.setSmoothY(-1.5F, 0.3F);
      if (entityPlayer.isSwingInProgress) {
         float f = 1.8F;
         float f2 = entityPlayer.ticksExisted * f / 20.0F % 1.0F;
         float f3 = (entityPlayer.ticksExisted - 2) * f / 20.0F % 1.0F;
         float f4 = (MathHelper.cos(f2 * (float) Math.PI * 2.0F) + 1.0F) / 2.0F * -60.0F - 30.0F + modelBendsPlayer.headRotationX * 0.5F - 30.0F;
         float f5 = 30.0F + MathHelper.cos((f4 - 90.0F) / 180.0F * 3.14F) * -5.0F;
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(f4, 0.7F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothY(-f5, 0.7F);
         modelBendsPlayer.renderItemRotation.setSmoothZ(-30.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(MathHelper.sin(f3 * (float) Math.PI * 2.0F) * -20.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothX(modelBendsPlayer.headRotationX - modelBendsPlayer.bipedBody.rotateAngleX);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothY(modelBendsPlayer.headRotationY - modelBendsPlayer.bipedBody.rotateAngleY);
      }
   }

   @Override
   public String getName() {
      return "mining";
   }
}
