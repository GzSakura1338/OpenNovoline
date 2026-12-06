package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public abstract class WorldGenHugeTrees extends WorldGenAbstractTree {
   public final IBlockState woodMetadata;
   public final int baseHeight;
   public int extraRandomHeight;
   public final IBlockState leavesMetadata;

   public WorldGenHugeTrees(boolean doBlockNotify, int baseHeight, int extraRandomHeight, IBlockState woodMetadata, IBlockState leavesMetadata) {
      super(doBlockNotify);
      this.baseHeight = baseHeight;
      this.extraRandomHeight = extraRandomHeight;
      this.woodMetadata = woodMetadata;
      this.leavesMetadata = leavesMetadata;
   }

   public boolean canGenerateTree(World world, Random random, BlockPos blockPos, int n) {
      return this.hasSpaceForTree(world, blockPos, n) && this.setDirtAtBase(blockPos, world);
   }

   public void generateLeafCircle(World world, BlockPos blockPos, int n) {
      int n2 = n * n;

      for (int i = -n; i <= n; i++) {
         for (int j = -n; j <= n; j++) {
            if (i * i + j * j <= n2) {
               BlockPos blockPos2 = blockPos.add(i, 0, j);
               Material material = world.getBlockState(blockPos2).getBlock().getMaterial();
               if (material == Material.air || material == Material.leaves) {
                  this.setBlockAndNotifyAdequately(world, blockPos2, this.leavesMetadata);
               }
            }
         }
      }
   }

   public int getHeight(Random random) {
      int n = random.nextInt(3) + this.baseHeight;
      if (this.extraRandomHeight > 1) {
         n += random.nextInt(this.extraRandomHeight);
      }

      return n;
   }

   public void generateLeafLayer(World world, BlockPos blockPos, int n) {
      int n2 = n * n;

      for (int i = -n; i <= n + 1; i++) {
         for (int j = -n; j <= n + 1; j++) {
            int n3 = i - 1;
            int n4 = j - 1;
            if (i * i + j * j <= n2
               || n3 * n3 + n4 * n4 <= n2
               || i * i + n4 * n4 <= n2
               || n3 * n3 + j * j <= n2) {
               BlockPos blockPos2 = blockPos.add(i, 0, j);
               Material material = world.getBlockState(blockPos2).getBlock().getMaterial();
               if (material == Material.air || material == Material.leaves) {
                  this.setBlockAndNotifyAdequately(world, blockPos2, this.leavesMetadata);
               }
            }
         }
      }
   }

   private boolean hasSpaceForTree(World world, BlockPos blockPos, int n) {
      boolean flag = true;
      if (blockPos.getY() >= 1 && blockPos.getY() + n + 1 <= 256) {
         for (int i = 0; i <= 1 + n; i++) {
            int n2 = 2;
            if (i == 0) {
               n2 = 1;
            } else if (i >= 1 + n - 2) {
               n2 = 2;
            }

            for (int j = -n2; j <= n2 && flag; j++) {
               for (int k = -n2; k <= n2 && flag; k++) {
                  if (blockPos.getY() + i < 0 || blockPos.getY() + i >= 256 || !this.canGrowInto(world.getBlockState(blockPos.add(j, i, k)).getBlock())) {
                     flag = false;
                  }
               }
            }
         }

         return flag;
      } else {
         return false;
      }
   }

   private boolean setDirtAtBase(BlockPos blockPos, World world) {
      BlockPos blockPos2 = blockPos.down();
      Block block = world.getBlockState(blockPos2).getBlock();
      if ((block == Blocks.grass || block == Blocks.dirt) && blockPos.getY() >= 2) {
         this.setDirtAt(world, blockPos2);
         this.setDirtAt(world, blockPos2.east());
         this.setDirtAt(world, blockPos2.south());
         this.setDirtAt(world, blockPos2.south().east());
         return true;
      } else {
         return false;
      }
   }
}
