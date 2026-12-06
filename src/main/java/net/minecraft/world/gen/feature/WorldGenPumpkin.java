package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.BlockDirectional;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class WorldGenPumpkin extends WorldGenerator {
   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      for (int i = 0; i < 64; i++) {
         BlockPos blockPos2 = blockPos.add(random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8));
         if (world.isAirBlock(blockPos2) && world.getBlockState(blockPos2.down()).getBlock() == Blocks.grass && Blocks.pumpkin.canPlaceBlockAt(world, blockPos2)) {
            world.setBlockState(blockPos2, Blocks.pumpkin.getDefaultState().withProperty(BlockDirectional.FACING, EnumFacing.Plane.HORIZONTAL.random(random)), 2);
         }
      }

      return true;
   }
}
