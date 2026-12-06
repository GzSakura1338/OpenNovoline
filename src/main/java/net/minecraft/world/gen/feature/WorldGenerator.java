package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public abstract class WorldGenerator {
   private final boolean doBlockNotify;

   public WorldGenerator() {
      this(false);
   }

   public void setDecorationDefaults() {
   }

   public void setBlockAndNotifyAdequately(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (this.doBlockNotify) {
         world.setBlockState(blockPos, iBlockState, 3);
      } else {
         world.setBlockState(blockPos, iBlockState, 2);
      }
   }

   public abstract boolean generate(World world, Random random, BlockPos blockPos);

   public WorldGenerator(boolean doBlockNotify) {
      this.doBlockNotify = doBlockNotify;
   }
}
