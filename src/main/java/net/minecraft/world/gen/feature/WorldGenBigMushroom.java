package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHugeMushroom;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenBigMushroom extends WorldGenerator {
   private Block mushroomType;

   public WorldGenBigMushroom() {
      super(false);
   }

   public WorldGenBigMushroom(Block mushroomType) {
      super(true);
      this.mushroomType = mushroomType;
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      if (this.mushroomType == null) {
         this.mushroomType = random.nextBoolean() ? Blocks.brown_mushroom_block : Blocks.red_mushroom_block;
      }

      int n = random.nextInt(3) + 4;
      boolean flag = true;
      if (blockPos.getY() >= 1 && blockPos.getY() + n + 1 < 256) {
         for (int i = blockPos.getY(); i <= blockPos.getY() + 1 + n; i++) {
            int n2 = 3;
            if (i <= blockPos.getY() + 3) {
               n2 = 0;
            }

            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int j = blockPos.getX() - n2; j <= blockPos.getX() + n2 && flag; j++) {
               for (int k = blockPos.getZ() - n2; k <= blockPos.getZ() + n2 && flag; k++) {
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
            if (block2 != Blocks.dirt && block2 != Blocks.grass && block2 != Blocks.mycelium) {
               return false;
            } else {
               int n3 = blockPos.getY() + n;
               if (this.mushroomType == Blocks.red_mushroom_block) {
                  n3 = blockPos.getY() + n - 3;
               }

               for (int l = n3; l <= blockPos.getY() + n; l++) {
                  int n4 = 1;
                  if (l < blockPos.getY() + n) {
                     n4++;
                  }

                  if (this.mushroomType == Blocks.brown_mushroom_block) {
                     n4 = 3;
                  }

                  int n5 = blockPos.getX() - n4;
                  int n6 = blockPos.getX() + n4;
                  int n7 = blockPos.getZ() - n4;
                  int n8 = blockPos.getZ() + n4;

                  for (int m = n5; m <= n6; m++) {
                     for (int index = n7; index <= n8; index++) {
                        int n9 = 5;
                        if (m == n5) {
                           n9--;
                        } else if (m == n6) {
                           n9++;
                        }

                        if (index == n7) {
                           n9 -= 3;
                        } else if (index == n8) {
                           n9 += 3;
                        }

                        BlockHugeMushroom.EnumType enumType = BlockHugeMushroom.EnumType.byMetadata(n9);
                        if (this.mushroomType == Blocks.brown_mushroom_block || l < blockPos.getY() + n) {
                           if ((m == n5 || m == n6) && (index == n7 || index == n8)) {
                              continue;
                           }

                           if (m == blockPos.getX() - (n4 - 1) && index == n7) {
                              enumType = BlockHugeMushroom.EnumType.NORTH_WEST;
                           }

                           if (m == n5 && index == blockPos.getZ() - (n4 - 1)) {
                              enumType = BlockHugeMushroom.EnumType.NORTH_WEST;
                           }

                           if (m == blockPos.getX() + n4 - 1 && index == n7) {
                              enumType = BlockHugeMushroom.EnumType.NORTH_EAST;
                           }

                           if (m == n6 && index == blockPos.getZ() - (n4 - 1)) {
                              enumType = BlockHugeMushroom.EnumType.NORTH_EAST;
                           }

                           if (m == blockPos.getX() - (n4 - 1) && index == n8) {
                              enumType = BlockHugeMushroom.EnumType.SOUTH_WEST;
                           }

                           if (m == n5 && index == blockPos.getZ() + n4 - 1) {
                              enumType = BlockHugeMushroom.EnumType.SOUTH_WEST;
                           }

                           if (m == blockPos.getX() + n4 - 1 && index == n8) {
                              enumType = BlockHugeMushroom.EnumType.SOUTH_EAST;
                           }

                           if (m == n6 && index == blockPos.getZ() + n4 - 1) {
                              enumType = BlockHugeMushroom.EnumType.SOUTH_EAST;
                           }
                        }

                        if (enumType == BlockHugeMushroom.EnumType.CENTER && l < blockPos.getY() + n) {
                           enumType = BlockHugeMushroom.EnumType.ALL_INSIDE;
                        }

                        if (blockPos.getY() >= blockPos.getY() + n - 1 || enumType != BlockHugeMushroom.EnumType.ALL_INSIDE) {
                           BlockPos blockPos2 = new BlockPos(m, l, index);
                           if (!world.getBlockState(blockPos2).getBlock().isFullBlock()) {
                              this.setBlockAndNotifyAdequately(world, blockPos2, this.mushroomType.getDefaultState().withProperty(BlockHugeMushroom.VARIANT, enumType));
                           }
                        }
                     }
                  }
               }

               for (int index2 = 0; index2 < n; index2++) {
                  Block block3 = world.getBlockState(blockPos.up(index2)).getBlock();
                  if (!block3.isFullBlock()) {
                     this.setBlockAndNotifyAdequately(
                        world, blockPos.up(index2), this.mushroomType.getDefaultState().withProperty(BlockHugeMushroom.VARIANT, BlockHugeMushroom.EnumType.STEM)
                     );
                  }
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }
}
