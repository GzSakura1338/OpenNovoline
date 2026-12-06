package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;
import wtf.novoline.bends.util.GUtil;

public class WalkAnimation extends BendsAnimation {
   @Override
   public String getName() {
      return "walk";
   }

   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      boolean flag = false;
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm)
         .rotation
         .setSmoothX(0.5F * (float)(MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F + (float) Math.PI) * 2.0F * modelBendsPlayer.floatValue4 * 0.5F / Math.PI * 180.0));
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm)
         .rotation
         .setSmoothX(0.5F * (float)(MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F) * 2.0F * modelBendsPlayer.floatValue4 * 0.5F / Math.PI * 180.0));
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(5.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(-5.0F, 0.3F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg)
         .rotation
         .setSmoothX(-5.0F + 0.5F * (float)(MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F) * 1.4F * modelBendsPlayer.floatValue4 / Math.PI * 180.0), 1.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg)
         .rotation
         .setSmoothX(-5.0F + 0.5F * (float)(MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F + (float) Math.PI) * 1.4F * modelBendsPlayer.floatValue4 / Math.PI * 180.0), 1.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothY(0.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothY(0.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(2.0F, 0.2F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-2.0F, 0.2F);
      float f = (float)(modelBendsPlayer.floatValue2 * 0.6662F / Math.PI) % 2.0F;
      modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(f > 1.0F ? 45 : 0, 0.3F);
      modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(f > 1.0F ? 0 : 45, 0.3F);
      modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX((float)(Math.cos(modelBendsPlayer.floatValue2 * 0.6662F + (Math.PI / 2)) + 1.0) / 2.0F * -20.0F, 1.0F);
      modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX((float)(Math.cos(modelBendsPlayer.floatValue2 * 0.6662F) + 1.0) / 2.0F * -20.0F, 0.3F);
      float f2 = (float)Math.cos(modelBendsPlayer.floatValue2 * 0.6662F) * -20.0F;
      float f3 = (float)(Math.cos(modelBendsPlayer.floatValue2 * 0.6662F * 2.0F) * 0.5 + 0.5) * 10.0F - 2.0F;
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothY(f2, 0.5F);
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(f3);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothY(modelBendsPlayer.headRotationY - f2, 0.5F);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setSmoothX(modelBendsPlayer.headRotationX - f3);
      float f4 = modelBendsPlayer.headRotationY * 0.1F;
      f4 = GUtil.min(f4, 10.0F);
      f4 = GUtil.max(f4, -10.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothZ(-f4, 0.3F);
   }
}
