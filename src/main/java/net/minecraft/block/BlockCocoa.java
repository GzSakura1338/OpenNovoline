package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCocoa extends BlockDirectional implements IGrowable {
   public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 2);

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getSelectedBoundingBox(world, blockPos);
   }

   public BlockCocoa() {
      super(Material.plants);
      this.setDefaultState(this.blockState.getBaseState().withProperty(BlockDirectional.FACING, EnumFacing.NORTH).withProperty(AGE, 0));
      this.setTickRandomly(true);
   }

   @Override
   public int getDamageValue(World world, BlockPos blockPos) {
      return EnumDyeColor.BROWN.getDyeDamage();
   }

   @Override
   public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
      EnumFacing enumFacing = EnumFacing.getHorizontal(MathHelper.floor_double(entityLivingBase.rotationYaw / 90.0 + 0.5) & 3);
      world.setBlockState(blockPos, iBlockState.withProperty(BlockDirectional.FACING, enumFacing), 2);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      EnumFacing enumFacing = iBlockState.getValue(BlockDirectional.FACING);
      int n = (Integer)iBlockState.getValue(AGE);
      int n2 = 4 + n * 2;
      int n3 = 5 + n * 2;
      float f = n2 / 2.0F;
      switch (enumFacing) {
         case SOUTH:
            this.setBlockBounds((8.0F - f) / 16.0F, (12.0F - n3) / 16.0F, (15.0F - n2) / 16.0F, (8.0F + f) / 16.0F, 0.75F, 0.9375F);
            break;
         case NORTH:
            this.setBlockBounds((8.0F - f) / 16.0F, (12.0F - n3) / 16.0F, 0.0625F, (8.0F + f) / 16.0F, 0.75F, (1.0F + n2) / 16.0F);
            break;
         case WEST:
            this.setBlockBounds(0.0625F, (12.0F - n3) / 16.0F, (8.0F - f) / 16.0F, (1.0F + n2) / 16.0F, 0.75F, (8.0F + f) / 16.0F);
            break;
         case EAST:
            this.setBlockBounds((15.0F - n2) / 16.0F, (12.0F - n3) / 16.0F, (8.0F - f) / 16.0F, 0.9375F, 0.75F, (8.0F + f) / 16.0F);
      }
   }

   @Override
   public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag) {
      return (Integer)iBlockState.getValue(AGE) < 2;
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      if (!enumFacing.getAxis().isHorizontal()) {
         enumFacing = EnumFacing.NORTH;
      }

      return this.getDefaultState().withProperty(BlockDirectional.FACING, enumFacing.getOpposite()).withProperty(AGE, 0);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getCollisionBoundingBox(world, blockPos, iBlockState);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, BlockDirectional.FACING, AGE);
   }

   private void dropBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      world.setBlockState(blockPos, Blocks.air.getDefaultState(), 3);
      this.dropBlockAsItem(world, blockPos, iBlockState, 0);
   }

   @Override
   public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      return true;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(BlockDirectional.FACING, EnumFacing.getHorizontal(n)).withProperty(AGE, (n & 15) >> 2);
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!this.canBlockStay(world, blockPos, iBlockState)) {
         this.dropBlock(world, blockPos, iBlockState);
      }
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getHorizontalIndex();
      return n | (Integer)iBlockState.getValue(AGE) << 2;
   }

   @Override
   public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      world.setBlockState(blockPos, iBlockState.withProperty(AGE, (Integer)iBlockState.getValue(AGE) + 1), 2);
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (!this.canBlockStay(world, blockPos, iBlockState)) {
         this.dropBlock(world, blockPos, iBlockState);
      } else if (world.rand.nextInt(5) == 0) {
         int n = (Integer)iBlockState.getValue(AGE);
         if (n < 2) {
            world.setBlockState(blockPos, iBlockState.withProperty(AGE, n + 1), 2);
         }
      }
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Items.dye;
   }

   public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
      blockPos = blockPos.offset(iBlockState.getValue(BlockDirectional.FACING));
      IBlockState iBlockState2 = world.getBlockState(blockPos);
      return iBlockState2.getBlock() == Blocks.log && iBlockState2.getValue(BlockPlanks.VARIANT) == BlockPlanks.EnumType.JUNGLE;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
      int n2 = (Integer)iBlockState.getValue(AGE);
      int n3 = 1;
      if (n2 >= 2) {
         n3 = 3;
      }

      for (int i = 0; i < n3; i++) {
         Block.spawnAsEntity(world, blockPos, new ItemStack(Items.dye, 1, EnumDyeColor.BROWN.getDyeDamage()));
      }
   }
}
