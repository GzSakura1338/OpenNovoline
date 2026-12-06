package net.minecraft.block;

import wtf.novoline.utils.Vec3d;
import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class BlockTorch extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", new Predicate<EnumFacing>() {
      public boolean apply(EnumFacing enumFacing) {
         return enumFacing != EnumFacing.DOWN;
      }
   });

   private boolean canPlaceOn(World world, BlockPos blockPos) {
      if (World.doesBlockHaveSolidTopSurface(world, blockPos)) {
         return true;
      } else {
         Block block = world.getBlockState(blockPos).getBlock();
         return block instanceof BlockFence || block == Blocks.glass || block == Blocks.cobblestone_wall || block == Blocks.stained_glass;
      }
   }

   private boolean canPlaceAt(World world, BlockPos blockPos, EnumFacing enumFacing) {
      BlockPos blockPos2 = blockPos.offset(enumFacing.getOpposite());
      boolean horizontal = enumFacing.getAxis().isHorizontal();
      return horizontal && world.isBlockNormalCube(blockPos2, true) || enumFacing.equals(EnumFacing.UP) && this.canPlaceOn(world, blockPos2);
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      IBlockState defaultState = this.getDefaultState();
      switch (n) {
         case 1:
            defaultState = defaultState.withProperty(FACING, EnumFacing.EAST);
            break;
         case 2:
            defaultState = defaultState.withProperty(FACING, EnumFacing.WEST);
            break;
         case 3:
            defaultState = defaultState.withProperty(FACING, EnumFacing.SOUTH);
            break;
         case 4:
            defaultState = defaultState.withProperty(FACING, EnumFacing.NORTH);
            break;
         case 5:
         default:
            defaultState = defaultState.withProperty(FACING, EnumFacing.UP);
      }

      return defaultState;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      switch ((EnumFacing)iBlockState.getValue(FACING)) {
         case EAST:
            n |= 1;
            break;
         case WEST:
            n |= 2;
            break;
         case SOUTH:
            n |= 3;
            break;
         case NORTH:
            n |= 4;
            break;
         case DOWN:
         case UP:
         default:
            n |= 5;
      }

      return n;
   }

   @Override
   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      double d = blockPos.getX() + 0.5;
      double d2 = blockPos.getY() + 0.7;
      double d3 = blockPos.getZ() + 0.5;
      if (enumFacing.getAxis().isHorizontal()) {
         EnumFacing opposite = enumFacing.getOpposite();
         world.spawnParticle(
            EnumParticleTypes.SMOKE_NORMAL, d + 0.27 * opposite.getFrontOffsetX(), d2 + 0.22, d3 + 0.27 * opposite.getFrontOffsetZ(), 0.0, 0.0, 0.0
         );
         world.spawnParticle(EnumParticleTypes.FLAME, d + 0.27 * opposite.getFrontOffsetX(), d2 + 0.22, d3 + 0.27 * opposite.getFrontOffsetZ(), 0.0, 0.0, 0.0);
      } else {
         world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, d2, d3, 0.0, 0.0, 0.0);
         world.spawnParticle(EnumParticleTypes.FLAME, d, d2, d3, 0.0, 0.0, 0.0);
      }
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      for (EnumFacing enumFacing : FACING.getAllowedValues()) {
         if (this.canPlaceAt(world, blockPos, enumFacing)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      if (this.canPlaceAt(world, blockPos, enumFacing)) {
         return this.getDefaultState().withProperty(FACING, enumFacing);
      } else {
         for (Object object : EnumFacing.Plane.HORIZONTAL) {
            if (world.isBlockNormalCube(blockPos.offset(((EnumFacing)object).getOpposite()), true)) {
               return this.getDefaultState().withProperty(FACING, (EnumFacing)object);
            }
         }

         return this.getDefaultState();
      }
   }

   @Override
   public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
      EnumFacing enumFacing = world.getBlockState(blockPos).getValue(FACING);
      float f = 0.15F;
      if (enumFacing == EnumFacing.EAST) {
         this.setBlockBounds(0.0F, 0.2F, 0.5F - f, f * 2.0F, 0.8F, 0.5F + f);
      } else if (enumFacing == EnumFacing.WEST) {
         this.setBlockBounds(1.0F - f * 2.0F, 0.2F, 0.5F - f, 1.0F, 0.8F, 0.5F + f);
      } else if (enumFacing == EnumFacing.SOUTH) {
         this.setBlockBounds(0.5F - f, 0.2F, 0.0F, 0.5F + f, 0.8F, f * 2.0F);
      } else if (enumFacing == EnumFacing.NORTH) {
         this.setBlockBounds(0.5F - f, 0.2F, 1.0F - f * 2.0F, 0.5F + f, 0.8F, 1.0F);
      } else {
         f = 0.1F;
         this.setBlockBounds(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, 0.6F, 0.5F + f);
      }

      return super.collisionRayTrace(world, blockPos, vec3d, vec3d2);
   }

   public BlockTorch() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING);
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.checkForDrop(world, blockPos, iBlockState);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public boolean onNeighborChangeInternal(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!this.checkForDrop(world, blockPos, iBlockState)) {
         return true;
      } else {
         EnumFacing enumFacing = iBlockState.getValue(FACING);
         EnumFacing.Axis axis = enumFacing.getAxis();
         EnumFacing opposite = enumFacing.getOpposite();
         boolean flag = false;
         if (axis.isHorizontal() && !world.isBlockNormalCube(blockPos.offset(opposite), true)) {
            flag = true;
         } else if (axis.isVertical() && !this.canPlaceOn(world, blockPos.offset(opposite))) {
            flag = true;
         }

         if (flag) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      this.onNeighborChangeInternal(world, blockPos, iBlockState);
   }

   public boolean checkForDrop(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (iBlockState.getBlock() == this && this.canPlaceAt(world, blockPos, iBlockState.getValue(FACING))) {
         return true;
      } else {
         if (world.getBlockState(blockPos).getBlock() == this) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
         }

         return false;
      }
   }
}
