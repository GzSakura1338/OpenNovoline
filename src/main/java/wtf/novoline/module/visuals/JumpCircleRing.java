package wtf.novoline.module.visuals;

import wtf.novoline.module.visuals.JumpCircle;
import wtf.novoline.utils.Vec3d;

public class JumpCircleRing {
   public final JumpCircle jumpCircle;
   private Vec3d vec3d;
   private float floatValue;
   private float floatValue2;

   public static float calculateAmount(JumpCircleRing jumpCircleRing) {
      return jumpCircleRing.floatValue2;
   }

   public float getAmount() {
      return this.floatValue;
   }

   public static Vec3d vec3dOf(JumpCircleRing jumpCircleRing) {
      return jumpCircleRing.vec3d;
   }

   public void setAmount2(float f) {
      this.floatValue = f;
   }

   public JumpCircleRing(JumpCircle jumpCircle) {
      this.jumpCircle = jumpCircle;
      this.vec3d = new Vec3d(
         JumpCircle.minecraftOf(jumpCircle).thePlayer.posX,
         JumpCircle.minecraftOf3(jumpCircle).thePlayer.prevPosY,
         JumpCircle.minecraftOf2(jumpCircle).thePlayer.posZ
      );
      this.floatValue = 0.0F;
      this.floatValue2 = 180.0F;
   }

   public JumpCircleRing(JumpCircle jumpCircle, double d, double d2, double d3) {
      this.jumpCircle = jumpCircle;
      this.vec3d = new Vec3d(d, d2, d3);
      this.floatValue = 0.0F;
      this.floatValue2 = 180.0F;
   }

   public float getAmount2() {
      return this.floatValue2;
   }

   public void setAmount(float f) {
      this.floatValue2 = f;
   }
}
