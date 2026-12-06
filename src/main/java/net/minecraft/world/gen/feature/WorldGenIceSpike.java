package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenIceSpike extends WorldGenerator {
   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      while (world.isAirBlock(blockPos) && blockPos.getY() > 2) {
         blockPos = blockPos.down();
      }

      if (world.getBlockState(blockPos).getBlock() != Blocks.snow) {
         return false;
      } else {
         blockPos = blockPos.up(random.nextInt(4));
         int n = random.nextInt(4) + 7;
         int n2 = n / 4 + random.nextInt(2);
         if (n2 > 1 && random.nextInt(60) == 0) {
            blockPos = blockPos.up(10 + random.nextInt(30));
         }

         for (int i = 0; i < n; i++) {
            float f = (1.0F - (float)i / n) * n2;
            int n3 = MathHelper.ceiling_float_int(f);

            for (int j = -n3; j <= n3; j++) {
               float f2 = MathHelper.abs_int(j) - 0.25F;

               for (int k = -n3; k <= n3; k++) {
                  float f3 = MathHelper.abs_int(k) - 0.25F;
                  if ((j == 0 && k == 0 || f2 * f2 + f3 * f3 <= f * f)
                     && (j != -n3 && j != n3 && k != -n3 && k != n3 || random.nextFloat() <= 0.75F)) {
                     Block block = world.getBlockState(blockPos.add(j, i, k)).getBlock();
                     if (block.getMaterial() == Material.air || block == Blocks.dirt || block == Blocks.snow || block == Blocks.ice) {
                        this.setBlockAndNotifyAdequately(world, blockPos.add(j, i, k), Blocks.packed_ice.getDefaultState());
                     }

                     if (i != 0 && n3 > 1) {
                        block = world.getBlockState(blockPos.add(j, -i, k)).getBlock();
                        if (block.getMaterial() == Material.air || block == Blocks.dirt || block == Blocks.snow || block == Blocks.ice) {
                           this.setBlockAndNotifyAdequately(world, blockPos.add(j, -i, k), Blocks.packed_ice.getDefaultState());
                        }
                     }
                  }
               }
            }
         }

         int n4 = n2 - 1;
         if (n4 < 0) {
            n4 = 0;
         } else if (n4 > 1) {
            n4 = 1;
         }

         for (int l = -n4; l <= n4; l++) {
            for (int m = -n4; m <= n4; m++) {
               BlockPos blockPos2 = blockPos.add(l, -1, m);
               int n5 = 50;
               if (Math.abs(l) == 1 && Math.abs(m) == 1) {
                  n5 = random.nextInt(5);
               }

               while (blockPos2.getY() > 50) {
                  Block block2 = world.getBlockState(blockPos2).getBlock();
                  if (block2.getMaterial() != Material.air && block2 != Blocks.dirt && block2 != Blocks.snow && block2 != Blocks.ice && block2 != Blocks.packed_ice) {
                     break;
                  }

                  this.setBlockAndNotifyAdequately(world, blockPos2, Blocks.packed_ice.getDefaultState());
                  blockPos2 = blockPos2.down();
                  if (--n5 <= 0) {
                     blockPos2 = blockPos2.down(random.nextInt(5) + 1);
                     n5 = random.nextInt(5);
                  }
               }
            }
         }

         return true;
      }
   }
}
