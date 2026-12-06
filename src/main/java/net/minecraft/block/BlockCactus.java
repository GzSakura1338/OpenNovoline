package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.World;

public class BlockCactus extends Block {
   public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 15);

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      return new AxisAlignedBB(blockPos.getX() + 0.0625F, blockPos.getY(), blockPos.getZ() + 0.0625F, blockPos.getX() + 1 - 0.0625F, blockPos.getY() + 1, blockPos.getZ() + 1 - 0.0625F);
   }

   @Override
   public void onEntityCollidedWithBlock(World world, BlockPos blockPos, IBlockState iBlockState, Entity entity) {
      entity.attackEntityFrom(DamageSource.cactus, 1.0F);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(AGE, n);
   }

   public BlockCactus() {
      super(Material.cactus);
      this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   public boolean canBlockStay(World world, BlockPos blockPos) {
      for (Object object : EnumFacing.Plane.HORIZONTAL) {
         if (world.getBlockState(blockPos.offset((EnumFacing)object)).getBlock().getMaterial().isSolid()) {
            return false;
         }
      }

      Block block = world.getBlockState(blockPos.down()).getBlock();
      return block == Blocks.cactus || block == Blocks.sand;
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      BlockPos blockPos2 = blockPos.up();
      if (world.isAirBlock(blockPos2)) {
         int n = 1;

         while (world.getBlockState(blockPos.down(n)).getBlock() == this) {
            n++;
         }

         if (n < 3) {
            int n2 = (Integer)iBlockState.getValue(AGE);
            if (n2 == 15) {
               world.setBlockState(blockPos2, this.getDefaultState());
               IBlockState iBlockState2 = iBlockState.withProperty(AGE, 0);
               world.setBlockState(blockPos, iBlockState2, 4);
               this.onNeighborBlockChange(world, blockPos2, iBlockState2, this);
            } else {
               world.setBlockState(blockPos, iBlockState.withProperty(AGE, n2 + 1), 4);
            }
         }
      }
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, AGE);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return super.canPlaceBlockAt(world, blockPos) && this.canBlockStay(world, blockPos);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return new AxisAlignedBB(
         blockPos.getX() + 0.0625F, blockPos.getY(), blockPos.getZ() + 0.0625F, blockPos.getX() + 1 - 0.0625F, blockPos.getY() + 1 - 0.0625F, blockPos.getZ() + 1 - 0.0625F
      );
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(AGE);
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!this.canBlockStay(world, blockPos)) {
         world.destroyBlock(blockPos, true);
      }
   }
}
