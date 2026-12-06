package wtf.novoline.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import wtf.novoline.module.value.IntegerValue;

public class RotationSmoother {
   private float current;
   private float floatValue2;
   private Minecraft minecraft = Minecraft.getMinecraft();

   public float approach(float f, IntegerValue integerValue) {
      f = MathHelper.wrapAngleTo180_float(f);
      float f2 = this.current;
      int n = 0;
      int n2 = 80;
      int n3 = 0;
      if (!(RotationUtils.getAngleDifference(this.current, f) <= integerValue.getValue().intValue()) && !integerValue.getValue().equals(integerValue.getMax())) {
         while (f2 != f) {
            f2 += Math.min(integerValue.getValue().intValue(), RotationUtils.getAngleDifference(f2, f));
            f2 = MathHelper.wrapAngleTo180_float(f2);
            n3++;
         }

         for (f2 = this.current; f2 != f; n++) {
            f2 -= Math.min(integerValue.getValue().intValue(), RotationUtils.getAngleDifference(f2, f));
            f2 = MathHelper.wrapAngleTo180_float(f2);
         }

         if (n <= n3) {
            this.current = (float)(this.current - (Math.min(integerValue.getValue().intValue(), RotationUtils.getAngleDifference(this.current, f)) - Math.random()));
         } else {
            this.current = (float)(this.current + (Math.min(integerValue.getValue().intValue(), RotationUtils.getAngleDifference(this.current, f)) - Math.random()));
         }

         return this.current;
      } else {
         return this.current = f;
      }
   }

   public RotationSmoother(float current) {
      this.current = current;
   }

   public RotationSmoother() {
   }

   public float approach(float f, float f2) {
      f = MathHelper.wrapAngleTo180_float(f);
      float f3 = this.current;
      int n = 80;
      int n2 = 0;
      int n3 = 0;
      if (RotationUtils.getAngleDifference(this.current, f) <= f2) {
         return this.current = f;
      } else {
         while (f3 != f) {
            f3 += Math.min(f2, RotationUtils.getAngleDifference(f3, f));
            f3 = MathHelper.wrapAngleTo180_float(f3);
            n3++;
         }

         for (f3 = this.current; f3 != f; n2++) {
            f3 -= Math.min(f2, RotationUtils.getAngleDifference(f3, f));
            f3 = MathHelper.wrapAngleTo180_float(f3);
         }

         if (n2 <= n3) {
            this.current = (float)(this.current - (Math.min(f2, RotationUtils.getAngleDifference(this.current, f)) - Math.random()));
         } else {
            this.current = (float)(this.current + (Math.min(f2, RotationUtils.getAngleDifference(this.current, f)) - Math.random()));
         }

         return this.current;
      }
   }
}
