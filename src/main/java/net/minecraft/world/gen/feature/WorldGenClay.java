package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenClay extends WorldGenerator {
   private Block clayBlock = Blocks.clay;
   private int numberOfBlocks;

   public WorldGenClay(int numberOfBlocks) {
      this.numberOfBlocks = numberOfBlocks;
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      if (world.getBlockState(blockPos).getBlock().getMaterial() != Material.water) {
         return false;
      } else {
         int n = random.nextInt(this.numberOfBlocks - 2) + 2;
         int n2 = 1;

         for (int i = blockPos.getX() - n; i <= blockPos.getX() + n; i++) {
            for (int j = blockPos.getZ() - n; j <= blockPos.getZ() + n; j++) {
               int n3 = i - blockPos.getX();
               int n4 = j - blockPos.getZ();
               if (n3 * n3 + n4 * n4 <= n * n) {
                  for (int k = blockPos.getY() - n2; k <= blockPos.getY() + n2; k++) {
                     BlockPos blockPos2 = new BlockPos(i, k, j);
                     Block block = world.getBlockState(blockPos2).getBlock();
                     if (block == Blocks.dirt || block == Blocks.clay) {
                        world.setBlockState(blockPos2, this.clayBlock.getDefaultState(), 2);
                     }
                  }
               }
            }
         }

         return true;
      }
   }
}
