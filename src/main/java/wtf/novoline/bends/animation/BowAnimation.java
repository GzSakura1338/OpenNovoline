package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;
import wtf.novoline.bends.util.GUtil;

public class BowAnimation extends BendsAnimation {
   @Override
   public String getName() {
      return "bow";
   }

   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      BendsPlayerData bendsPlayerData = (BendsPlayerData)bendsEntityData;
      boolean flag = true;
      EntityPlayer entityPlayer = (EntityPlayer)entityLivingBase;
      float f = 0.0F;
      if (entityPlayer != null) {
         f = entityPlayer.getItemInUseDuration();
      }

      if (f > 15.0F) {
         f = 15.0F;
      }

      if (f < 10.0F) {
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(0.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(0.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(30.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(0.0F, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(0.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-30.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-30.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothY(80.0F);
         float f2 = f / 10.0F;
         modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(f2 * -50.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothX(modelBendsPlayer.headRotationX - 30.0F, 0.3F);
      } else {
         float f3 = 20.0F - (f - 10.0F) / 5.0F * 20.0F;
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(f3, 0.3F);
         float f4 = (f - 10.0F) / 5.0F * -25.0F;
         ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(f4 + modelBendsPlayer.headRotationY, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-90.0F - f3, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-30.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothY(80.0F);
         float f5 = f / 10.0F;
         modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(f5 * -30.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).preRotation.setSmoothY(f4);
         float f6 = -90.0F + modelBendsPlayer.headRotationX;
         f6 = GUtil.max(f6, -120.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).preRotation.setSmoothX(f6, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(modelBendsPlayer.headRotationX - 90.0F);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(-f4);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).preRotation.setSmoothX(-f3, 0.3F);
         ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX);
      }
   }
}
