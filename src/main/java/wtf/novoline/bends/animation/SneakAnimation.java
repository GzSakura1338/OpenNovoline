package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class SneakAnimation extends BendsAnimation {
   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      float f = (float)(modelBendsPlayer.floatValue2 * 0.6662F / Math.PI) % 2.0F;
      boolean flag = true;
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg)
         .rotation
         .setSmoothX(-5.0F + 1.1F * (float)(MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F) * 1.4F * modelBendsPlayer.floatValue4 / Math.PI * 180.0), 1.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg)
         .rotation
         .setSmoothX(-5.0F + 1.1F * (float)(MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F + (float) Math.PI) * 1.4F * modelBendsPlayer.floatValue4 / Math.PI * 180.0), 1.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(10.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-10.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(-20.0F + 20.0F * MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F + (float) Math.PI));
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(-20.0F + 20.0F * MathHelper.cos(modelBendsPlayer.floatValue2 * 0.6662F));
      modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(f > 1.0F ? 45 : 10, 0.3F);
      modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(f > 1.0F ? 10 : 45, 0.3F);
      modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(f > 1.0F ? -10 : -45, 0.01F);
      modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(f > 1.0F ? -45 : -10, 0.01F);
      float f2 = 25.0F + (float)Math.cos(modelBendsPlayer.floatValue2 * 0.6662F * 2.0F) * 5.0F;
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX(f2);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX - ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.getX());
   }

   @Override
   public String getName() {
      return "sneak";
   }
}
