package net.minecraft.util;

import wtf.novoline.utils.Vec3d;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class MathHelper {
   public static final float SQRT_2 = (float)Math.sqrt(2.0F);
   private static final float[] SIN_TABLE_FAST = new float[4096];
   public static boolean fastMath = false;
   private static final float[] SIN_TABLE = new float[65536];
   private static final int[] multiplyDeBruijnBitPosition;
   private static final double FRAC_BIAS;
   private static final double[] ASINE_TAB;
   private static final double[] COS_TAB;
   public static final float CONSTANT_6_2831855 = (float) (Math.PI * 2);
   private static final float CONSTANT_6_28318552 = (float) (Math.PI * 2);
   private static final float CONSTANT_11_377778 = 11.377778F;
   public static final float CONSTANT_1_5707964 = (float) (Math.PI / 2);
   private static final int SIN_COUNT = 4096;
   private static final int SIN_BITS = 12;
   private static final int SIN_MASK = 4095;
   public static final float CONSTANT_3_1415927 = (float) Math.PI;
   private static final float CONSTANT_360_0 = 360.0F;
   private static final float CONSTANT_651_8986 = 651.8986F;
   public static final float CONSTANT_0_017453292 = (float) (Math.PI / 180.0);

   public static float calculateAmount(double d) {
      return fastMath ? SIN_TABLE_FAST[(int)(d * 651.8986F) & 4095] : SIN_TABLE[(int)(d * 10430.378F) & 65535];
   }

   public static long getCoordinateRandom(int n, int n2, int n3) {
      long l = n * 3129871L ^ n3 * 116129781L ^ n2;
      return l * l * 42317861L + l * 11L;
   }

   public static double clamp_double(double d, double d2, double d3) {
      return d < d2 ? d2 : Math.min(d, d3);
   }

   public static long getPositionRandom(Vec3i vec3i) {
      return getCoordinateRandom(vec3i.getX(), vec3i.getY(), vec3i.getZ());
   }

   public static double calculateAmount(double d, double d2, boolean flag) {
      double d3 = 1.0 / d2;
      return (flag ? Math.floor(d * d3) : Math.ceil(d * d3)) / d3;
   }

   public static int rgb(int n, int n2, int n3) {
      int n4 = (n << 8) + n2;
      return (n4 << 8) + n3;
   }

   public static double getRandomDoubleInRange(Random random, double d, double d2) {
      return d >= d2 ? d : random.nextDouble() * (d2 - d) + d;
   }

   public static boolean epsilonEquals(float f, float f2) {
      return abs(f2 - f) < 1.0E-5F;
   }

   public static double inverseLerp(double d, double d2, double d3) {
      return (d - d2) / (d3 - d2);
   }

   public static int parseIntWithDefaultAndMax(String string, int n, int n2) {
      return Math.max(n2, parseIntWithDefault(string, n));
   }

   public static float cos(float f) {
      return fastMath ? SIN_TABLE_FAST[(int)((f + (float) (Math.PI / 2)) * 651.8986F) & 4095] : SIN_TABLE[(int)(f * 10430.378F + 16384.0F) & 65535];
   }

   public static double wrapAngleTo180_double(double d) {
      d %= 360.0;
      if (d >= 180.0) {
         d -= 360.0;
      }

      if (d < -180.0) {
         d += 360.0;
      }

      return d;
   }

   public static int ceiling_float_int(float f) {
      int n = (int)f;
      return f > n ? n + 1 : n;
   }

   public static double fastInvSqrt(double d) {
      double d2 = 0.5 * d;
      long l = Double.doubleToRawLongBits(d);
      l = 6910469410427058090L - (l >> 1);
      d = Double.longBitsToDouble(l);
      return d * (1.5 - d2 * d * d);
   }

   private static boolean isPowerOfTwo(int n) {
      return n != 0 && (n & n - 1) == 0;
   }

   public static double calculateAmount2(double d, int n) {
      d %= n;
      if (d >= n / 2) {
         d -= n;
      }

      if (d < -(n / 2)) {
         d += n;
      }

      return d;
   }

   public static float calculateAmount(float f, float f2, float f3, float f4) {
      float f5 = 100.0F / f;
      float f6 = f2 * f5;
      float f7 = Math.abs(f3 - f4);
      float f8 = f7 / 100.0F;
      return f3 - f6 * f8;
   }

   public static long floor_double_long(double d) {
      long l = (long)d;
      return d < l ? l - 1L : l;
   }

   public static int hsvToRGB(float f, float f2, float f3) {
      int n = (int)(f * 6.0F) % 6;
      float f4 = f * 6.0F - n;
      float f5 = f3 * (1.0F - f2);
      float f6 = f3 * (1.0F - f4 * f2);
      float f7 = f3 * (1.0F - (1.0F - f4) * f2);
      float f8;
      float f9;
      float f10;
      switch (n) {
         case 0:
            f8 = f3;
            f9 = f7;
            f10 = f5;
            break;
         case 1:
            f8 = f6;
            f9 = f3;
            f10 = f5;
            break;
         case 2:
            f8 = f5;
            f9 = f3;
            f10 = f7;
            break;
         case 3:
            f8 = f5;
            f9 = f6;
            f10 = f3;
            break;
         case 4:
            f8 = f7;
            f9 = f5;
            f10 = f3;
            break;
         case 5:
            f8 = f3;
            f9 = f5;
            f10 = f6;
            break;
         default:
            throw new RuntimeException("Something went wrong when converting from HSV to RGB. Input was " + f + ", " + f2 + ", " + f3);
      }

      int n2 = clamp_int((int)(f8 * 255.0F), 0, 255);
      int n3 = clamp_int((int)(f9 * 255.0F), 0, 255);
      int n4 = clamp_int((int)(f10 * 255.0F), 0, 255);
      return n2 << 16 | n3 << 8 | n4;
   }

   public static int abs_int(int n) {
      return n >= 0 ? n : -n;
   }

   public static int getRandomIntegerInRange(Random random, int n, int n2) {
      return n >= n2 ? n : random.nextInt(n2 - n + 1) + n;
   }

   public static int calculateNumber(int n, int n2) {
      return Math.round(n2 + (float)Math.random() * (n - n2));
   }

   public static int calculateLogBaseTwo(int n) {
      return calculateLogBaseTwoDeBruijn(n) - (isPowerOfTwo(n) ? 0 : 1);
   }

   public static int parseIntWithDefault(String string, int n) {
      try {
         return Integer.parseInt(string);
      } catch (Throwable throwable) {
         return n;
      }
   }

   public static int multiplyColor(int n, int n2) {
      int n3 = (n & 0xFF0000) >> 16;
      int n4 = (n2 & 0xFF0000) >> 16;
      int n5 = (n & 0xFF00) >> 8;
      int n6 = (n2 & 0xFF00) >> 8;
      int n7 = n & 0xFF;
      int n8 = n2 & 0xFF;
      int n9 = (int)((float)n3 * n4 / 255.0F);
      int n10 = (int)((float)n5 * n6 / 255.0F);
      int n11 = (int)((float)n7 * n8 / 255.0F);
      return n & 0xFF000000 | n9 << 16 | n10 << 8 | n11;
   }

   public static float randomFloatClamp(Random random, float f, float f2) {
      return f >= f2 ? f : random.nextFloat() * (f2 - f) + f;
   }

   static {
      for (int i = 0; i < 65536; i++) {
         SIN_TABLE[i] = (float)Math.sin(i * Math.PI * 2.0 / 65536.0);
      }

      for (int j = 0; j < 4096; j++) {
         SIN_TABLE_FAST[j] = (float)Math.sin((j + 0.5F) / 4096.0F * (float) (Math.PI * 2));
      }

      for (int k = 0; k < 360; k += 90) {
         SIN_TABLE_FAST[(int)(k * 11.377778F) & 4095] = (float)Math.sin(k * (float) (Math.PI / 180.0));
      }

      multiplyDeBruijnBitPosition = new int[]{
         0, 1, 28, 2, 29, 14, 24, 3, 30, 22, 20, 15, 25, 17, 4, 8, 31, 27, 13, 23, 21, 19, 16, 7, 26, 12, 18, 6, 11, 5, 10, 9
      };
      FRAC_BIAS = Double.longBitsToDouble(4805340802404319232L);
      ASINE_TAB = new double[257];
      COS_TAB = new double[257];

      for (int l = 0; l < 257; l++) {
         double d = l / 256.0;
         double d2 = Math.asin(d);
         COS_TAB[l] = Math.cos(d2);
         ASINE_TAB[l] = d2;
      }
   }

   public static int normalizeAngle(int n, int n2) {
      return (n % n2 + n2) % n2;
   }

   private static int calculateLogBaseTwoDeBruijn(int n) {
      n = isPowerOfTwo(n) ? n : roundUpToPowerOfTwo(n);
      return multiplyDeBruijnBitPosition[(int)(n * 125613361L >> 27) & 31];
   }

   public static int bucketInt(int n, int n2) {
      return n < 0 ? -((-n - 1) / n2) - 1 : n / n2;
   }

   public static int rgb(float f, float f2, float f3) {
      return rgb(floor_float(f * 255.0F), floor_float(f2 * 255.0F), floor_float(f3 * 255.0F));
   }

   public static float clamp_float(float f, float f2, float f3) {
      return f < f2 ? f2 : Math.min(f, f3);
   }

   public static double calculateAmount(int n, int n2) {
      return ThreadLocalRandom.current().nextInt(n, n2);
   }

   public static double calculateAmount3(double d, int n) {
      if (n < 0) {
         throw new IllegalArgumentException();
      } else {
         BigDecimal bigDecimal = new BigDecimal(d);
         bigDecimal = bigDecimal.setScale(n, RoundingMode.HALF_UP);
         return bigDecimal.doubleValue();
      }
   }

   public static double parseDoubleWithDefault(String string, double d) {
      try {
         return Double.parseDouble(string);
      } catch (Throwable throwable) {
         return d;
      }
   }

   public static float abs(float f) {
      return f >= 0.0F ? f : -f;
   }

   public static double calculateAmount(double d, int n) {
      return calculateAmount3(d % 1.0, n);
   }

   public static int floor_float(float f) {
      int n = (int)f;
      return f < n ? n - 1 : n;
   }

   public static float wrapAngleTo180_float(float f) {
      f %= 360.0F;
      if (f >= 180.0F) {
         f -= 360.0F;
      }

      if (f < -180.0F) {
         f += 360.0F;
      }

      return f;
   }

   public static double calculateAmount(double d, double d2) {
      Random random = new Random();
      double d3 = d2 - d;
      double d4 = random.nextDouble() * d3;
      if (d4 > d2) {
         d4 = d2;
      }

      double d5 = d4 + d;
      if (d5 > d2) {
         d5 = d2;
      }

      return d5;
   }

   public static double atan2(double d, double d2) {
      double d3 = d2 * d2 + d * d;
      if (Double.isNaN(d3)) {
         return Double.NaN;
      } else {
         boolean flag = d < 0.0;
         if (flag) {
            d = -d;
         }

         boolean flag2 = d2 < 0.0;
         if (flag2) {
            d2 = -d2;
         }

         boolean flag3 = d > d2;
         if (flag3) {
            double d4 = d2;
            d2 = d;
            d = d4;
         }

         double d5 = fastInvSqrt(d3);
         d2 *= d5;
         d *= d5;
         double d6 = FRAC_BIAS + d;
         int n = (int)Double.doubleToRawLongBits(d6);
         double d7 = ASINE_TAB[n];
         double d8 = COS_TAB[n];
         double d9 = d6 - FRAC_BIAS;
         double d10 = d * d8 - d2 * d9;
         double d11 = (6.0 + d10 * d10) * d10 * 0.16666666666666666;
         double d12 = d7 + d11;
         if (flag3) {
            d12 = (Math.PI / 2) - d12;
         }

         if (flag2) {
            d12 = Math.PI - d12;
         }

         if (flag) {
            d12 = -d12;
         }

         return d12;
      }
   }

   public static double average(long[] lArray) {
      long l = 0L;

      for (long l2 : lArray) {
         l += l2;
      }

      return (double)l / lArray.length;
   }

   public static double denormalizeClamp(double d, double d2, double d3) {
      return d3 < 0.0 ? d : (d3 > 1.0 ? d2 : d + (d2 - d) * d3);
   }

   public static int roundUpToPowerOfTwo(int n) {
      int n2 = n - 1;
      n2 |= n2 >> 1;
      n2 |= n2 >> 2;
      n2 |= n2 >> 4;
      n2 |= n2 >> 8;
      n2 |= n2 >> 16;
      return n2 + 1;
   }

   public static float calculateAmount2(double d) {
      return fastMath ? SIN_TABLE_FAST[(int)((d + (float) (Math.PI / 2)) * 651.8986F) & 4095] : SIN_TABLE[(int)(d * 10430.378F + 16384.0) & 65535];
   }

   public static int roundUp(int n, int n2) {
      if (n2 == 0) {
         return 0;
      } else if (n == 0) {
         return n2;
      } else {
         if (n < 0) {
            n2 *= -1;
         }

         int n3 = n % n2;
         return n3 == 0 ? n : n + n2 - n3;
      }
   }

   public static int clamp_int(int n, int n2, int n3) {
      return n < n2 ? n2 : Math.min(n, n3);
   }

   public static int ceiling_double_int(double d) {
      int n = (int)d;
      return d > n ? n + 1 : n;
   }

   public static double abs_max(double d, double d2) {
      if (d < 0.0) {
         d = -d;
      }

      if (d2 < 0.0) {
         d2 = -d2;
      }

      return Math.max(d, d2);
   }

   public static UUID getRandomUuid(Random random) {
      long l = random.nextLong() & -61441L | 16384L;
      long l2 = random.nextLong() & 4611686018427387903L | Long.MIN_VALUE;
      return new UUID(l, l2);
   }

   public static int absFloor(double d) {
      return (int)(d >= 0.0 ? d : -d + 1.0);
   }

   public static float clamp(float f, float f2) {
      return f + new Random().nextFloat() * (f2 - f);
   }

   public static double frac(double d) {
      return d - Math.floor(d);
   }

   public static double parseDoubleWithDefaultAndMax(String string, double d, double d2) {
      return Math.max(d2, parseDoubleWithDefault(string, d));
   }

   public static double clamp(double d, double d2) {
      double d3 = 1.0 / d2;
      return Math.round(d * d3) / d3;
   }

   public static int floor_double(double d) {
      int n = (int)d;
      return d < n ? n - 1 : n;
   }

   public static float sin(float f) {
      return fastMath ? SIN_TABLE_FAST[(int)(f * 651.8986F) & 4095] : SIN_TABLE[(int)(f * 10430.378F) & 65535];
   }

   public static Vec3d createVec3d(BlockPos blockPos, EnumFacing enumFacing) {
      Vec3d vec3d = new Vec3d(blockPos);
      double d = ThreadLocalRandom.current().nextDouble();
      if (enumFacing == EnumFacing.NORTH) {
         vec3d.doubleValue += d;
      } else if (enumFacing == EnumFacing.SOUTH) {
         vec3d.doubleValue += d;
         vec3d.doubleValue2++;
      } else if (enumFacing == EnumFacing.WEST) {
         vec3d.doubleValue2 += d;
      } else if (enumFacing == EnumFacing.EAST) {
         vec3d.doubleValue2 += d;
         vec3d.doubleValue++;
      }

      if (enumFacing == EnumFacing.UP) {
         vec3d.doubleValue += d;
         vec3d.doubleValue2 += d;
         vec3d.doubleValue3++;
      } else {
         vec3d.doubleValue3 += d;
      }

      return vec3d;
   }
}
