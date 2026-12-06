package net.minecraft.world.gen;

import java.util.Random;

public class NoiseGeneratorPerlin extends NoiseGenerator {
   private int octaveCount;
   private NoiseGeneratorSimplex[] octaves;

   public double getValue(double d, double d2) {
      double d3 = 0.0;
      double d4 = 1.0;

      for (int i = 0; i < this.octaveCount; i++) {
         d3 += this.octaves[i].getValue(d * d4, d2 * d4) / d4;
         d4 /= 2.0;
      }

      return d3;
   }

   public NoiseGeneratorPerlin(Random random, int n) {
      this.octaveCount = n;
      this.octaves = new NoiseGeneratorSimplex[n];

      for (int i = 0; i < n; i++) {
         this.octaves[i] = new NoiseGeneratorSimplex(random);
      }
   }

   public double[] populateNoise(double[] dArray, double d, double d2, int n, int n2, double d3, double d4, double d5, double d6) {
      if (dArray != null && dArray.length >= n * n2) {
         for (int i = 0; i < dArray.length; i++) {
            dArray[i] = 0.0;
         }
      } else {
         dArray = new double[n * n2];
      }

      double d7 = 1.0;
      double d8 = 1.0;

      for (int j = 0; j < this.octaveCount; j++) {
         this.octaves[j].addTo(dArray, d, d2, n, n2, d3 * d8 * d7, d4 * d8 * d7, 0.55 / d7);
         d8 *= d5;
         d7 *= d6;
      }

      return dArray;
   }

   public double[] populateNoise(double[] dArray, double d, double d2, int n, int n2, double d3, double d4, double d5) {
      return this.populateNoise(dArray, d, d2, n, n2, d3, d4, d5, 0.5);
   }
}
