package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;

public class GenLayerBiomeEdge extends GenLayer {
   private boolean replaceBiomeEdge(int[] nArray, int[] nArray2, int n, int n2, int n3, int n4, int n5, int n6) {
      if (n4 != n5) {
         return false;
      } else {
         int n7 = nArray[n + 1 + (n2 + 1 - 1) * (n3 + 2)];
         int n8 = nArray[n + 1 + 1 + (n2 + 1) * (n3 + 2)];
         int n9 = nArray[n + 1 - 1 + (n2 + 1) * (n3 + 2)];
         int n10 = nArray[n + 1 + (n2 + 1 + 1) * (n3 + 2)];
         if (GenLayer.biomesEqualOrMesaPlateau(n7, n5)
            && GenLayer.biomesEqualOrMesaPlateau(n8, n5)
            && GenLayer.biomesEqualOrMesaPlateau(n9, n5)
            && GenLayer.biomesEqualOrMesaPlateau(n10, n5)) {
            nArray2[n + n2 * n3] = n4;
         } else {
            nArray2[n + n2 * n3] = n6;
         }

         return true;
      }
   }

   private boolean canBiomesBeNeighbors(int n, int n2) {
      if (GenLayer.biomesEqualOrMesaPlateau(n, n2)) {
         return true;
      } else {
         BiomeGenBase biomeGenBase = BiomeGenBase.getBiomeFromBiomeList(n, null);
         BiomeGenBase biomeGenBase2 = BiomeGenBase.getBiomeFromBiomeList(n2, null);
         if (biomeGenBase != null && biomeGenBase2 != null) {
            BiomeGenBase.TempCategory tempCategory = biomeGenBase.getTempCategory();
            BiomeGenBase.TempCategory tempCategory2 = biomeGenBase2.getTempCategory();
            return tempCategory == tempCategory2 || tempCategory == BiomeGenBase.TempCategory.MEDIUM || tempCategory2 == BiomeGenBase.TempCategory.MEDIUM;
         } else {
            return false;
         }
      }
   }

   private boolean replaceBiomeEdgeIfNecessary(int[] nArray, int[] nArray2, int n, int n2, int n3, int n4, int n5, int n6) {
      if (!GenLayer.biomesEqualOrMesaPlateau(n4, n5)) {
         return false;
      } else {
         int n7 = nArray[n + 1 + (n2 + 1 - 1) * (n3 + 2)];
         int n8 = nArray[n + 1 + 1 + (n2 + 1) * (n3 + 2)];
         int n9 = nArray[n + 1 - 1 + (n2 + 1) * (n3 + 2)];
         int n10 = nArray[n + 1 + (n2 + 1 + 1) * (n3 + 2)];
         if (this.canBiomesBeNeighbors(n7, n5)
            && this.canBiomesBeNeighbors(n8, n5)
            && this.canBiomesBeNeighbors(n9, n5)
            && this.canBiomesBeNeighbors(n10, n5)) {
            nArray2[n + n2 * n3] = n4;
         } else {
            nArray2[n + n2 * n3] = n6;
         }

         return true;
      }
   }

   @Override
   public int[] getInts(int n, int n2, int n3, int n4) {
      int[] nArray = this.parent.getInts(n - 1, n2 - 1, n3 + 2, n4 + 2);
      int[] nArray2 = IntCache.getIntCache(n3 * n4);

      for (int i = 0; i < n4; i++) {
         for (int j = 0; j < n3; j++) {
            this.initChunkSeed(j + n, i + n2);
            int n5 = nArray[j + 1 + (i + 1) * (n3 + 2)];
            if (!this.replaceBiomeEdgeIfNecessary(nArray, nArray2, j, i, n3, n5, BiomeGenBase.extremeHills.biomeID, BiomeGenBase.extremeHillsEdge.biomeID)
               && !this.replaceBiomeEdge(nArray, nArray2, j, i, n3, n5, BiomeGenBase.mesaPlateau_F.biomeID, BiomeGenBase.mesa.biomeID)
               && !this.replaceBiomeEdge(nArray, nArray2, j, i, n3, n5, BiomeGenBase.mesaPlateau.biomeID, BiomeGenBase.mesa.biomeID)
               && !this.replaceBiomeEdge(nArray, nArray2, j, i, n3, n5, BiomeGenBase.megaTaiga.biomeID, BiomeGenBase.taiga.biomeID)) {
               if (n5 == BiomeGenBase.desert.biomeID) {
                  int n6 = nArray[j + 1 + (i + 1 - 1) * (n3 + 2)];
                  int n7 = nArray[j + 1 + 1 + (i + 1) * (n3 + 2)];
                  int n8 = nArray[j + 1 - 1 + (i + 1) * (n3 + 2)];
                  int n9 = nArray[j + 1 + (i + 1 + 1) * (n3 + 2)];
                  if (n6 != BiomeGenBase.icePlains.biomeID
                     && n7 != BiomeGenBase.icePlains.biomeID
                     && n8 != BiomeGenBase.icePlains.biomeID
                     && n9 != BiomeGenBase.icePlains.biomeID) {
                     nArray2[j + i * n3] = n5;
                  } else {
                     nArray2[j + i * n3] = BiomeGenBase.extremeHillsPlus.biomeID;
                  }
               } else if (n5 == BiomeGenBase.swampland.biomeID) {
                  int n10 = nArray[j + 1 + (i + 1 - 1) * (n3 + 2)];
                  int n11 = nArray[j + 1 + 1 + (i + 1) * (n3 + 2)];
                  int n12 = nArray[j + 1 - 1 + (i + 1) * (n3 + 2)];
                  int n13 = nArray[j + 1 + (i + 1 + 1) * (n3 + 2)];
                  if (n10 == BiomeGenBase.desert.biomeID
                     || n11 == BiomeGenBase.desert.biomeID
                     || n12 == BiomeGenBase.desert.biomeID
                     || n13 == BiomeGenBase.desert.biomeID
                     || n10 == BiomeGenBase.coldTaiga.biomeID
                     || n11 == BiomeGenBase.coldTaiga.biomeID
                     || n12 == BiomeGenBase.coldTaiga.biomeID
                     || n13 == BiomeGenBase.coldTaiga.biomeID
                     || n10 == BiomeGenBase.icePlains.biomeID
                     || n11 == BiomeGenBase.icePlains.biomeID
                     || n12 == BiomeGenBase.icePlains.biomeID
                     || n13 == BiomeGenBase.icePlains.biomeID) {
                     nArray2[j + i * n3] = BiomeGenBase.plains.biomeID;
                  } else if (n10 != BiomeGenBase.jungle.biomeID
                     && n13 != BiomeGenBase.jungle.biomeID
                     && n11 != BiomeGenBase.jungle.biomeID
                     && n12 != BiomeGenBase.jungle.biomeID) {
                     nArray2[j + i * n3] = n5;
                  } else {
                     nArray2[j + i * n3] = BiomeGenBase.jungleEdge.biomeID;
                  }
               } else {
                  nArray2[j + i * n3] = n5;
               }
            }
         }
      }

      return nArray2;
   }

   public GenLayerBiomeEdge(long l, GenLayer parent) {
      super(l);
      this.parent = parent;
   }
}
