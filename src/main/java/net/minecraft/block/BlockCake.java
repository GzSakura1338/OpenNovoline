package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCake extends Block {
   public static final PropertyInteger BITES = PropertyInteger.create("bites", 0, 6);

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      float f = (1 + (Integer)iBlockAccess.getBlockState(blockPos).getValue(BITES) * 2) / 16.0F;
      this.setBlockBounds(f, 0.0F, 0.0625F, 0.9375F, 0.5F, 0.9375F);
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      float f = (1 + (Integer)iBlockState.getValue(BITES) * 2) / 16.0F;
      return new AxisAlignedBB(blockPos.getX() + f, blockPos.getY(), blockPos.getZ() + 0.0625F, blockPos.getX() + 1 - 0.0625F, blockPos.getY() + 0.5F, blockPos.getZ() + 1 - 0.0625F);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Items.cake;
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(BITES);
   }

   public BlockCake() {
      super(Material.cake);
      this.setDefaultState(this.blockState.getBaseState().withProperty(BITES, 0));
      this.setTickRandomly(true);
   }

   private boolean canBlockStay(World world, BlockPos blockPos) {
      return world.getBlockState(blockPos.down()).getBlock().getMaterial().isSolid();
   }

   private void eatCake(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
      if (entityPlayer.canEat(false)) {
         entityPlayer.triggerAchievement(StatList.cakeSlicesEatenStat);
         entityPlayer.getFoodStats().addStats(2, 0.1F);
         int n = (Integer)iBlockState.getValue(BITES);
         if (n < 6) {
            world.setBlockState(blockPos, iBlockState.withProperty(BITES, n + 1), 3);
         } else {
            world.setBlockToAir(blockPos);
         }
      }
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      this.eatCake(world, blockPos, iBlockState, entityPlayer);
      return true;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return super.canPlaceBlockAt(world, blockPos) && this.canBlockStay(world, blockPos);
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      return this.getCollisionBoundingBox(world, blockPos, world.getBlockState(blockPos));
   }

   @Override
   public int getComparatorInputOverride(World world, BlockPos blockPos) {
      return (7 - (Integer)world.getBlockState(blockPos).getValue(BITES)) * 2;
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.5F, 0.9375F);
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!this.canBlockStay(world, blockPos)) {
         world.setBlockToAir(blockPos);
      }
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(BITES, n);
   }

   @Override
   public void onBlockClicked(World world, BlockPos blockPos, EntityPlayer entityPlayer) {
      this.eatCake(world, blockPos, world.getBlockState(blockPos), entityPlayer);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return null;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, BITES);
   }
}
