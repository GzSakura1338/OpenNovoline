package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockRedstoneDiode extends BlockDirectional {
   public final boolean isRepeaterPowered;

   public int calculateInputStrength(World world, BlockPos blockPos, IBlockState iBlockState) {
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      BlockPos blockPos2 = blockPos.offset(enumFacing);
      int n = world.getRedstonePower(blockPos2, enumFacing);
      if (n >= 15) {
         return n;
      } else {
         IBlockState iBlockState2 = world.getBlockState(blockPos2);
         return Math.max(n, iBlockState2.getBlock() == Blocks.redstone_wire ? (Integer)iBlockState2.getValue(BlockRedstoneWire.POWER) : 0);
      }
   }

   public void updateState(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!this.isLocked(world, blockPos, iBlockState)) {
         boolean flag = this.shouldBePowered(world, blockPos, iBlockState);
         if ((this.isRepeaterPowered && !flag || !this.isRepeaterPowered && flag) && !world.isBlockTickPending(blockPos, this)) {
            int n = -1;
            if (this.isFacingTowardsRepeater(world, blockPos, iBlockState)) {
               n = -3;
            } else if (this.isRepeaterPowered) {
               n = -2;
            }

            world.updateBlockTick(blockPos, this, this.getDelay(iBlockState), n);
         }
      }
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (this.canBlockStay(world, blockPos)) {
         this.updateState(world, blockPos, iBlockState);
      } else {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);

         for (EnumFacing enumFacing : EnumFacing.values()) {
            world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
         }
      }
   }

   public boolean isLocked(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
      return false;
   }

   public abstract int getDelay(IBlockState iBlockState);

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public int getTickDelay(IBlockState iBlockState) {
      return this.getDelay(iBlockState);
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && super.canPlaceBlockAt(world, blockPos);
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return this.getDefaultState().withProperty(BlockDirectional.FACING, entityLivingBase.getHorizontalFacing().getOpposite());
   }

   public boolean canBlockStay(World world, BlockPos blockPos) {
      return World.doesBlockHaveSolidTopSurface(world, blockPos.down());
   }

   public boolean canPowerSide(Block block) {
      return block.canProvidePower();
   }

   public int getPowerOnSides(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      EnumFacing enumFacing2 = enumFacing.rotateY();
      EnumFacing enumFacing3 = enumFacing.rotateYCCW();
      return Math.max(this.getPowerOnSide(iBlockAccess, blockPos.offset(enumFacing2), enumFacing2), this.getPowerOnSide(iBlockAccess, blockPos.offset(enumFacing3), enumFacing3));
   }

   public abstract IBlockState getPoweredState(IBlockState iBlockState);

   @Override
   public void onBlockDestroyedByPlayer(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (this.isRepeaterPowered) {
         for (EnumFacing enumFacing : EnumFacing.values()) {
            world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
         }
      }

      super.onBlockDestroyedByPlayer(world, blockPos, iBlockState);
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (!this.isLocked(world, blockPos, iBlockState)) {
         boolean flag = this.shouldBePowered(world, blockPos, iBlockState);
         if (this.isRepeaterPowered && !flag) {
            world.setBlockState(blockPos, this.getUnpoweredState(iBlockState), 2);
         } else if (!this.isRepeaterPowered) {
            world.setBlockState(blockPos, this.getPoweredState(iBlockState), 2);
            if (!flag) {
               world.updateBlockTick(blockPos, this.getPoweredState(iBlockState).getBlock(), this.getTickDelay(iBlockState), -1);
            }
         }
      }
   }

   public void notifyNeighbors(World world, BlockPos blockPos, IBlockState iBlockState) {
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      BlockPos blockPos2 = blockPos.offset(enumFacing.getOpposite());
      world.notifyBlockOfStateChange(blockPos2, this);
      world.notifyNeighborsOfStateExcept(blockPos2, this, enumFacing);
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return enumFacing.getAxis() != EnumFacing.Axis.Y;
   }

   @Override
   public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return !this.isPowered(iBlockState) ? 0 : (iBlockState.getValue(BlockDirectional.FACING) == enumFacing ? this.getActiveSignal(iBlockAccess, blockPos, iBlockState) : 0);
   }

   @Override
   public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
      if (this.shouldBePowered(world, blockPos, iBlockState)) {
         world.scheduleUpdate(blockPos, this, 1);
      }
   }

   public abstract IBlockState getUnpoweredState(IBlockState iBlockState);

   public BlockRedstoneDiode(boolean isRepeaterPowered) {
      super(Material.circuits);
      this.isRepeaterPowered = isRepeaterPowered;
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
   }

   public static boolean isRedstoneRepeaterBlockID(Block block) {
      return Blocks.unpowered_repeater.isAssociated(block) || Blocks.unpowered_comparator.isAssociated(block);
   }

   @Override
   public boolean isAssociatedBlock(Block block) {
      return this.isAssociated(block);
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   public int getPowerOnSide(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      return this.canPowerSide(block) ? (block == Blocks.redstone_wire ? (Integer)iBlockState.getValue(BlockRedstoneWire.POWER) : iBlockAccess.getStrongPower(blockPos, enumFacing)) : 0;
   }

   public boolean isAssociated(Block block) {
      return block == this.getPoweredState(this.getDefaultState()).getBlock() || block == this.getUnpoweredState(this.getDefaultState()).getBlock();
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.notifyNeighbors(world, blockPos, iBlockState);
   }

   @Override
   public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return this.getWeakPower(iBlockAccess, blockPos, iBlockState, enumFacing);
   }

   public boolean isFacingTowardsRepeater(World world, BlockPos blockPos, IBlockState iBlockState) {
      EnumFacing opposite = ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getOpposite();
      BlockPos blockPos2 = blockPos.offset(opposite);
      return isRedstoneRepeaterBlockID(world.getBlockState(blockPos2).getBlock()) && world.getBlockState(blockPos2).getValue(BlockDirectional.FACING) != opposite;
   }

   @Override
   public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
   }

   public boolean shouldBePowered(World world, BlockPos blockPos, IBlockState iBlockState) {
      return this.calculateInputStrength(world, blockPos, iBlockState) > 0;
   }

   public int getActiveSignal(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
      return 15;
   }

   public boolean isPowered(IBlockState iBlockState) {
      return this.isRepeaterPowered;
   }
}
