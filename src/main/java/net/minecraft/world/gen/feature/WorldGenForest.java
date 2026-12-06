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

public class WorldGenForest extends WorldGenAbstractTree {
   private static final IBlockState BIRCH_LOG = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.BIRCH);
   private static final IBlockState BIRCH_LEAVES = Blocks.leaves
      .getDefaultState()
      .withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.BIRCH)
      .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);
   private boolean useExtraRandomHeight;

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = random.nextInt(3) + 5;
      if (this.useExtraRandomHeight) {
         n += random.nextInt(7);
      }

      boolean flag = true;
      if (blockPos.getY() >= 1 && blockPos.getY() + n + 1 <= 256) {
         for (int i = blockPos.getY(); i <= blockPos.getY() + 1 + n; i++) {
            int n2 = 1;
            if (i == blockPos.getY()) {
               n2 = 0;
            }

            if (i >= blockPos.getY() + 1 + n - 2) {
               n2 = 2;
            }

            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int j = blockPos.getX() - n2; j <= blockPos.getX() + n2 && flag; j++) {
               for (int k = blockPos.getZ() - n2; k <= blockPos.getZ() + n2 && flag; k++) {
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
            if ((block == Blocks.grass || block == Blocks.dirt || block == Blocks.farmland) && blockPos.getY() < 256 - n - 1) {
               this.setDirtAt(world, blockPos.down());

               for (int l = blockPos.getY() - 3 + n; l <= blockPos.getY() + n; l++) {
                  int n3 = l - (blockPos.getY() + n);
                  int n4 = 1 - n3 / 2;

                  for (int m = blockPos.getX() - n4; m <= blockPos.getX() + n4; m++) {
                     int n5 = m - blockPos.getX();

                     for (int index = blockPos.getZ() - n4; index <= blockPos.getZ() + n4; index++) {
                        int n6 = index - blockPos.getZ();
                        if (Math.abs(n5) != n4 || Math.abs(n6) != n4 || random.nextInt(2) != 0 && n3 != 0) {
                           BlockPos blockPos2 = new BlockPos(m, l, index);
                           Block block2 = world.getBlockState(blockPos2).getBlock();
                           if (block2.getMaterial() == Material.air || block2.getMaterial() == Material.leaves) {
                              this.setBlockAndNotifyAdequately(world, blockPos2, BIRCH_LEAVES);
                           }
                        }
                     }
                  }
               }

               for (int index2 = 0; index2 < n; index2++) {
                  Block block3 = world.getBlockState(blockPos.up(index2)).getBlock();
                  if (block3.getMaterial() == Material.air || block3.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(world, blockPos.up(index2), BIRCH_LOG);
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

   public WorldGenForest(boolean doBlockNotify, boolean useExtraRandomHeight) {
      super(doBlockNotify);
      this.useExtraRandomHeight = useExtraRandomHeight;
   }
}
