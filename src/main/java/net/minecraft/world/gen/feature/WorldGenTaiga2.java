package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenTaiga2 extends WorldGenAbstractTree {
   private static final IBlockState SPRUCE_LOG = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.SPRUCE);
   private static final IBlockState SPRUCE_LEAVES = Blocks.leaves
      .getDefaultState()
      .withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.SPRUCE)
      .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = random.nextInt(4) + 6;
      int n2 = 1 + random.nextInt(2);
      int n3 = n - n2;
      int n4 = 2 + random.nextInt(2);
      boolean flag = true;
      if (blockPos.getY() >= 1 && blockPos.getY() + n + 1 <= 256) {
         for (int i = blockPos.getY(); i <= blockPos.getY() + 1 + n && flag; i++) {
            int n5;
            if (i - blockPos.getY() < n2) {
               n5 = 0;
            } else {
               n5 = n4;
            }

            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int j = blockPos.getX() - n5; j <= blockPos.getX() + n5 && flag; j++) {
               for (int k = blockPos.getZ() - n5; k <= blockPos.getZ() + n5 && flag; k++) {
                  if (i >= 0 && i < 256) {
                     Block block = world.getBlockState(mutableBlockPos.set(j, i, k)).getBlock();
                     if (block.getMaterial() != Material.air && block.getMaterial() != Material.leaves) {
                        flag = false;
                     }
                  } else {
                     flag = false;
                  }
               }
            }
         }

         if (!flag) {
            return false;
         } else {
            Block block2 = world.getBlockState(blockPos.down()).getBlock();
            if ((block2 == Blocks.grass || block2 == Blocks.dirt || block2 == Blocks.farmland) && blockPos.getY() < 256 - n - 1) {
               this.setDirtAt(world, blockPos.down());
               int n6 = random.nextInt(2);
               int n7 = 1;
               int n8 = 0;

               for (int l = 0; l <= n3; l++) {
                  int n9 = blockPos.getY() + n - l;

                  for (int m = blockPos.getX() - n6; m <= blockPos.getX() + n6; m++) {
                     int n10 = m - blockPos.getX();

                     for (int index = blockPos.getZ() - n6; index <= blockPos.getZ() + n6; index++) {
                        int n11 = index - blockPos.getZ();
                        if (Math.abs(n10) != n6 || Math.abs(n11) != n6 || n6 <= 0) {
                           BlockPos blockPos2 = new BlockPos(m, n9, index);
                           if (!world.getBlockState(blockPos2).getBlock().isFullBlock()) {
                              this.setBlockAndNotifyAdequately(world, blockPos2, SPRUCE_LEAVES);
                           }
                        }
                     }
                  }

                  if (n6 >= n7) {
                     n6 = n8;
                     n8 = 1;
                     if (++n7 > n4) {
                        n7 = n4;
                     }
                  } else {
                     n6++;
                  }
               }

               int n12 = random.nextInt(3);

               for (int index2 = 0; index2 < n - n12; index2++) {
                  Block block3 = world.getBlockState(blockPos.up(index2)).getBlock();
                  if (block3.getMaterial() == Material.air || block3.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(world, blockPos.up(index2), SPRUCE_LOG);
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public WorldGenTaiga2(boolean doBlockNotify) {
      super(doBlockNotify);
   }
}
