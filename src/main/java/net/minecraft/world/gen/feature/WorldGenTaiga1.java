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

public class WorldGenTaiga1 extends WorldGenAbstractTree {
   private static final IBlockState SPRUCE_LOG = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.SPRUCE);
   private static final IBlockState SPRUCE_LEAVES = Blocks.leaves
      .getDefaultState()
      .withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.SPRUCE)
      .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);

   public WorldGenTaiga1() {
      super(false);
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = random.nextInt(5) + 7;
      int n2 = n - random.nextInt(2) - 3;
      int n3 = n - n2;
      int n4 = 1 + random.nextInt(n3 + 1);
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
                  if (i < 0 || i >= 256) {
                     flag = false;
                  } else if (!this.canGrowInto(world.getBlockState(mutableBlockPos.set(j, i, k)).getBlock())) {
                     flag = false;
                  }
               }
            }
         }

         if (!flag) {
            return false;
         } else {
            Block block = world.getBlockState(blockPos.down()).getBlock();
            if ((block == Blocks.grass || block == Blocks.dirt) && blockPos.getY() < 256 - n - 1) {
               this.setDirtAt(world, blockPos.down());
               int n6 = 0;

               for (int l = blockPos.getY() + n; l >= blockPos.getY() + n2; l--) {
                  for (int m = blockPos.getX() - n6; m <= blockPos.getX() + n6; m++) {
                     int n7 = m - blockPos.getX();

                     for (int index = blockPos.getZ() - n6; index <= blockPos.getZ() + n6; index++) {
                        int n8 = index - blockPos.getZ();
                        if (Math.abs(n7) != n6 || Math.abs(n8) != n6 || n6 <= 0) {
                           BlockPos blockPos2 = new BlockPos(m, l, index);
                           if (!world.getBlockState(blockPos2).getBlock().isFullBlock()) {
                              this.setBlockAndNotifyAdequately(world, blockPos2, SPRUCE_LEAVES);
                           }
                        }
                     }
                  }

                  if (n6 >= 1 && l == blockPos.getY() + n2 + 1) {
                     n6--;
                  } else if (n6 < n4) {
                     n6++;
                  }
               }

               for (int index2 = 0; index2 < n - 1; index2++) {
                  Block block2 = world.getBlockState(blockPos.up(index2)).getBlock();
                  if (block2.getMaterial() == Material.air || block2.getMaterial() == Material.leaves) {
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
}
