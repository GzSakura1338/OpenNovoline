package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.BlockBush;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class GeneratorBushFeature extends WorldGenerator {
   private BlockBush bushBlock;

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      for (int i = 0; i < 64; i++) {
         BlockPos blockPos2 = blockPos.add(random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8));
         if (world.isAirBlock(blockPos2)
            && (!world.provider.getHasNoSky() || blockPos2.getY() < 255)
            && this.bushBlock.canBlockStay(world, blockPos2, this.bushBlock.getDefaultState())) {
            world.setBlockState(blockPos2, this.bushBlock.getDefaultState(), 2);
         }
      }

      return true;
   }

   public GeneratorBushFeature(BlockBush bushBlock) {
      this.bushBlock = bushBlock;
   }
}
