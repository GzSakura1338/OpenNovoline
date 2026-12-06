package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockLadder extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      if (enumFacing.getAxis().isHorizontal() && this.canBlockStay(world, blockPos, enumFacing)) {
         return this.getDefaultState().withProperty(FACING, enumFacing);
      } else {
         for (Object object : EnumFacing.Plane.HORIZONTAL) {
            if (this.canBlockStay(world, blockPos, (EnumFacing)object)) {
               return this.getDefaultState().withProperty(FACING, (EnumFacing)object);
            }
         }

         return this.getDefaultState();
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getCollisionBoundingBox(world, blockPos, iBlockState);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      if (iBlockState.getBlock() == this) {
         switch ((EnumFacing)iBlockState.getValue(FACING)) {
            case NORTH:
               this.setBlockBounds(0.0F, 0.0F, 0.875F, 1.0F, 1.0F, 1.0F);
               break;
            case SOUTH:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.125F);
               break;
            case WEST:
               this.setBlockBounds(0.875F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
               break;
            case EAST:
            default:
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.125F, 1.0F, 1.0F);
         }
      }
   }

   public boolean canBlockStay(World world, BlockPos blockPos, EnumFacing enumFacing) {
      return world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock().isNormalCube();
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((EnumFacing)iBlockState.getValue(FACING)).getIndex();
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      if (!this.canBlockStay(world, blockPos, enumFacing)) {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);
      }

      super.onNeighborBlockChange(world, blockPos, iBlockState, block);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return world.getBlockState(blockPos.west()).getBlock().isNormalCube()
         || world.getBlockState(blockPos.east()).getBlock().isNormalCube()
         || world.getBlockState(blockPos.north()).getBlock().isNormalCube()
         || world.getBlockState(blockPos.south()).getBlock().isNormalCube();
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getSelectedBoundingBox(world, blockPos);
   }

   public BlockLadder() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      EnumFacing enumFacing = EnumFacing.getFront(n);
      if (enumFacing.getAxis() == EnumFacing.Axis.Y) {
         enumFacing = EnumFacing.NORTH;
      }

      return this.getDefaultState().withProperty(FACING, enumFacing);
   }
}
