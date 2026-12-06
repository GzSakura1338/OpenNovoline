package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenShrub extends WorldGenTrees {
   private final IBlockState woodMetadata;
   private final IBlockState leavesMetadata;

   public WorldGenShrub(IBlockState woodMetadata, IBlockState leavesMetadata) {
      super(false);
      this.woodMetadata = woodMetadata;
      this.leavesMetadata = leavesMetadata;
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      Block block;
      while (((block = world.getBlockState(blockPos).getBlock()).getMaterial() == Material.air || block.getMaterial() == Material.leaves) && blockPos.getY() > 0) {
         blockPos = blockPos.down();
      }

      Block block2 = world.getBlockState(blockPos).getBlock();
      if (block2 == Blocks.dirt || block2 == Blocks.grass) {
         blockPos = blockPos.up();
         this.setBlockAndNotifyAdequately(world, blockPos, this.woodMetadata);

         for (int i = blockPos.getY(); i <= blockPos.getY() + 2; i++) {
            int n = i - blockPos.getY();
            int n2 = 2 - n;

            for (int j = blockPos.getX() - n2; j <= blockPos.getX() + n2; j++) {
               int n3 = j - blockPos.getX();

               for (int k = blockPos.getZ() - n2; k <= blockPos.getZ() + n2; k++) {
                  int n4 = k - blockPos.getZ();
                  if (Math.abs(n3) != n2 || Math.abs(n4) != n2 || random.nextInt(2) != 0) {
                     BlockPos blockPos2 = new BlockPos(j, i, k);
                     if (!world.getBlockState(blockPos2).getBlock().isFullBlock()) {
                        this.setBlockAndNotifyAdequately(world, blockPos2, this.leavesMetadata);
                     }
                  }
               }
            }
         }
      }

      return true;
   }
}
