package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenBlockBlob extends WorldGenerator {
   private final Block block;
   private final int radius;

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      while (true) {
         label50: {
            if (blockPos.getY() > 3) {
               if (world.isAirBlock(blockPos.down())) {
                  break label50;
               }

               Block block = world.getBlockState(blockPos.down()).getBlock();
               if (block != Blocks.grass && block != Blocks.dirt && block != Blocks.stone) {
                  break label50;
               }
            }

            if (blockPos.getY() <= 3) {
               return false;
            }

            int n = this.radius;

            for (int i = 0; n >= 0 && i < 3; i++) {
               int n2 = n + random.nextInt(2);
               int n3 = n + random.nextInt(2);
               int n4 = n + random.nextInt(2);
               float f = (n2 + n3 + n4) * 0.333F + 0.5F;

               for (BlockPos blockPos2 : BlockPos.getAllInBox(blockPos.add(-n2, -n3, -n4), blockPos.add(n2, n3, n4))) {
                  if (blockPos2.distanceSq(blockPos) <= f * f) {
                     world.setBlockState(blockPos2, this.block.getDefaultState(), 4);
                  }
               }

               blockPos = blockPos.add(-(n + 1) + random.nextInt(2 + n * 2), 0 - random.nextInt(2), -(n + 1) + random.nextInt(2 + n * 2));
            }

            return true;
         }

         blockPos = blockPos.down();
      }
   }

   public WorldGenBlockBlob(Block block, int radius) {
      super(false);
      this.block = block;
      this.radius = radius;
   }
}
