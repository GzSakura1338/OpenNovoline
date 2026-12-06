package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockFenceGate extends BlockDirectional {
   public static final PropertyBool OPEN = PropertyBool.create("open");
   public static final PropertyBool POWERED = PropertyBool.create("powered");
   public static final PropertyBool IN_WALL = PropertyBool.create("in_wall");

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return true;
   }

   public BlockFenceGate(BlockPlanks.EnumType enumType) {
      super(Material.wood, enumType.getMapColor());
      this.setDefaultState(
         this.blockState.getBaseState().withProperty(OPEN, Boolean.FALSE).withProperty(POWERED, Boolean.FALSE).withProperty(IN_WALL, Boolean.FALSE)
      );
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if ((Boolean)iBlockState.getValue(OPEN)) {
         iBlockState = iBlockState.withProperty(OPEN, Boolean.FALSE);
      } else {
         EnumFacing enumFacing2 = EnumFacing.getHorizontal(MathHelper.floor_double(entityPlayer.rotationYaw / 90.0 + 0.5) & 3);
         if (iBlockState.getValue(BlockDirectional.FACING) == enumFacing2.getOpposite()) {
            iBlockState = iBlockState.withProperty(BlockDirectional.FACING, enumFacing2);
         }

         iBlockState = iBlockState.withProperty(OPEN, Boolean.TRUE);
      }

      world.setBlockState(blockPos, iBlockState, 2);
      world.playAuxSFXAtEntity(entityPlayer, iBlockState.getValue(OPEN) ? 1003 : 1006, blockPos, 0);
      return true;
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!world.isRemote) {
         boolean flag = world.isBlockPowered(blockPos);
         if (flag || block.canProvidePower()) {
            if (flag && !(Boolean)iBlockState.getValue(OPEN) && !(Boolean)iBlockState.getValue(POWERED)) {
               world.setBlockState(blockPos, iBlockState.withProperty(OPEN, Boolean.TRUE).withProperty(POWERED, Boolean.TRUE), 2);
               world.playAuxSFXAtEntity(null, 1003, blockPos, 0);
            } else if (!flag && (Boolean)iBlockState.getValue(OPEN) && (Boolean)iBlockState.getValue(POWERED)) {
               world.setBlockState(blockPos, iBlockState.withProperty(OPEN, Boolean.FALSE).withProperty(POWERED, Boolean.FALSE), 2);
               world.playAuxSFXAtEntity(null, 1006, blockPos, 0);
            } else if (flag != (Boolean)iBlockState.getValue(POWERED)) {
               world.setBlockState(blockPos, iBlockState.withProperty(POWERED, flag), 2);
            }
         }
      }
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return this.getDefaultState()
         .withProperty(BlockDirectional.FACING, entityLivingBase.getHorizontalFacing())
         .withProperty(OPEN, Boolean.FALSE)
         .withProperty(POWERED, Boolean.FALSE)
         .withProperty(IN_WALL, Boolean.FALSE);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, BlockDirectional.FACING, OPEN, POWERED, IN_WALL);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getHorizontalIndex();
      if ((Boolean)iBlockState.getValue(POWERED)) {
         n |= 8;
      }

      if ((Boolean)iBlockState.getValue(OPEN)) {
         n |= 4;
      }

      return n;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      EnumFacing.Axis axis = ((EnumFacing)iBlockAccess.getBlockState(blockPos).getValue(BlockDirectional.FACING)).getAxis();
      if (axis == EnumFacing.Axis.Z) {
         this.setBlockBounds(0.0F, 0.0F, 0.375F, 1.0F, 1.0F, 0.625F);
      } else {
         this.setBlockBounds(0.375F, 0.0F, 0.0F, 0.625F, 1.0F, 1.0F);
      }
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      if ((Boolean)iBlockState.getValue(OPEN)) {
         return null;
      } else {
         EnumFacing.Axis axis = ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getAxis();
         return axis == EnumFacing.Axis.Z
            ? new AxisAlignedBB(blockPos.getX(), blockPos.getY(), blockPos.getZ() + 0.375F, blockPos.getX() + 1, blockPos.getY() + 1.5F, blockPos.getZ() + 0.625F)
            : new AxisAlignedBB(blockPos.getX() + 0.375F, blockPos.getY(), blockPos.getZ(), blockPos.getX() + 0.625F, blockPos.getY() + 1.5F, blockPos.getZ() + 1);
      }
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState()
         .withProperty(BlockDirectional.FACING, EnumFacing.getHorizontal(n))
         .withProperty(OPEN, (n & 4) != 0)
         .withProperty(POWERED, (n & 8) != 0);
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return world.getBlockState(blockPos.down()).getBlock().getMaterial().isSolid() && super.canPlaceBlockAt(world, blockPos);
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      EnumFacing.Axis axis = ((EnumFacing)iBlockState.getValue(BlockDirectional.FACING)).getAxis();
      if (axis == EnumFacing.Axis.Z
            && (iBlockAccess.getBlockState(blockPos.west()).getBlock() == Blocks.cobblestone_wall || iBlockAccess.getBlockState(blockPos.east()).getBlock() == Blocks.cobblestone_wall)
         || axis == EnumFacing.Axis.X
            && (
               iBlockAccess.getBlockState(blockPos.north()).getBlock() == Blocks.cobblestone_wall || iBlockAccess.getBlockState(blockPos.south()).getBlock() == Blocks.cobblestone_wall
            )) {
         iBlockState = iBlockState.withProperty(IN_WALL, Boolean.TRUE);
      }

      return iBlockState;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return (Boolean)iBlockAccess.getBlockState(blockPos).getValue(OPEN);
   }
}
