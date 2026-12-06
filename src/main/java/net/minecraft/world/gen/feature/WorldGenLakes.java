package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class WorldGenLakes extends WorldGenerator {
   private Block block;

   public WorldGenLakes(Block block) {
      this.block = block;
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      blockPos = blockPos.add(-8, 0, -8);

      while (blockPos.getY() > 5 && world.isAirBlock(blockPos)) {
         blockPos = blockPos.down();
      }

      if (blockPos.getY() <= 4) {
         return false;
      } else {
         blockPos = blockPos.down(4);
         boolean[] flagArray = new boolean[2048];
         int n = random.nextInt(4) + 4;

         for (int i = 0; i < n; i++) {
            double d = random.nextDouble() * 6.0 + 3.0;
            double d2 = random.nextDouble() * 4.0 + 2.0;
            double d3 = random.nextDouble() * 6.0 + 3.0;
            double d4 = random.nextDouble() * (16.0 - d - 2.0) + 1.0 + d / 2.0;
            double d5 = random.nextDouble() * (8.0 - d2 - 4.0) + 2.0 + d2 / 2.0;
            double d6 = random.nextDouble() * (16.0 - d3 - 2.0) + 1.0 + d3 / 2.0;

            for (int j = 1; j < 15; j++) {
               for (int k = 1; k < 15; k++) {
                  for (int l = 1; l < 7; l++) {
                     double d7 = (j - d4) / (d / 2.0);
                     double d8 = (l - d5) / (d2 / 2.0);
                     double d9 = (k - d6) / (d3 / 2.0);
                     double d10 = d7 * d7 + d8 * d8 + d9 * d9;
                     if (d10 < 1.0) {
                        flagArray[(j * 16 + k) * 8 + l] = true;
                     }
                  }
               }
            }
         }

         for (int m = 0; m < 16; m++) {
            for (int index = 0; index < 16; index++) {
               for (int index2 = 0; index2 < 8; index2++) {
                  boolean flag = !flagArray[(m * 16 + index) * 8 + index2]
                     && (
                        m < 15 && flagArray[((m + 1) * 16 + index) * 8 + index2]
                           || m > 0 && flagArray[((m - 1) * 16 + index) * 8 + index2]
                           || index < 15 && flagArray[(m * 16 + index + 1) * 8 + index2]
                           || index > 0 && flagArray[(m * 16 + index - 1) * 8 + index2]
                           || index2 < 7 && flagArray[(m * 16 + index) * 8 + index2 + 1]
                           || index2 > 0 && flagArray[(m * 16 + index) * 8 + index2 - 1]
                     );
                  if (flag) {
                     Material material = world.getBlockState(blockPos.add(m, index2, index)).getBlock().getMaterial();
                     if (index2 >= 4 && material.isLiquid()) {
                        return false;
                     }

                     if (index2 < 4 && !material.isSolid() && world.getBlockState(blockPos.add(m, index2, index)).getBlock() != this.block) {
                        return false;
                     }
                  }
               }
            }
         }

         for (int index3 = 0; index3 < 16; index3++) {
            for (int index4 = 0; index4 < 16; index4++) {
               for (int index5 = 0; index5 < 8; index5++) {
                  if (flagArray[(index3 * 16 + index4) * 8 + index5]) {
                     world.setBlockState(blockPos.add(index3, index5, index4), index5 >= 4 ? Blocks.air.getDefaultState() : this.block.getDefaultState(), 2);
                  }
               }
            }
         }

         for (int index6 = 0; index6 < 16; index6++) {
            for (int index7 = 0; index7 < 16; index7++) {
               for (int index8 = 4; index8 < 8; index8++) {
                  if (flagArray[(index6 * 16 + index7) * 8 + index8]) {
                     BlockPos blockPos2 = blockPos.add(index6, index8 - 1, index7);
                     if (world.getBlockState(blockPos2).getBlock() == Blocks.dirt && world.getLightFor(EnumSkyBlock.SKY, blockPos.add(index6, index8, index7)) > 0) {
                        BiomeGenBase biomeGenBase = world.getBiomeGenForCoords(blockPos2);
                        if (biomeGenBase.topBlock.getBlock() == Blocks.mycelium) {
                           world.setBlockState(blockPos2, Blocks.mycelium.getDefaultState(), 2);
                        } else {
                           world.setBlockState(blockPos2, Blocks.grass.getDefaultState(), 2);
                        }
                     }
                  }
               }
            }
         }

         if (this.block.getMaterial() == Material.lava) {
            for (int index9 = 0; index9 < 16; index9++) {
               for (int index10 = 0; index10 < 16; index10++) {
                  for (int index11 = 0; index11 < 8; index11++) {
                     boolean flag2 = !flagArray[(index9 * 16 + index10) * 8 + index11]
                        && (
                           index9 < 15 && flagArray[((index9 + 1) * 16 + index10) * 8 + index11]
                              || index9 > 0 && flagArray[((index9 - 1) * 16 + index10) * 8 + index11]
                              || index10 < 15 && flagArray[(index9 * 16 + index10 + 1) * 8 + index11]
                              || index10 > 0 && flagArray[(index9 * 16 + index10 - 1) * 8 + index11]
                              || index11 < 7 && flagArray[(index9 * 16 + index10) * 8 + index11 + 1]
                              || index11 > 0 && flagArray[(index9 * 16 + index10) * 8 + index11 - 1]
                        );
                     if (flag2 && (index11 < 4 || random.nextInt(2) != 0) && world.getBlockState(blockPos.add(index9, index11, index10)).getBlock().getMaterial().isSolid()) {
                        world.setBlockState(blockPos.add(index9, index11, index10), Blocks.stone.getDefaultState(), 2);
                     }
                  }
               }
            }
         }

         if (this.block.getMaterial() == Material.water) {
            for (int index12 = 0; index12 < 16; index12++) {
               for (int index13 = 0; index13 < 16; index13++) {
                  int n2 = 4;
                  if (world.canBlockFreezeWater(blockPos.add(index12, n2, index13))) {
                     world.setBlockState(blockPos.add(index12, n2, index13), Blocks.ice.getDefaultState(), 2);
                  }
               }
            }
         }

         return true;
      }
   }
}
