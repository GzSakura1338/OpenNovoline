package wtf.novoline.module.combat;

import net.minecraft.client.Minecraft;

public class StrafePoint {
   public double doubleValue;
   public double doubleValue2;
   public int intValue;

   public double getAmount() {
      double d = Math.abs(Minecraft.getMinecraft().thePlayer.posX - this.doubleValue);
      double d2 = Math.abs(Minecraft.getMinecraft().thePlayer.posZ - this.doubleValue2);
      return Math.sqrt(d * d + d2 * d2);
   }

   public StrafePoint(double doubleValue, double doubleValue2, int intValue) {
      this.doubleValue = doubleValue;
      this.doubleValue2 = doubleValue2;
      this.intValue = intValue;
   }
}
