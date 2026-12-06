package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenSand extends WorldGenerator {
   private Block block;
   private int radius;

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      if (world.getBlockState(blockPos).getBlock().getMaterial() != Material.water) {
         return false;
      } else {
         int n = random.nextInt(this.radius - 2) + 2;
         int n2 = 2;

         for (int i = blockPos.getX() - n; i <= blockPos.getX() + n; i++) {
            for (int j = blockPos.getZ() - n; j <= blockPos.getZ() + n; j++) {
               int n3 = i - blockPos.getX();
               int n4 = j - blockPos.getZ();
               if (n3 * n3 + n4 * n4 <= n * n) {
                  for (int k = blockPos.getY() - n2; k <= blockPos.getY() + n2; k++) {
                     BlockPos blockPos2 = new BlockPos(i, k, j);
                     Block block = world.getBlockState(blockPos2).getBlock();
                     if (block == Blocks.dirt || block == Blocks.grass) {
                        world.setBlockState(blockPos2, this.block.getDefaultState(), 2);
                     }
                  }
               }
            }
         }

         return true;
      }
   }

   public WorldGenSand(Block block, int radius) {
      this.block = block;
      this.radius = radius;
   }
}
