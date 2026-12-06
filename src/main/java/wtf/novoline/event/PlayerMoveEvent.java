package wtf.novoline.event;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

public class PlayerMoveEvent implements Event {
   private double z;
   private double x;
   private double y;

   public void setMoveSpeed(double d) {
      Minecraft minecraft = Minecraft.getMinecraft();
      boolean flag = false;
      double moveYaw = minecraft.thePlayer.getMoveYaw();
      if (minecraft.thePlayer.isMoving()) {
         this.setX(-(MathHelper.calculateAmount(Math.toRadians(moveYaw)) * d));
         this.setZ(MathHelper.calculateAmount2(Math.toRadians(moveYaw)) * d);
      } else {
         this.setX(0.0);
         this.setZ(0.0);
      }
   }

   public void setMoveSpeedAndMotion(float f, double d) {
      EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().thePlayer;
      boolean flag = false;
      if (entityPlayerSP.isMoving()) {
         this.setX(entityPlayerSP.motionX = -(MathHelper.calculateAmount(Math.toRadians(f)) * d));
         this.setZ(entityPlayerSP.motionZ = MathHelper.calculateAmount2(Math.toRadians(f)) * d);
      } else {
         this.setX(0.0);
         this.setZ(0.0);
      }
   }

   public double getZ() {
      return this.z;
   }

   public void setMoveSpeedAndMotion(double d) {
      EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().thePlayer;
      int n = 122;
      if (entityPlayerSP.isMoving()) {
         this.setX(entityPlayerSP.motionX = -(MathHelper.calculateAmount(Math.toRadians(entityPlayerSP.getMoveYaw())) * d));
         this.setZ(entityPlayerSP.motionZ = MathHelper.calculateAmount2(Math.toRadians(entityPlayerSP.getMoveYaw())) * d);
      } else {
         this.setX(0.0);
         this.setZ(0.0);
      }
   }

   public void setMoveSpeed(float f, double d) {
      EntityPlayerSP entityPlayerSP = Minecraft.getMinecraft().thePlayer;
      boolean flag = false;
      if (entityPlayerSP.isMoving()) {
         this.setX(-(MathHelper.calculateAmount(Math.toRadians(f)) * d));
         this.setZ(MathHelper.calculateAmount2(Math.toRadians(f)) * d);
      } else {
         this.setX(0.0);
         this.setZ(0.0);
      }
   }

   public void setZ(double d) {
      this.z = d;
   }

   public PlayerMoveEvent(double d, double d2, double d3) {
      ScriptMoveEvent scriptMoveEvent = new ScriptMoveEvent(d, d2, d3);
      EventBus.post(scriptMoveEvent);
      this.x = scriptMoveEvent.getX();
      this.y = scriptMoveEvent.getY();
      this.z = scriptMoveEvent.getZ();
   }

   public void setSpeed(double d) {
      this.y = d;
   }

   public double getX() {
      return this.x;
   }

   public void setX(double d) {
      this.x = d;
   }

   public double getY() {
      return this.y;
   }
}
