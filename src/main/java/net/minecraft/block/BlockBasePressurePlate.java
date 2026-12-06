package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockBasePressurePlate extends Block {
   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!this.canBePlacedOn(world, blockPos.down())) {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);
      }
   }

   private boolean canBePlacedOn(World world, BlockPos blockPos) {
      return World.doesBlockHaveSolidTopSurface(world, blockPos) || world.getBlockState(blockPos).getBlock() instanceof BlockFence;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      this.setBlockBoundsBasedOnState0(iBlockAccess.getBlockState(blockPos));
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return this.canBePlacedOn(world, blockPos.down());
   }

   public abstract int getRedstoneStrength(IBlockState iBlockState);

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public void onEntityCollidedWithBlock(World world, BlockPos blockPos, IBlockState iBlockState, Entity entity) {
      if (!world.isRemote) {
         int n = this.getRedstoneStrength(iBlockState);
         if (n == 0) {
            this.updateState(world, blockPos, iBlockState, n);
         }
      }
   }

   @Override
   public boolean canSpawnInBlock() {
      return true;
   }

   public abstract int computeRedstoneStrength(World world, BlockPos blockPos);

   @Override
   public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return this.getRedstoneStrength(iBlockState);
   }

   @Override
   public int tickRate(World world) {
      return 20;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public void setBlockBoundsBasedOnState0(IBlockState iBlockState) {
      boolean flag = this.getRedstoneStrength(iBlockState) > 0;
      if (flag) {
         this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.03125F, 0.9375F);
      } else {
         this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.0625F, 0.9375F);
      }
   }

   @Override
   public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return enumFacing == EnumFacing.UP ? this.getRedstoneStrength(iBlockState) : 0;
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.375F, 0.0F, 1.0F, 0.625F, 1.0F);
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   public BlockBasePressurePlate(Material material) {
      this(material, material.getMaterialMapColor());
   }

   public void updateState(World world, BlockPos blockPos, IBlockState iBlockState, int n) {
      int n2 = this.computeRedstoneStrength(world, blockPos);
      boolean flag = n > 0;
      boolean flag2 = n2 > 0;
      if (n != n2) {
         iBlockState = this.setRedstoneStrength(iBlockState, n2);
         world.setBlockState(blockPos, iBlockState, 2);
         this.updateNeighbors(world, blockPos);
         world.markBlockRangeForRenderUpdate(blockPos, blockPos);
      }

      if (!flag2 && flag) {
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.5F);
      } else if (flag2 && !flag) {
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.3F, 0.6F);
      }

      if (flag2) {
         world.scheduleUpdate(blockPos, this, this.tickRate(world));
      }
   }

   public AxisAlignedBB getSensitiveAABB(BlockPos blockPos) {
      return new AxisAlignedBB(blockPos.getX() + 0.125F, blockPos.getY(), blockPos.getZ() + 0.125F, blockPos.getX() + 1 - 0.125F, blockPos.getY() + 0.25, blockPos.getZ() + 1 - 0.125F);
   }

   @Override
   public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
   }

   @Override
   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return true;
   }

   @Override
   public int getMobilityFlag() {
      return 1;
   }

   public BlockBasePressurePlate(Material material, MapColor blockMapColor) {
      super(material, blockMapColor);
      this.setCreativeTab(CreativeTabs.tabRedstone);
      this.setTickRandomly(true);
   }

   public abstract IBlockState setRedstoneStrength(IBlockState iBlockState, int n);

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (!world.isRemote) {
         int n = this.getRedstoneStrength(iBlockState);
         if (n > 0) {
            this.updateState(world, blockPos, iBlockState, n);
         }
      }
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (this.getRedstoneStrength(iBlockState) > 0) {
         this.updateNeighbors(world, blockPos);
      }

      super.breakBlock(world, blockPos, iBlockState);
   }

   public void updateNeighbors(World world, BlockPos blockPos) {
      world.notifyNeighborsOfStateChange(blockPos, this);
      world.notifyNeighborsOfStateChange(blockPos.down(), this);
   }
}
