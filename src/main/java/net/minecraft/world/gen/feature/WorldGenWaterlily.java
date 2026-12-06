package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenWaterlily extends WorldGenerator {
   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      for (int i = 0; i < 10; i++) {
         int n = blockPos.getX() + random.nextInt(8) - random.nextInt(8);
         int n2 = blockPos.getY() + random.nextInt(4) - random.nextInt(4);
         int n3 = blockPos.getZ() + random.nextInt(8) - random.nextInt(8);
         if (world.isAirBlock(new BlockPos(n, n2, n3)) && Blocks.waterlily.canPlaceBlockAt(world, new BlockPos(n, n2, n3))) {
            world.setBlockState(new BlockPos(n, n2, n3), Blocks.waterlily.getDefaultState(), 2);
         }
      }

      return true;
   }
}
