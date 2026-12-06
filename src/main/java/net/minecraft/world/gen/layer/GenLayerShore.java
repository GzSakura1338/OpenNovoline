package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenJungle;
import net.minecraft.world.biome.BiomeGenMesa;

public class GenLayerShore extends GenLayer {
   @Override
   public int[] getInts(int n, int n2, int n3, int n4) {
      int[] nArray = this.parent.getInts(n - 1, n2 - 1, n3 + 2, n4 + 2);
      int[] nArray2 = IntCache.getIntCache(n3 * n4);

      for (int i = 0; i < n4; i++) {
         for (int j = 0; j < n3; j++) {
            this.initChunkSeed(j + n, i + n2);
            int n5 = nArray[j + 1 + (i + 1) * (n3 + 2)];
            BiomeGenBase biomeGenBase = BiomeGenBase.getBiomeFromBiomeList(n5, null);
            if (n5 == BiomeGenBase.mushroomIsland.biomeID) {
               int n6 = nArray[j + 1 + (i + 1 - 1) * (n3 + 2)];
               int n7 = nArray[j + 1 + 1 + (i + 1) * (n3 + 2)];
               int n8 = nArray[j + 1 - 1 + (i + 1) * (n3 + 2)];
               int n9 = nArray[j + 1 + (i + 1 + 1) * (n3 + 2)];
               if (n6 != BiomeGenBase.ocean.biomeID
                  && n7 != BiomeGenBase.ocean.biomeID
                  && n8 != BiomeGenBase.ocean.biomeID
                  && n9 != BiomeGenBase.ocean.biomeID) {
                  nArray2[j + i * n3] = n5;
               } else {
                  nArray2[j + i * n3] = BiomeGenBase.mushroomIslandShore.biomeID;
               }
            } else if (biomeGenBase != null && biomeGenBase.getBiomeClass() == BiomeGenJungle.class) {
               int n10 = nArray[j + 1 + (i + 1 - 1) * (n3 + 2)];
               int n11 = nArray[j + 1 + 1 + (i + 1) * (n3 + 2)];
               int n12 = nArray[j + 1 - 1 + (i + 1) * (n3 + 2)];
               int n13 = nArray[j + 1 + (i + 1 + 1) * (n3 + 2)];
               if (!this.isJungleCompatibleBiome(n10)
                  || !this.isJungleCompatibleBiome(n11)
                  || !this.isJungleCompatibleBiome(n12)
                  || !this.isJungleCompatibleBiome(n13)) {
                  nArray2[j + i * n3] = BiomeGenBase.jungleEdge.biomeID;
               } else if (!GenLayer.isBiomeOceanic(n10)
                  && !GenLayer.isBiomeOceanic(n11)
                  && !GenLayer.isBiomeOceanic(n12)
                  && !GenLayer.isBiomeOceanic(n13)) {
                  nArray2[j + i * n3] = n5;
               } else {
                  nArray2[j + i * n3] = BiomeGenBase.beach.biomeID;
               }
            } else if (n5 == BiomeGenBase.extremeHills.biomeID
               || n5 == BiomeGenBase.extremeHillsPlus.biomeID
               || n5 == BiomeGenBase.extremeHillsEdge.biomeID) {
               this.applyBeach(nArray, nArray2, j, i, n3, n5, BiomeGenBase.stoneBeach.biomeID);
            } else if (biomeGenBase != null && biomeGenBase.isSnowyBiome()) {
               this.applyBeach(nArray, nArray2, j, i, n3, n5, BiomeGenBase.coldBeach.biomeID);
            } else if (n5 == BiomeGenBase.mesa.biomeID || n5 == BiomeGenBase.mesaPlateau_F.biomeID) {
               int n14 = nArray[j + 1 + (i + 1 - 1) * (n3 + 2)];
               int n15 = nArray[j + 1 + 1 + (i + 1) * (n3 + 2)];
               int n16 = nArray[j + 1 - 1 + (i + 1) * (n3 + 2)];
               int n17 = nArray[j + 1 + (i + 1 + 1) * (n3 + 2)];
               if (GenLayer.isBiomeOceanic(n14) || GenLayer.isBiomeOceanic(n15) || GenLayer.isBiomeOceanic(n16) || GenLayer.isBiomeOceanic(n17)) {
                  nArray2[j + i * n3] = n5;
               } else if (this.isMesaBiome(n14) && this.isMesaBiome(n15) && this.isMesaBiome(n16) && this.isMesaBiome(n17)) {
                  nArray2[j + i * n3] = n5;
               } else {
                  nArray2[j + i * n3] = BiomeGenBase.desert.biomeID;
               }
            } else if (n5 != BiomeGenBase.ocean.biomeID
               && n5 != BiomeGenBase.deepOcean.biomeID
               && n5 != BiomeGenBase.river.biomeID
               && n5 != BiomeGenBase.swampland.biomeID) {
               int n18 = nArray[j + 1 + (i + 1 - 1) * (n3 + 2)];
               int n19 = nArray[j + 1 + 1 + (i + 1) * (n3 + 2)];
               int n20 = nArray[j + 1 - 1 + (i + 1) * (n3 + 2)];
               int n21 = nArray[j + 1 + (i + 1 + 1) * (n3 + 2)];
               if (!GenLayer.isBiomeOceanic(n18) && !GenLayer.isBiomeOceanic(n19) && !GenLayer.isBiomeOceanic(n20) && !GenLayer.isBiomeOceanic(n21)) {
                  nArray2[j + i * n3] = n5;
               } else {
                  nArray2[j + i * n3] = BiomeGenBase.beach.biomeID;
               }
            } else {
               nArray2[j + i * n3] = n5;
            }
         }
      }

      return nArray2;
   }

   private boolean isMesaBiome(int n) {
      return BiomeGenBase.getBiomeFromBiomeList(n, null) instanceof BiomeGenMesa;
   }

   private void applyBeach(int[] nArray, int[] nArray2, int n, int n2, int n3, int n4, int n5) {
      if (GenLayer.isBiomeOceanic(n4)) {
         nArray2[n + n2 * n3] = n4;
      } else {
         int n6 = nArray[n + 1 + (n2 + 1 - 1) * (n3 + 2)];
         int n7 = nArray[n + 1 + 1 + (n2 + 1) * (n3 + 2)];
         int n8 = nArray[n + 1 - 1 + (n2 + 1) * (n3 + 2)];
         int n9 = nArray[n + 1 + (n2 + 1 + 1) * (n3 + 2)];
         if (!GenLayer.isBiomeOceanic(n6) && !GenLayer.isBiomeOceanic(n7) && !GenLayer.isBiomeOceanic(n8) && !GenLayer.isBiomeOceanic(n9)) {
            nArray2[n + n2 * n3] = n4;
         } else {
            nArray2[n + n2 * n3] = n5;
         }
      }
   }

   private boolean isJungleCompatibleBiome(int n) {
      return BiomeGenBase.getBiomeFromBiomeList(n, null) != null && BiomeGenBase.getBiomeFromBiomeList(n, null).getBiomeClass() == BiomeGenJungle.class
         || n == BiomeGenBase.jungleEdge.biomeID
         || n == BiomeGenBase.jungle.biomeID
         || n == BiomeGenBase.jungleHills.biomeID
         || n == BiomeGenBase.forest2.biomeID
         || n == BiomeGenBase.taiga.biomeID
         || GenLayer.isBiomeOceanic(n);
   }

   public GenLayerShore(long l, GenLayer parent) {
      super(l);
      this.parent = parent;
   }
}
