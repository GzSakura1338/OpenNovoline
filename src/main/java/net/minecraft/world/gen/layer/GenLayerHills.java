package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GenLayerHills extends GenLayer {
   private static final Logger logger = LogManager.getLogger();
   private final GenLayer riverLayer;

   @Override
   public int[] getInts(int n, int n2, int n3, int n4) {
      int[] nArray = this.parent.getInts(n - 1, n2 - 1, n3 + 2, n4 + 2);
      int[] nArray2 = this.riverLayer.getInts(n - 1, n2 - 1, n3 + 2, n4 + 2);
      int[] nArray3 = IntCache.getIntCache(n3 * n4);

      for (int i = 0; i < n4; i++) {
         for (int j = 0; j < n3; j++) {
            this.initChunkSeed(j + n, i + n2);
            int n5 = nArray[j + 1 + (i + 1) * (n3 + 2)];
            int n6 = nArray2[j + 1 + (i + 1) * (n3 + 2)];
            boolean flag = (n6 - 2) % 29 == 0;
            if (n5 > 255) {
               logger.debug("old! " + n5);
            }

            if (n5 != 0 && n6 >= 2 && (n6 - 2) % 29 == 1 && n5 < 128) {
               if (BiomeGenBase.getBiomeFromBiomeList(n5 + 128, null) != null) {
                  nArray3[j + i * n3] = n5 + 128;
               } else {
                  nArray3[j + i * n3] = n5;
               }
            } else if (this.nextInt(3) != 0 && !flag) {
               nArray3[j + i * n3] = n5;
            } else {
               int n7 = n5;
               if (n5 == BiomeGenBase.desert.biomeID) {
                  n7 = BiomeGenBase.desertHills.biomeID;
               } else if (n5 == BiomeGenBase.forest2.biomeID) {
                  n7 = BiomeGenBase.forestHills.biomeID;
               } else if (n5 == BiomeGenBase.birchForest.biomeID) {
                  n7 = BiomeGenBase.birchForestHills.biomeID;
               } else if (n5 == BiomeGenBase.roofedForest.biomeID) {
                  n7 = BiomeGenBase.plains.biomeID;
               } else if (n5 == BiomeGenBase.taiga.biomeID) {
                  n7 = BiomeGenBase.taigaHills.biomeID;
               } else if (n5 == BiomeGenBase.megaTaiga.biomeID) {
                  n7 = BiomeGenBase.megaTaigaHills.biomeID;
               } else if (n5 == BiomeGenBase.coldTaiga.biomeID) {
                  n7 = BiomeGenBase.coldTaigaHills.biomeID;
               } else if (n5 == BiomeGenBase.plains.biomeID) {
                  if (this.nextInt(3) == 0) {
                     n7 = BiomeGenBase.forestHills.biomeID;
                  } else {
                     n7 = BiomeGenBase.forest2.biomeID;
                  }
               } else if (n5 == BiomeGenBase.icePlains.biomeID) {
                  n7 = BiomeGenBase.iceMountains.biomeID;
               } else if (n5 == BiomeGenBase.jungle.biomeID) {
                  n7 = BiomeGenBase.jungleHills.biomeID;
               } else if (n5 == BiomeGenBase.ocean.biomeID) {
                  n7 = BiomeGenBase.deepOcean.biomeID;
               } else if (n5 == BiomeGenBase.extremeHills.biomeID) {
                  n7 = BiomeGenBase.extremeHillsPlus.biomeID;
               } else if (n5 == BiomeGenBase.savanna.biomeID) {
                  n7 = BiomeGenBase.savannaPlateau.biomeID;
               } else if (GenLayer.biomesEqualOrMesaPlateau(n5, BiomeGenBase.mesaPlateau_F.biomeID)) {
                  n7 = BiomeGenBase.mesa.biomeID;
               } else if (n5 == BiomeGenBase.deepOcean.biomeID && this.nextInt(3) == 0) {
                  int n8 = this.nextInt(2);
                  if (n8 == 0) {
                     n7 = BiomeGenBase.plains.biomeID;
                  } else {
                     n7 = BiomeGenBase.forest2.biomeID;
                  }
               }

               if (flag && n7 != n5) {
                  if (BiomeGenBase.getBiomeFromBiomeList(n7 + 128, null) != null) {
                     n7 += 128;
                  } else {
                     n7 = n5;
                  }
               }

               if (n7 == n5) {
                  nArray3[j + i * n3] = n5;
               } else {
                  int n9 = nArray[j + 1 + (i + 1 - 1) * (n3 + 2)];
                  int n10 = nArray[j + 1 + 1 + (i + 1) * (n3 + 2)];
                  int n11 = nArray[j + 1 - 1 + (i + 1) * (n3 + 2)];
                  int n12 = nArray[j + 1 + (i + 1 + 1) * (n3 + 2)];
                  int n13 = 0;
                  if (GenLayer.biomesEqualOrMesaPlateau(n9, n5)) {
                     n13++;
                  }

                  if (GenLayer.biomesEqualOrMesaPlateau(n10, n5)) {
                     n13++;
                  }

                  if (GenLayer.biomesEqualOrMesaPlateau(n11, n5)) {
                     n13++;
                  }

                  if (GenLayer.biomesEqualOrMesaPlateau(n12, n5)) {
                     n13++;
                  }

                  if (n13 >= 3) {
                     nArray3[j + i * n3] = n7;
                  } else {
                     nArray3[j + i * n3] = n5;
                  }
               }
            }
         }
      }

      return nArray3;
   }

   public GenLayerHills(long l, GenLayer parent, GenLayer riverLayer) {
      super(l);
      this.parent = parent;
      this.riverLayer = riverLayer;
   }
}
