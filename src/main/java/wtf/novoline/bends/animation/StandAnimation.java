package wtf.novoline.bends.animation;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.util.vector.Vector3f;
import wtf.novoline.bends.data.BendsEntityData;
import wtf.novoline.bends.data.BendsPlayerData;
import wtf.novoline.bends.model.ModelBendsPlayer;
import wtf.novoline.bends.model.ModelRendererBends;

public class StandAnimation extends BendsAnimation {
   @Override
   public void handleEntityLivingBase(EntityLivingBase entityLivingBase, ModelBase modelBase, BendsEntityData bendsEntityData) {
      ModelBendsPlayer modelBendsPlayer = (ModelBendsPlayer)modelBase;
      BendsPlayerData bendsPlayerData = (BendsPlayerData)bendsEntityData;
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmooth(new Vector3f(0.0F, 0.0F, 0.0F), 0.5F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothZ(2.0F, 0.2F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothZ(-2.0F, 0.2F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothX(0.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothX(0.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightLeg).rotation.setSmoothY(5.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftLeg).rotation.setSmoothY(-5.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothX(0.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothX(0.0F, 0.1F);
      modelBendsPlayer.bipedRightForeLeg.rotation.setSmoothX(4.0F, 0.1F);
      modelBendsPlayer.bipedLeftForeLeg.rotation.setSmoothX(4.0F, 0.1F);
      modelBendsPlayer.bipedRightForeArm.rotation.setSmoothX(-4.0F, 0.1F);
      modelBendsPlayer.bipedLeftForeArm.rotation.setSmoothX(-4.0F, 0.1F);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setX(modelBendsPlayer.headRotationX);
      ((ModelRendererBends)modelBendsPlayer.bipedHead).rotation.setY(modelBendsPlayer.headRotationY);
      ((ModelRendererBends)modelBendsPlayer.bipedBody).rotation.setSmoothX((float)((Math.cos(bendsPlayerData.ticks / 10.0F) - 1.0) / 2.0) * -3.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedLeftArm).rotation.setSmoothZ(-((float)((Math.cos(bendsPlayerData.ticks / 10.0F + (Math.PI / 2)) - 1.0) / 2.0)) * -5.0F);
      ((ModelRendererBends)modelBendsPlayer.bipedRightArm).rotation.setSmoothZ(-((float)((Math.cos(bendsPlayerData.ticks / 10.0F + (Math.PI / 2)) - 1.0) / 2.0)) * 5.0F);
   }

   @Override
   public String getName() {
      return "stand";
   }
}
