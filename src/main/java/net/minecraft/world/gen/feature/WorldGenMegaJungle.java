package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.BlockVine;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenMegaJungle extends WorldGenHugeTrees {
   public WorldGenMegaJungle(boolean doBlockNotify, int baseHeight, int extraRandomHeight, IBlockState woodMetadata, IBlockState leavesMetadata) {
      super(doBlockNotify, baseHeight, extraRandomHeight, woodMetadata, leavesMetadata);
   }

   private void placeVine(World world, Random random, BlockPos blockPos, PropertyBool propertyBool) {
      if (random.nextInt(3) > 0 && world.isAirBlock(blockPos)) {
         this.setBlockAndNotifyAdequately(world, blockPos, Blocks.vine.getDefaultState().withProperty(propertyBool, Boolean.TRUE));
      }
   }

   private void generateCrown(World world, BlockPos blockPos, int n) {
      int n2 = 2;

      for (int i = -n2; i <= 0; i++) {
         this.generateLeafLayer(world, blockPos.up(i), n + 1 - i);
      }
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = this.getHeight(random);
      if (!this.canGenerateTree(world, random, blockPos, n)) {
         return false;
      } else {
         this.generateCrown(world, blockPos.up(n), 2);

         for (int i = blockPos.getY() + n - 2 - random.nextInt(4); i > blockPos.getY() + n / 2; i -= 2 + random.nextInt(4)) {
            float f = random.nextFloat() * (float) Math.PI * 2.0F;
            int n2 = blockPos.getX() + (int)(0.5F + MathHelper.cos(f) * 4.0F);
            int n3 = blockPos.getZ() + (int)(0.5F + MathHelper.sin(f) * 4.0F);

            for (int j = 0; j < 5; j++) {
               n2 = blockPos.getX() + (int)(1.5F + MathHelper.cos(f) * j);
               n3 = blockPos.getZ() + (int)(1.5F + MathHelper.sin(f) * j);
               this.setBlockAndNotifyAdequately(world, new BlockPos(n2, i - 3 + j / 2, n3), this.woodMetadata);
            }

            int n4 = 1 + random.nextInt(2);
            int n5 = i;

            for (int k = i - n4; k <= n5; k++) {
               int n6 = k - n5;
               this.generateLeafCircle(world, new BlockPos(n2, k, n3), 1 - n6);
            }
         }

         for (int l = 0; l < n; l++) {
            BlockPos blockPos2 = blockPos.up(l);
            if (this.canGrowInto(world.getBlockState(blockPos2).getBlock())) {
               this.setBlockAndNotifyAdequately(world, blockPos2, this.woodMetadata);
               if (l > 0) {
                  this.placeVine(world, random, blockPos2.west(), BlockVine.EAST);
                  this.placeVine(world, random, blockPos2.north(), BlockVine.SOUTH);
               }
            }

            if (l < n - 1) {
               BlockPos blockPos3 = blockPos2.east();
               if (this.canGrowInto(world.getBlockState(blockPos3).getBlock())) {
                  this.setBlockAndNotifyAdequately(world, blockPos3, this.woodMetadata);
                  if (l > 0) {
                     this.placeVine(world, random, blockPos3.east(), BlockVine.WEST);
                     this.placeVine(world, random, blockPos3.north(), BlockVine.SOUTH);
                  }
               }

               BlockPos blockPos4 = blockPos2.south().east();
               if (this.canGrowInto(world.getBlockState(blockPos4).getBlock())) {
                  this.setBlockAndNotifyAdequately(world, blockPos4, this.woodMetadata);
                  if (l > 0) {
                     this.placeVine(world, random, blockPos4.east(), BlockVine.WEST);
                     this.placeVine(world, random, blockPos4.south(), BlockVine.NORTH);
                  }
               }

               BlockPos blockPos5 = blockPos2.south();
               if (this.canGrowInto(world.getBlockState(blockPos5).getBlock())) {
                  this.setBlockAndNotifyAdequately(world, blockPos5, this.woodMetadata);
                  if (l > 0) {
                     this.placeVine(world, random, blockPos5.west(), BlockVine.EAST);
                     this.placeVine(world, random, blockPos5.south(), BlockVine.NORTH);
                  }
               }
            }
         }

         return true;
      }
   }
}
