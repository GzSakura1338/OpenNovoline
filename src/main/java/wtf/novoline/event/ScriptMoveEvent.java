package wtf.novoline.event;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovementInput;

public class ScriptMoveEvent implements Event {
   private double z;
   private double y;
   private double x;

   @ScriptApi
   public double getZ() {
      return this.z;
   }

   @ScriptApi
   public void setY(double d) {
      this.y = d;
   }

   @ScriptApi
   public void setX(double d) {
      this.x = d;
   }

   public ScriptMoveEvent(double x, double y, double z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   @ScriptApi
   public void setZ(double d) {
      this.z = d;
   }

   @ScriptApi
   public double getY() {
      return this.y;
   }

   @ScriptApi
   public double getX() {
      return this.x;
   }

   @ScriptApi
   public void setMoveSpeed(double d) {
      Minecraft minecraft = Minecraft.getMinecraft();
      MovementInput movementInput = minecraft.thePlayer.getMovementInput();
      double d2 = movementInput.getAmount();
      double d3 = movementInput.getAmount2();
      double d4 = minecraft.thePlayer.rotationYaw;
      double d5 = d2 == 0.0 ? 90.0 : (d2 < 0.0 ? -45.0 : 45.0);
      boolean flag = d2 != 0.0 || d3 != 0.0;
      d4 += d2 < 0.0 ? 180.0 : 0.0;
      if (d3 < 0.0) {
         d4 += d5;
      } else if (d3 > 0.0) {
         d4 -= d5;
      }

      if (flag) {
         this.setX(-(MathHelper.calculateAmount(Math.toRadians(d4)) * d));
         this.setZ(MathHelper.calculateAmount2(Math.toRadians(d4)) * d);
      } else {
         this.setX(0.0);
         this.setZ(0.0);
      }
   }
}
