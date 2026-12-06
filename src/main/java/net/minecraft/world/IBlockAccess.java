package net.minecraft.world;

import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.biome.BiomeGenBase;

public interface IBlockAccess {
   IBlockState getBlockState(BlockPos blockPos);

   boolean extendedLevelsInChunkCache();

   int getStrongPower(BlockPos blockPos, EnumFacing enumFacing);

   WorldType getWorldType();

   BiomeGenBase getBiomeGenForCoords(BlockPos blockPos);

   int getCombinedLight(BlockPos blockPos, int n);

   boolean isAirBlock(BlockPos blockPos);

   TileEntity getTileEntity(BlockPos blockPos);
}
