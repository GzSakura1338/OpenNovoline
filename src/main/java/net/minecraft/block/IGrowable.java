package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public interface IGrowable {
   void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState);

   boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag);

   boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState);
}
