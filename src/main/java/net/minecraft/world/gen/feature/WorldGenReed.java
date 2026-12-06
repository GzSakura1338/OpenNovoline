package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenReed extends WorldGenerator {
   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      for (int i = 0; i < 20; i++) {
         BlockPos blockPos2 = blockPos.add(random.nextInt(4) - random.nextInt(4), 0, random.nextInt(4) - random.nextInt(4));
         if (world.isAirBlock(blockPos2)) {
            BlockPos blockPos3 = blockPos2.down();
            if (world.getBlockState(blockPos3.west()).getBlock().getMaterial() == Material.water
               || world.getBlockState(blockPos3.east()).getBlock().getMaterial() == Material.water
               || world.getBlockState(blockPos3.north()).getBlock().getMaterial() == Material.water
               || world.getBlockState(blockPos3.south()).getBlock().getMaterial() == Material.water) {
               int n = 2 + random.nextInt(random.nextInt(3) + 1);

               for (int j = 0; j < n; j++) {
                  if (Blocks.reeds.canBlockStay(world, blockPos2)) {
                     world.setBlockState(blockPos2.up(j), Blocks.reeds.getDefaultState(), 2);
                  }
               }
            }
         }
      }

      return true;
   }
}
