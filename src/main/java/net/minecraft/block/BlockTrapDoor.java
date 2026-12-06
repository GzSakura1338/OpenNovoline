package net.minecraft.block;

import wtf.novoline.utils.Vec3d;
import com.google.common.base.Predicates;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTrapDoor extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
   public static final PropertyBool OPEN = PropertyBool.create("open");
   public static final PropertyEnum<BlockTrapDoor.DoorHalf> HALF = PropertyEnum.create("half", BlockTrapDoor.DoorHalf.class, Predicates.alwaysTrue());

   @Override
   public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.collisionRayTrace(world, blockPos, vec3d, vec3d2);
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!world.isRemote) {
         BlockPos blockPos2 = blockPos.offset(((EnumFacing)iBlockState.getValue(FACING)).getOpposite());
         if (!isValidSupportBlock(world.getBlockState(blockPos2).getBlock())) {
            world.setBlockToAir(blockPos);
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         } else {
            boolean flag = world.isBlockPowered(blockPos);
            if (flag || block.canProvidePower()) {
               boolean flag2 = (Boolean)iBlockState.getValue(OPEN);
               if (flag2 != flag) {
                  world.setBlockState(blockPos, iBlockState.withProperty(OPEN, flag), 2);
                  world.playAuxSFXAtEntity(null, flag ? 1003 : 1006, blockPos, 0);
               }
            }
         }
      }
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      IBlockState defaultState = this.getDefaultState();
      if (enumFacing.getAxis().isHorizontal()) {
         defaultState = defaultState.withProperty(FACING, enumFacing).withProperty(OPEN, Boolean.FALSE);
         defaultState = defaultState.withProperty(HALF, f2 > 0.5F ? BlockTrapDoor.DoorHalf.TOP : BlockTrapDoor.DoorHalf.BOTTOM);
      }

      return defaultState;
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= getMetaForFacing(iBlockState.getValue(FACING));
      if ((Boolean)iBlockState.getValue(OPEN)) {
         n |= 4;
      }

      if (iBlockState.getValue(HALF) == BlockTrapDoor.DoorHalf.TOP) {
         n |= 8;
      }

      return n;
   }

   public void setBounds(IBlockState iBlockState) {
      if (iBlockState.getBlock() == this) {
         boolean flag = iBlockState.getValue(HALF) == BlockTrapDoor.DoorHalf.TOP;
         Boolean booleanValue = iBlockState.getValue(OPEN);
         EnumFacing enumFacing = iBlockState.getValue(FACING);
         if (flag) {
            this.setBlockBounds(0.0F, 0.8125F, 0.0F, 1.0F, 1.0F, 1.0F);
         } else {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.1875F, 1.0F);
         }

         if (booleanValue) {
            if (enumFacing == EnumFacing.NORTH) {
               this.setBlockBounds(0.0F, 0.0F, 0.8125F, 1.0F, 1.0F, 1.0F);
            }

            if (enumFacing == EnumFacing.SOUTH) {
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.1875F);
            }

            if (enumFacing == EnumFacing.WEST) {
               this.setBlockBounds(0.8125F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }

            if (enumFacing == EnumFacing.EAST) {
               this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.1875F, 1.0F, 1.0F);
            }
         }
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.40625F, 0.0F, 1.0F, 0.59375F, 1.0F);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getSelectedBoundingBox(world, blockPos);
   }

   public BlockTrapDoor(Material material) {
      super(material);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(FACING, EnumFacing.NORTH)
            .withProperty(OPEN, Boolean.FALSE)
            .withProperty(HALF, BlockTrapDoor.DoorHalf.BOTTOM)
      );
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      return super.getCollisionBoundingBox(world, blockPos, iBlockState);
   }

   @Override
   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return !(Boolean)iBlockAccess.getBlockState(blockPos).getValue(OPEN);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING, OPEN, HALF);
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (this.blockMaterial != Material.iron) {
         iBlockState = iBlockState.cycleProperty(OPEN);
         world.setBlockState(blockPos, iBlockState, 2);
         world.playAuxSFXAtEntity(entityPlayer, iBlockState.getValue(OPEN) ? 1003 : 1006, blockPos, 0);
      }

      return true;
   }

   public static EnumFacing getFacing(int n) {
      switch (n & 3) {
         case 0:
            return EnumFacing.NORTH;
         case 1:
            return EnumFacing.SOUTH;
         case 2:
            return EnumFacing.WEST;
         case 3:
         default:
            return EnumFacing.EAST;
      }
   }

   public static int getMetaForFacing(EnumFacing enumFacing) {
      switch (enumFacing) {
         case NORTH:
            return 0;
         case SOUTH:
            return 1;
         case WEST:
            return 2;
         case EAST:
         default:
            return 3;
      }
   }

   @Override
   public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
      return !enumFacing.getAxis().isVertical() && isValidSupportBlock(world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock());
   }

   private static boolean isValidSupportBlock(Block block) {
      return block.blockMaterial.isOpaque() && block.isFullCube() || block == Blocks.glowstone || block instanceof BlockSlab || block instanceof BlockStairs;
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
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      this.setBounds(iBlockAccess.getBlockState(blockPos));
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState()
         .withProperty(FACING, getFacing(n))
         .withProperty(OPEN, (n & 4) != 0)
         .withProperty(HALF, (n & 8) == 0 ? BlockTrapDoor.DoorHalf.BOTTOM : BlockTrapDoor.DoorHalf.TOP);
   }

   public static enum DoorHalf implements IStringSerializable {
      TOP("top"),
      BOTTOM("bottom");

      private final String name2;

      @Override
      public String getName() {
         return this.name2;
      }

      public String toString() {
         return this.name2;
      }

      private DoorHalf(String name2) {
         this.name2 = name2;
      }
   }
}
