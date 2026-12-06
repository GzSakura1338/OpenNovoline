package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class BlockContainer extends Block implements ITileEntityProvider {
   @Override
   public int getRenderType() {
      return -1;
   }

   public boolean hasInvalidNeighbor(World world, BlockPos blockPos) {
      return this.isInvalidNeighbor(world, blockPos, EnumFacing.NORTH)
         || this.isInvalidNeighbor(world, blockPos, EnumFacing.SOUTH)
         || this.isInvalidNeighbor(world, blockPos, EnumFacing.WEST)
         || this.isInvalidNeighbor(world, blockPos, EnumFacing.EAST);
   }

   public BlockContainer(Material material, MapColor blockMapColor) {
      super(material, blockMapColor);
      this.isBlockContainer = true;
   }

   public boolean isInvalidNeighbor(World world, BlockPos blockPos, EnumFacing enumFacing) {
      return world.getBlockState(blockPos.offset(enumFacing)).getBlock().getMaterial() == Material.cactus;
   }

   public BlockContainer(Material material) {
      this(material, material.getMaterialMapColor());
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      super.breakBlock(world, blockPos, iBlockState);
      world.removeTileEntity(blockPos);
   }

   @Override
   public boolean onBlockEventReceived(World world, BlockPos blockPos, IBlockState iBlockState, int n, int n2) {
      super.onBlockEventReceived(world, blockPos, iBlockState, n, n2);
      TileEntity tileEntity = world.getTileEntity(blockPos);
      return tileEntity != null && tileEntity.receiveClientEvent(n, n2);
   }
}
