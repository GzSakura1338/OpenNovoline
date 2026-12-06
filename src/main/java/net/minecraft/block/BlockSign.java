package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSign extends BlockContainer {
   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public BlockSign() {
      super(Material.wood);
      this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 1.0F, 0.75F);
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (world.isRemote) {
         return true;
      } else {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         return tileEntity instanceof TileEntitySign && ((TileEntitySign)tileEntity).executeCommand(entityPlayer);
      }
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Items.sign;
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getSelectedBoundingBox(world, blockPos);
   }

   @Override
   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return true;
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Items.sign;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return !this.hasInvalidNeighbor(world, blockPos) && super.canPlaceBlockAt(world, blockPos);
   }

   @Override
   public TileEntity createNewTileEntity(World world, int n) {
      return new TileEntitySign();
   }

   @Override
   public boolean canSpawnInBlock() {
      return true;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }
}
