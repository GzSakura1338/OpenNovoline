package net.minecraft.dispenser;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;

public interface IBlockSource extends ILocatableSource {
   <T extends TileEntity> T getBlockTileEntity();

   @Override
   double getY();

   BlockPos getBlockPos();

   int getBlockMetadata();

   @Override
   double getZ();

   @Override
   double getX();
}
