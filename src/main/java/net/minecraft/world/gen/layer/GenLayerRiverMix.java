package net.minecraft.world.gen.layer;

import net.minecraft.world.biome.BiomeGenBase;

public class GenLayerRiverMix extends GenLayer {
   private GenLayer biomePatternGeneratorChain;
   private GenLayer riverPatternGeneratorChain;

   @Override
   public int[] getInts(int n, int n2, int n3, int n4) {
      int[] nArray = this.biomePatternGeneratorChain.getInts(n, n2, n3, n4);
      int[] nArray2 = this.riverPatternGeneratorChain.getInts(n, n2, n3, n4);
      int[] nArray3 = IntCache.getIntCache(n3 * n4);

      for (int i = 0; i < n3 * n4; i++) {
         if (nArray[i] == BiomeGenBase.ocean.biomeID || nArray[i] == BiomeGenBase.deepOcean.biomeID) {
            nArray3[i] = nArray[i];
         } else if (nArray2[i] == BiomeGenBase.river.biomeID) {
            if (nArray[i] == BiomeGenBase.icePlains.biomeID) {
               nArray3[i] = BiomeGenBase.frozenRiver.biomeID;
            } else if (nArray[i] != BiomeGenBase.mushroomIsland.biomeID && nArray[i] != BiomeGenBase.mushroomIslandShore.biomeID) {
               nArray3[i] = nArray2[i] & 0xFF;
            } else {
               nArray3[i] = BiomeGenBase.mushroomIslandShore.biomeID;
            }
         } else {
            nArray3[i] = nArray[i];
         }
      }

      return nArray3;
   }

   public GenLayerRiverMix(long l, GenLayer biomePatternGeneratorChain, GenLayer riverPatternGeneratorChain) {
      super(l);
      this.biomePatternGeneratorChain = biomePatternGeneratorChain;
      this.riverPatternGeneratorChain = riverPatternGeneratorChain;
   }

   @Override
   public void initWorldGenSeed(long l) {
      this.biomePatternGeneratorChain.initWorldGenSeed(l);
      this.riverPatternGeneratorChain.initWorldGenSeed(l);
      super.initWorldGenSeed(l);
   }
}
