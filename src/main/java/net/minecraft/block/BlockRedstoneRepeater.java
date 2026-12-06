package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneRepeater extends BlockRedstoneDiode {
   public static final PropertyBool LOCKED = PropertyBool.create("locked");
   public static final PropertyInteger DELAY = PropertyInteger.create("delay", 1, 4);

   @Override
   public boolean isLocked(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
      return this.getPowerOnSides(iBlockAccess, blockPos, iBlockState) > 0;
   }

   @Override
   public IBlockState getPoweredState(IBlockState iBlockState) {
      Integer integer = iBlockState.getValue(DELAY);
      Boolean booleanValue = iBlockState.getValue(LOCKED);
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      return Blocks.powered_repeater.getDefaultState().withProperty(BlockDirectional.FACING, enumFacing).withProperty(DELAY, integer).withProperty(LOCKED, booleanValue);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getHorizontalIndex();
      return n | (Integer)iBlockState.getValue(DELAY) - 1 << 2;
   }

   @Override
   public boolean canPowerSide(Block block) {
      return BlockRedstoneDiode.isRedstoneRepeaterBlockID(block);
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Items.repeater;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, BlockDirectional.FACING, DELAY, LOCKED);
   }

   @Override
   public IBlockState getUnpoweredState(IBlockState iBlockState) {
      Integer integer = iBlockState.getValue(DELAY);
      Boolean booleanValue = iBlockState.getValue(LOCKED);
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      return Blocks.unpowered_repeater.getDefaultState().withProperty(BlockDirectional.FACING, enumFacing).withProperty(DELAY, integer).withProperty(LOCKED, booleanValue);
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (!entityPlayer.capabilities.isAllowEdit()) {
         return false;
      } else {
         world.setBlockState(blockPos, iBlockState.cycleProperty(DELAY), 3);
         return true;
      }
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      super.breakBlock(world, blockPos, iBlockState);
      this.notifyNeighbors(world, blockPos, iBlockState);
   }

   @Override
   public int getDelay(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(DELAY) * 2;
   }

   @Override
   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (this.isRepeaterPowered) {
         EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
         double d = blockPos.getX() + 0.5F + (random.nextFloat() - 0.5F) * 0.2;
         double d2 = blockPos.getY() + 0.4F + (random.nextFloat() - 0.5F) * 0.2;
         double d3 = blockPos.getZ() + 0.5F + (random.nextFloat() - 0.5F) * 0.2;
         float f = -5.0F;
         if (random.nextBoolean()) {
            f = (Integer)iBlockState.getValue(DELAY) * 2 - 1;
         }

         f /= 16.0F;
         double d4 = f * enumFacing.getFrontOffsetX();
         double d5 = f * enumFacing.getFrontOffsetZ();
         world.spawnParticle(EnumParticleTypes.REDSTONE, d + d4, d2, d3 + d5, 0.0, 0.0, 0.0);
      }
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Items.repeater;
   }

   public BlockRedstoneRepeater(boolean isRepeaterPowered) {
      super(isRepeaterPowered);
      this.setDefaultState(
         this.blockState.getBaseState().withProperty(BlockDirectional.FACING, EnumFacing.NORTH).withProperty(DELAY, 1).withProperty(LOCKED, Boolean.FALSE)
      );
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      return iBlockState.withProperty(LOCKED, this.isLocked(iBlockAccess, blockPos, iBlockState));
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState()
         .withProperty(BlockDirectional.FACING, EnumFacing.getHorizontal(n))
         .withProperty(LOCKED, Boolean.FALSE)
         .withProperty(DELAY, 1 + (n >> 2));
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal("item.diode.name");
   }
}
