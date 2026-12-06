package wtf.novoline.script.api;

import net.minecraft.entity.Entity;
import wtf.novoline.event.ScriptApi;
import wtf.novoline.utils.RotationUtils;
import wtf.novoline.utils.Vec3d;

public class AngleUtil {
   @ScriptApi
   public float[] getAngles(Entity entity) {
      return RotationUtils.getRotationsToEntity(entity);
   }

   @ScriptApi
   public float getYawToPoint(double d, double d2) {
      return RotationUtils.getInterpolatedYawTo(d, d2);
   }

   @ScriptApi
   public Vec3d getVec3(double d, double d2, double d3) {
      return new Vec3d(d, d2, d3);
   }
}
