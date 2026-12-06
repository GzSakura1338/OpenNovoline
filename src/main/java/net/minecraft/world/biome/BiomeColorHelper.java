package net.minecraft.world.biome;

import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;

public class BiomeColorHelper {
   private static final BiomeColorHelper.ColorResolver GRASS_COLOR = new BiomeColorHelper.ColorResolver() {
      @Override
      public int getColorAtPos(BiomeGenBase biomeGenBase, BlockPos blockPos) {
         return biomeGenBase.getGrassColorAtPos(blockPos);
      }
   };
   private static final BiomeColorHelper.ColorResolver FOLIAGE_COLOR = new BiomeColorHelper.ColorResolver() {
      @Override
      public int getColorAtPos(BiomeGenBase biomeGenBase, BlockPos blockPos) {
         return biomeGenBase.getFoliageColorAtPos(blockPos);
      }
   };
   private static final BiomeColorHelper.ColorResolver WATER_COLOR_MULTIPLIER = new BiomeColorHelper.ColorResolver() {
      @Override
      public int getColorAtPos(BiomeGenBase biomeGenBase, BlockPos blockPos) {
         return biomeGenBase.waterColorMultiplier;
      }
   };

   public static int getGrassColorAtPos(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return getColorAtPos(iBlockAccess, blockPos, GRASS_COLOR);
   }

   public static int getFoliageColorAtPos(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return getColorAtPos(iBlockAccess, blockPos, FOLIAGE_COLOR);
   }

   public static int getWaterColorAtPos(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return getColorAtPos(iBlockAccess, blockPos, WATER_COLOR_MULTIPLIER);
   }

   private static int getColorAtPos(IBlockAccess iBlockAccess, BlockPos blockPos, BiomeColorHelper.ColorResolver colorResolver) {
      int n = 0;
      int n2 = 0;
      int n3 = 0;

      for (BlockPos.MutableBlockPos mutableBlockPos : BlockPos.getAllInBoxMutable(blockPos.add(-1, 0, -1), blockPos.add(1, 0, 1))) {
         int n4 = colorResolver.getColorAtPos(iBlockAccess.getBiomeGenForCoords(mutableBlockPos), mutableBlockPos);
         n += (n4 & 0xFF0000) >> 16;
         n2 += (n4 & 0xFF00) >> 8;
         n3 += n4 & 0xFF;
      }

      return (n / 9 & 0xFF) << 16 | (n2 / 9 & 0xFF) << 8 | n3 / 9 & 0xFF;
   }

   public interface ColorResolver {
      int getColorAtPos(BiomeGenBase biomeGenBase, BlockPos blockPos);
   }
}
