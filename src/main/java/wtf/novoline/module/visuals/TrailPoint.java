package wtf.novoline.module.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.utils.Vec3d;

public class TrailPoint {
   private EntityPlayer entityPlayer;
   private float floatValue;
   private Vec3d vec3d;
   private float floatValue2;

   public static Vec3d vec3dOf(TrailPoint trailPoint) {
      return trailPoint.vec3d;
   }

   public TrailPoint(EntityPlayer entityPlayer) {
      boolean flag = false;
      if (entityPlayer instanceof EntityPlayerSP) {
         this.vec3d = new Vec3d(
            Minecraft.getMinecraft().getRenderManager().renderPosX,
            Minecraft.getMinecraft().getRenderManager().renderPosY,
            Minecraft.getMinecraft().getRenderManager().renderPosZ
         );
      } else {
         this.vec3d = new Vec3d(entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ);
      }

      this.floatValue = 0.0F;
      this.floatValue2 = 200.0F;
      this.entityPlayer = entityPlayer;
   }

   public TrailPoint(EntityPlayer entityPlayer, double d, double d2, double d3) {
      this.vec3d = new Vec3d(d, d2, d3);
      this.floatValue = 0.0F;
      this.floatValue2 = 200.0F;
      this.entityPlayer = entityPlayer;
   }

   public static float calculateAmount(TrailPoint trailPoint) {
      return trailPoint.floatValue2;
   }

   public static float calculateAmount(TrailPoint trailPoint, float f) {
      return trailPoint.floatValue2 = f;
   }
}
