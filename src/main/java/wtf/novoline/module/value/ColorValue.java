package wtf.novoline.module.value;

import java.awt.Color;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ColorValue extends IntegerValue {
   public float[] toHsb() {
      if (this.value == null) {
         return new float[]{0.0F, 0.0F, 0.0F};
      } else {
         float[] fArray = new float[3];
         int n = Math.max(this.value >>> 16 & 0xFF, this.value >>> 8 & 0xFF);
         if ((this.value & 0xFF) > n) {
            n = this.value & 0xFF;
         }

         int n2 = Math.min(this.value >>> 16 & 0xFF, this.value >>> 8 & 0xFF);
         if ((this.value & 0xFF) < n2) {
            n2 = this.value & 0xFF;
         }

         float f = n / 255.0F;
         float f2 = n != 0 ? (float)(n - n2) / n : 0.0F;
         float f3;
         if (f2 == 0.0F) {
            f3 = 0.0F;
         } else {
            float f4 = (float)(n - (this.value >>> 16 & 0xFF)) / (n - n2);
            float f5 = (float)(n - (this.value >>> 8 & 0xFF)) / (n - n2);
            float f6 = (float)(n - (this.value & 0xFF)) / (n - n2);
            f3 = ((this.value >>> 16 & 0xFF) == n ? f6 - f5 : ((this.value >>> 8 & 0xFF) == n ? 2.0F + f4 - f6 : 4.0F + f5 - f4)) / 6.0F;
            if (f3 < 0.0F) {
               f3++;
            }
         }

         fArray[0] = f3;
         fArray[1] = f2;
         fArray[2] = f;
         return fArray;
      }
   }

   @Nullable
   public Integer getArgb() {
      return this.value;
   }

   public ColorValue(@Nullable Integer typeT) {
      super(typeT);
   }

   public void setValue(@Nullable Integer integer) {
      this.setArgb(integer);
   }

   public Integer getValue() {
      return this.getArgb();
   }

   public int getRed() {
      return this.value != null ? this.value >>> 16 & 0xFF : 0;
   }

   @Nullable
   public Color getColor() {
      return this.value == null ? null : new Color(this.value, true);
   }

   @NotNull
   public static ColorValue createColorValue(@Nullable Integer integer) {
      return new ColorValue(integer);
   }

   public int getGreen() {
      return this.value != null ? this.value >>> 8 & 0xFF : 0;
   }

   public void setArgb(@Nullable Integer integer) {
      this.value = integer;
   }

   public int getAlpha() {
      return this.value != null ? this.value >>> 24 : 0;
   }

   public void setRgba(@Nullable Integer integer) {
      if (integer == null) {
         this.value = integer;
      } else {
         this.value = integer >>> 8 | (integer & 0xFF) << 24;
      }
   }

   public int getBlue() {
      return this.value != null ? this.value & 0xFF : 0;
   }
}
