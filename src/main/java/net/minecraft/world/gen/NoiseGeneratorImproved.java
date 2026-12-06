package net.minecraft.world.gen;

import java.util.Random;

public class NoiseGeneratorImproved extends NoiseGenerator {
   private static final double[] GRADIENT_X = new double[]{1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, -1.0, 0.0};
   private static final double[] GRADIENT_Y = new double[]{1.0, 1.0, -1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0};
   private static final double[] GRADIENT_Z = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 1.0, -1.0, -1.0, 1.0, 1.0, -1.0, -1.0, 0.0, 1.0, 0.0, -1.0};
   private static final double[] GRADIENT_2D_X = new double[]{1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, -1.0, 0.0};
   private static final double[] GRADIENT_2D_Z = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 1.0, -1.0, -1.0, 1.0, 1.0, -1.0, -1.0, 0.0, 1.0, 0.0, -1.0};
   private int[] permutations = new int[512];
   public double yCoord;
   public double zCoord;
   public double xCoord;

   public final double lerp(double d, double d2, double d3) {
      return d2 + d * (d3 - d2);
   }

   public void populateNoiseArray(
      double[] dArray, double d, double d2, double d3, int n, int n2, int n3, double d4, double d5, double d6, double d7
   ) {
      if (n2 == 1) {
         int n4 = 0;
         double d8 = 1.0 / d7;

         for (int i = 0; i < n; i++) {
            double d9 = d + i * d4 + this.xCoord;
            int n5 = (int)d9;
            if (d9 < n5) {
               n5--;
            }

            int n6 = n5 & 0xFF;
            d9 -= n5;
            double d10 = d9 * d9 * d9 * (d9 * (d9 * 6.0 - 15.0) + 10.0);

            for (int j = 0; j < n3; j++) {
               double d11 = d3 + j * d6 + this.zCoord;
               int n7 = (int)d11;
               if (d11 < n7) {
                  n7--;
               }

               int n8 = n7 & 0xFF;
               d11 -= n7;
               double d12 = d11 * d11 * d11 * (d11 * (d11 * 6.0 - 15.0) + 10.0);
               int n9 = this.permutations[n6] + 0;
               int n10 = this.permutations[n9] + n8;
               int n11 = this.permutations[n6 + 1] + 0;
               int n12 = this.permutations[n11] + n8;
               double d13 = this.lerp(
                  d10, this.grad2d(this.permutations[n10], d9, d11), this.grad(this.permutations[n12], d9 - 1.0, 0.0, d11)
               );
               double d14 = this.lerp(
                  d10,
                  this.grad(this.permutations[n10 + 1], d9, 0.0, d11 - 1.0),
                  this.grad(this.permutations[n12 + 1], d9 - 1.0, 0.0, d11 - 1.0)
               );
               double d15 = this.lerp(d12, d13, d14);
               int n13 = n4++;
               dArray[n13] += d15 * d8;
            }
         }
      } else {
         int n14 = 0;
         double d16 = 1.0 / d7;
         int n15 = -1;
         double d17 = 0.0;
         double d18 = 0.0;
         double d19 = 0.0;
         double d20 = 0.0;

         for (int k = 0; k < n; k++) {
            double d21 = d + k * d4 + this.xCoord;
            int n16 = (int)d21;
            if (d21 < n16) {
               n16--;
            }

            int n17 = n16 & 0xFF;
            d21 -= n16;
            double d22 = d21 * d21 * d21 * (d21 * (d21 * 6.0 - 15.0) + 10.0);

            for (int l = 0; l < n3; l++) {
               double d23 = d3 + l * d6 + this.zCoord;
               int n18 = (int)d23;
               if (d23 < n18) {
                  n18--;
               }

               int n19 = n18 & 0xFF;
               d23 -= n18;
               double d24 = d23 * d23 * d23 * (d23 * (d23 * 6.0 - 15.0) + 10.0);

               for (int m = 0; m < n2; m++) {
                  double d25 = d2 + m * d5 + this.yCoord;
                  int n20 = (int)d25;
                  if (d25 < n20) {
                     n20--;
                  }

                  int n21 = n20 & 0xFF;
                  d25 -= n20;
                  double d26 = d25 * d25 * d25 * (d25 * (d25 * 6.0 - 15.0) + 10.0);
                  if (m == 0 || n21 != n15) {
                     n15 = n21;
                     int n22 = this.permutations[n17] + n21;
                     int n23 = this.permutations[n22] + n19;
                     int n24 = this.permutations[n22 + 1] + n19;
                     int n25 = this.permutations[n17 + 1] + n21;
                     int n26 = this.permutations[n25] + n19;
                     int n27 = this.permutations[n25 + 1] + n19;
                     d17 = this.lerp(
                        d22, this.grad(this.permutations[n23], d21, d25, d23), this.grad(this.permutations[n26], d21 - 1.0, d25, d23)
                     );
                     d18 = this.lerp(
                        d22,
                        this.grad(this.permutations[n24], d21, d25 - 1.0, d23),
                        this.grad(this.permutations[n27], d21 - 1.0, d25 - 1.0, d23)
                     );
                     d19 = this.lerp(
                        d22,
                        this.grad(this.permutations[n23 + 1], d21, d25, d23 - 1.0),
                        this.grad(this.permutations[n26 + 1], d21 - 1.0, d25, d23 - 1.0)
                     );
                     d20 = this.lerp(
                        d22,
                        this.grad(this.permutations[n24 + 1], d21, d25 - 1.0, d23 - 1.0),
                        this.grad(this.permutations[n27 + 1], d21 - 1.0, d25 - 1.0, d23 - 1.0)
                     );
                  }

                  double d27 = this.lerp(d26, d17, d18);
                  double d28 = this.lerp(d26, d19, d20);
                  double d29 = this.lerp(d24, d27, d28);
                  int n28 = n14++;
                  dArray[n28] += d29 * d16;
               }
            }
         }
      }
   }

   public final double grad2d(int n, double d, double d2) {
      int n2 = n & 15;
      return GRADIENT_2D_X[n2] * d + GRADIENT_2D_Z[n2] * d2;
   }

   public final double grad(int n, double d, double d2, double d3) {
      int n2 = n & 15;
      return GRADIENT_X[n2] * d + GRADIENT_Y[n2] * d2 + GRADIENT_Z[n2] * d3;
   }

   public NoiseGeneratorImproved(Random random) {
      this.xCoord = random.nextDouble() * 256.0;
      this.yCoord = random.nextDouble() * 256.0;
      this.zCoord = random.nextDouble() * 256.0;
      int n = 0;

      while (n < 256) {
         this.permutations[n] = n++;
      }

      for (int i = 0; i < 256; i++) {
         int n2 = random.nextInt(256 - i) + i;
         int n3 = this.permutations[i];
         this.permutations[i] = this.permutations[n2];
         this.permutations[n2] = n3;
         this.permutations[i + 256] = this.permutations[i];
      }
   }

   public NoiseGeneratorImproved() {
      this(new Random());
   }
}
