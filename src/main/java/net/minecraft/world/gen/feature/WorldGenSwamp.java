package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenSwamp extends WorldGenAbstractTree {
   private static final IBlockState OAK_LOG = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.OAK);
   private static final IBlockState OAK_LEAVES = Blocks.leaves
      .getDefaultState()
      .withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.OAK)
      .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = random.nextInt(4) + 5;

      while (world.getBlockState(blockPos.down()).getBlock().getMaterial() == Material.water) {
         blockPos = blockPos.down();
      }

      boolean flag = true;
      if (blockPos.getY() >= 1 && blockPos.getY() + n + 1 <= 256) {
         for (int i = blockPos.getY(); i <= blockPos.getY() + 1 + n; i++) {
            int n2 = 1;
            if (i == blockPos.getY()) {
               n2 = 0;
            }

            if (i >= blockPos.getY() + 1 + n - 2) {
               n2 = 3;
            }

            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int j = blockPos.getX() - n2; j <= blockPos.getX() + n2 && flag; j++) {
               for (int k = blockPos.getZ() - n2; k <= blockPos.getZ() + n2 && flag; k++) {
                  if (i >= 0 && i < 256) {
                     Block block = world.getBlockState(mutableBlockPos.set(j, i, k)).getBlock();
                     if (block.getMaterial() != Material.air && block.getMaterial() != Material.leaves) {
                        if (block != Blocks.water && block != Blocks.flowing_water) {
                           flag = false;
                        } else if (i > blockPos.getY()) {
                           flag = false;
                        }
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
            if ((block2 == Blocks.grass || block2 == Blocks.dirt) && blockPos.getY() < 256 - n - 1) {
               this.setDirtAt(world, blockPos.down());

               for (int l = blockPos.getY() - 3 + n; l <= blockPos.getY() + n; l++) {
                  int n3 = l - (blockPos.getY() + n);
                  int n4 = 2 - n3 / 2;

                  for (int m = blockPos.getX() - n4; m <= blockPos.getX() + n4; m++) {
                     int n5 = m - blockPos.getX();

                     for (int index = blockPos.getZ() - n4; index <= blockPos.getZ() + n4; index++) {
                        int n6 = index - blockPos.getZ();
                        if (Math.abs(n5) != n4 || Math.abs(n6) != n4 || random.nextInt(2) != 0 && n3 != 0) {
                           BlockPos blockPos2 = new BlockPos(m, l, index);
                           if (!world.getBlockState(blockPos2).getBlock().isFullBlock()) {
                              this.setBlockAndNotifyAdequately(world, blockPos2, OAK_LEAVES);
                           }
                        }
                     }
                  }
               }

               for (int index2 = 0; index2 < n; index2++) {
                  Block block3 = world.getBlockState(blockPos.up(index2)).getBlock();
                  if (block3.getMaterial() == Material.air || block3.getMaterial() == Material.leaves || block3 == Blocks.flowing_water || block3 == Blocks.water) {
                     this.setBlockAndNotifyAdequately(world, blockPos.up(index2), OAK_LOG);
                  }
               }

               for (int index3 = blockPos.getY() - 3 + n; index3 <= blockPos.getY() + n; index3++) {
                  int n7 = index3 - (blockPos.getY() + n);
                  int n8 = 2 - n7 / 2;
                  BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();

                  for (int index4 = blockPos.getX() - n8; index4 <= blockPos.getX() + n8; index4++) {
                     for (int index5 = blockPos.getZ() - n8; index5 <= blockPos.getZ() + n8; index5++) {
                        mutableBlockPos2.set(index4, index3, index5);
                        if (world.getBlockState(mutableBlockPos2).getBlock().getMaterial() == Material.leaves) {
                           BlockPos blockPos3 = mutableBlockPos2.west();
                           BlockPos blockPos4 = mutableBlockPos2.east();
                           BlockPos blockPos5 = mutableBlockPos2.north();
                           BlockPos blockPos6 = mutableBlockPos2.south();
                           if (random.nextInt(4) == 0 && world.getBlockState(blockPos3).getBlock().getMaterial() == Material.air) {
                              this.placeVine(world, blockPos3, BlockVine.EAST);
                           }

                           if (random.nextInt(4) == 0 && world.getBlockState(blockPos4).getBlock().getMaterial() == Material.air) {
                              this.placeVine(world, blockPos4, BlockVine.WEST);
                           }

                           if (random.nextInt(4) == 0 && world.getBlockState(blockPos5).getBlock().getMaterial() == Material.air) {
                              this.placeVine(world, blockPos5, BlockVine.SOUTH);
                           }

                           if (random.nextInt(4) == 0 && world.getBlockState(blockPos6).getBlock().getMaterial() == Material.air) {
                              this.placeVine(world, blockPos6, BlockVine.NORTH);
                           }
                        }
                     }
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

   private void placeVine(World world, BlockPos blockPos, PropertyBool propertyBool) {
      IBlockState iBlockState = Blocks.vine.getDefaultState().withProperty(propertyBool, Boolean.TRUE);
      this.setBlockAndNotifyAdequately(world, blockPos, iBlockState);
      int n = 4;

      for (BlockPos blockPos2 = blockPos.down(); world.getBlockState(blockPos2).getBlock().getMaterial() == Material.air && n > 0; n--) {
         this.setBlockAndNotifyAdequately(world, blockPos2, iBlockState);
         blockPos2 = blockPos2.down();
      }
   }

   public WorldGenSwamp() {
      super(false);
   }
}
