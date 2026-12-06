package net.minecraft.block;

import com.google.common.base.Objects;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTripWireHook extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
   public static final PropertyBool POWERED = PropertyBool.create("powered");
   public static final PropertyBool ATTACHED = PropertyBool.create("attached");
   public static final PropertyBool SUSPENDED = PropertyBool.create("suspended");

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public BlockTripWireHook() {
      super(Material.circuits);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(FACING, EnumFacing.NORTH)
            .withProperty(POWERED, Boolean.FALSE)
            .withProperty(ATTACHED, Boolean.FALSE)
            .withProperty(SUSPENDED, Boolean.FALSE)
      );
      this.setCreativeTab(CreativeTabs.tabRedstone);
      this.setTickRandomly(true);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      switch ((EnumFacing)iBlockAccess.getBlockState(blockPos).getValue(FACING)) {
         case EAST:
            this.setBlockBounds(0.0F, 0.2F, 0.3125F, 0.375F, 0.8F, 0.6875F);
            break;
         case WEST:
            this.setBlockBounds(0.625F, 0.2F, 0.3125F, 1.0F, 0.8F, 0.6875F);
            break;
         case SOUTH:
            this.setBlockBounds(0.3125F, 0.2F, 0.0F, 0.6875F, 0.8F, 0.375F);
            break;
         case NORTH:
            this.setBlockBounds(0.3125F, 0.2F, 0.625F, 0.6875F, 0.8F, 1.0F);
      }
   }

   @Override
   public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return !iBlockState.getValue(POWERED) ? 0 : (iBlockState.getValue(FACING) == enumFacing ? 15 : 0);
   }

   private void playAttachDetachSound(World world, BlockPos blockPos, boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      if (flag2 && !flag4) {
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.4F, 0.6F);
      } else if (!flag2 && flag4) {
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.4F, 0.5F);
      } else if (flag && !flag3) {
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.4F, 0.7F);
      } else if (!flag && flag3) {
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.bowhit", 0.4F, 1.2F / (world.rand.nextFloat() * 0.2F + 0.9F));
      }
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      for (Object object : EnumFacing.Plane.HORIZONTAL) {
         if (world.getBlockState(blockPos.offset((EnumFacing)object)).getBlock().isNormalCube()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      IBlockState iBlockState = this.getDefaultState()
         .withProperty(POWERED, Boolean.FALSE)
         .withProperty(ATTACHED, Boolean.FALSE)
         .withProperty(SUSPENDED, Boolean.FALSE);
      if (enumFacing.getAxis().isHorizontal()) {
         iBlockState = iBlockState.withProperty(FACING, enumFacing);
      }

      return iBlockState;
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(FACING)).getHorizontalIndex();
      if ((Boolean)iBlockState.getValue(POWERED)) {
         n |= 8;
      }

      if ((Boolean)iBlockState.getValue(ATTACHED)) {
         n |= 4;
      }

      return n;
   }

   @Override
   public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
      this.updateTripWireState(world, blockPos, iBlockState, false, false, -1, null);
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT_MIPPED;
   }

   @Override
   public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return iBlockState.getValue(POWERED) ? 15 : 0;
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      this.updateTripWireState(world, blockPos, iBlockState, false, true, -1, null);
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      boolean flag = (Boolean)iBlockState.getValue(ATTACHED);
      boolean flag2 = (Boolean)iBlockState.getValue(POWERED);
      if (flag || flag2) {
         this.updateTripWireState(world, blockPos, iBlockState, true, false, -1, null);
      }

      if (flag2) {
         world.notifyNeighborsOfStateChange(blockPos, this);
         world.notifyNeighborsOfStateChange(blockPos.offset(((EnumFacing)iBlockState.getValue(FACING)).getOpposite()), this);
      }

      super.breakBlock(world, blockPos, iBlockState);
   }

   private boolean checkForDrop(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!this.canPlaceBlockAt(world, blockPos)) {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);
         return false;
      } else {
         return true;
      }
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      return iBlockState.withProperty(SUSPENDED, !World.doesBlockHaveSolidTopSurface(iBlockAccess, blockPos.down()));
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (block != this && this.checkForDrop(world, blockPos, iBlockState)) {
         EnumFacing enumFacing = iBlockState.getValue(FACING);
         if (!world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock().isNormalCube()) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
         }
      }
   }

   public void updateTripWireState(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag, boolean flag2, int n, IBlockState iBlockState2) {
      EnumFacing enumFacing = iBlockState.getValue(FACING);
      boolean flag3 = (Boolean)iBlockState.getValue(ATTACHED);
      boolean flag4 = (Boolean)iBlockState.getValue(POWERED);
      boolean flag5 = !World.doesBlockHaveSolidTopSurface(world, blockPos.down());
      boolean flag6 = !flag;
      boolean flag7 = false;
      int n2 = 0;
      IBlockState[] iBlockStateArray = new IBlockState[42];

      for (int i = 1; i < 42; i++) {
         BlockPos blockPos2 = blockPos.offset(enumFacing, i);
         IBlockState iBlockState3 = world.getBlockState(blockPos2);
         if (iBlockState3.getBlock() == Blocks.tripwire_hook) {
            if (iBlockState3.getValue(FACING) == enumFacing.getOpposite()) {
               n2 = i;
            }
            break;
         }

         if (iBlockState3.getBlock() != Blocks.tripwire && i != n) {
            iBlockStateArray[i] = null;
            flag6 = false;
         } else {
            if (i == n) {
               iBlockState3 = Objects.firstNonNull(iBlockState2, iBlockState3);
            }

            boolean flag8 = !(Boolean)iBlockState3.getValue(BlockTripWire.DISARMED);
            boolean flag9 = (Boolean)iBlockState3.getValue(BlockTripWire.POWERED);
            boolean flag10 = (Boolean)iBlockState3.getValue(BlockTripWire.SUSPENDED);
            flag6 &= flag10 == flag5;
            flag7 |= flag8 && flag9;
            iBlockStateArray[i] = iBlockState3;
            if (i == n) {
               world.scheduleUpdate(blockPos, this, this.tickRate(world));
               flag6 &= flag8;
            }
         }
      }

      flag6 &= n2 > 1;
      flag7 &= flag6;
      IBlockState iBlockState4 = this.getDefaultState().withProperty(ATTACHED, flag6).withProperty(POWERED, flag7);
      if (n2 > 0) {
         BlockPos blockPos3 = blockPos.offset(enumFacing, n2);
         EnumFacing opposite = enumFacing.getOpposite();
         world.setBlockState(blockPos3, iBlockState4.withProperty(FACING, opposite), 3);
         this.notifyHookNeighbors(world, blockPos3, opposite);
         this.playAttachDetachSound(world, blockPos3, flag6, flag7, flag3, flag4);
      }

      this.playAttachDetachSound(world, blockPos, flag6, flag7, flag3, flag4);
      if (!flag) {
         world.setBlockState(blockPos, iBlockState4.withProperty(FACING, enumFacing), 3);
         if (flag2) {
            this.notifyHookNeighbors(world, blockPos, enumFacing);
         }
      }

      if (flag3 != flag6) {
         for (int j = 1; j < n2; j++) {
            BlockPos blockPos4 = blockPos.offset(enumFacing, j);
            IBlockState iBlockState5 = iBlockStateArray[j];
            if (iBlockState5 != null && world.getBlockState(blockPos4).getBlock() != Blocks.air) {
               world.setBlockState(blockPos4, iBlockState5.withProperty(ATTACHED, flag6), 3);
            }
         }
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   private void notifyHookNeighbors(World world, BlockPos blockPos, EnumFacing enumFacing) {
      world.notifyNeighborsOfStateChange(blockPos, this);
      world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing.getOpposite()), this);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState()
         .withProperty(FACING, EnumFacing.getHorizontal(n & 3))
         .withProperty(POWERED, (n & 8) > 0)
         .withProperty(ATTACHED, (n & 4) > 0);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING, POWERED, ATTACHED, SUSPENDED);
   }

   @Override
   public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
      return enumFacing.getAxis().isHorizontal() && world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock().isNormalCube();
   }
}
