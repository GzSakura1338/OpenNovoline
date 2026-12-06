package net.minecraft.block;

import com.google.common.base.Predicates;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockLever extends Block {
   public static final PropertyEnum<BlockLever.EnumOrientation> FACING = PropertyEnum.create(
      "facing", BlockLever.EnumOrientation.class, Predicates.alwaysTrue()
   );
   public static final PropertyBool POWERED = PropertyBool.create("powered");

   private boolean checkAndDropBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (this.canPlaceBlockAt(world, blockPos)) {
         return true;
      } else {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);
         return false;
      }
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (this.checkAndDropBlock(world, blockPos, iBlockState) && !canBePlacedOn(world, blockPos, ((BlockLever.EnumOrientation)iBlockState.getValue(FACING)).getFacing().getOpposite())
         )
       {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);
      }
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, FACING, POWERED);
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      for (EnumFacing enumFacing : EnumFacing.values()) {
         if (canBePlacedOn(world, blockPos, enumFacing)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return iBlockState.getValue(POWERED) ? 15 : 0;
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      if ((Boolean)iBlockState.getValue(POWERED)) {
         world.notifyNeighborsOfStateChange(blockPos, this);
         EnumFacing facing = ((BlockLever.EnumOrientation)iBlockState.getValue(FACING)).getFacing();
         world.notifyNeighborsOfStateChange(blockPos.offset(facing.getOpposite()), this);
      }

      super.breakBlock(world, blockPos, iBlockState);
   }

   public static boolean canBePlacedOn(World world, BlockPos blockPos, EnumFacing enumFacing) {
      return BlockButton.canBePlacedOn(world, blockPos, enumFacing);
   }

   public static int getMetadataForFacing(EnumFacing enumFacing) {
      switch (enumFacing) {
         case DOWN:
            return 0;
         case UP:
            return 5;
         case NORTH:
            return 4;
         case SOUTH:
            return 3;
         case WEST:
            return 2;
         case EAST:
            return 1;
         default:
            return -1;
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      return null;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
      return canBePlacedOn(world, blockPos, enumFacing.getOpposite());
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((BlockLever.EnumOrientation)iBlockState.getValue(FACING)).getMetadata();
      if ((Boolean)iBlockState.getValue(POWERED)) {
         n |= 8;
      }

      return n;
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      IBlockState iBlockState = this.getDefaultState().withProperty(POWERED, Boolean.FALSE);
      if (canBePlacedOn(world, blockPos, enumFacing.getOpposite())) {
         return iBlockState.withProperty(FACING, BlockLever.EnumOrientation.forFacings(enumFacing, entityLivingBase.getHorizontalFacing()));
      } else {
         for (Object object : EnumFacing.Plane.HORIZONTAL) {
            if (object != enumFacing && canBePlacedOn(world, blockPos, ((EnumFacing)object).getOpposite())) {
               return iBlockState.withProperty(FACING, BlockLever.EnumOrientation.forFacings((EnumFacing)object, entityLivingBase.getHorizontalFacing()));
            }
         }

         return World.doesBlockHaveSolidTopSurface(world, blockPos.down())
            ? iBlockState.withProperty(FACING, BlockLever.EnumOrientation.forFacings(EnumFacing.UP, entityLivingBase.getHorizontalFacing()))
            : iBlockState;
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      float f = 0.1875F;
      switch ((BlockLever.EnumOrientation)iBlockAccess.getBlockState(blockPos).getValue(FACING)) {
         case EAST:
            this.setBlockBounds(0.0F, 0.2F, 0.5F - f, f * 2.0F, 0.8F, 0.5F + f);
            break;
         case WEST:
            this.setBlockBounds(1.0F - f * 2.0F, 0.2F, 0.5F - f, 1.0F, 0.8F, 0.5F + f);
            break;
         case SOUTH:
            this.setBlockBounds(0.5F - f, 0.2F, 0.0F, 0.5F + f, 0.8F, f * 2.0F);
            break;
         case NORTH:
            this.setBlockBounds(0.5F - f, 0.2F, 1.0F - f * 2.0F, 0.5F + f, 0.8F, 1.0F);
            break;
         case UP_Z:
         case UP_X:
            f = 0.25F;
            this.setBlockBounds(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, 0.6F, 0.5F + f);
            break;
         case DOWN_X:
         case DOWN_Z:
            f = 0.25F;
            this.setBlockBounds(0.5F - f, 0.4F, 0.5F - f, 0.5F + f, 1.0F, 0.5F + f);
      }
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(FACING, BlockLever.EnumOrientation.byMetadata(n & 7)).withProperty(POWERED, (n & 8) > 0);
   }

   @Override
   public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
      return !iBlockState.getValue(POWERED) ? 0 : (((BlockLever.EnumOrientation)iBlockState.getValue(FACING)).getFacing() == enumFacing ? 15 : 0);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public BlockLever() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, BlockLever.EnumOrientation.NORTH).withProperty(POWERED, Boolean.FALSE));
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if (!world.isRemote) {
         iBlockState = iBlockState.cycleProperty(POWERED);
         world.setBlockState(blockPos, iBlockState, 3);
         world.playSoundEffect(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, iBlockState.getValue(POWERED) ? 0.6F : 0.5F);
         world.notifyNeighborsOfStateChange(blockPos, this);
         EnumFacing facing = ((BlockLever.EnumOrientation)iBlockState.getValue(FACING)).getFacing();
         world.notifyNeighborsOfStateChange(blockPos.offset(facing.getOpposite()), this);
      }

      return true;
   }

   public static enum EnumOrientation implements IStringSerializable {
      DOWN_X(0, "down_x", EnumFacing.DOWN),
      EAST(1, "east", EnumFacing.EAST),
      WEST(2, "west", EnumFacing.WEST),
      SOUTH(3, "south", EnumFacing.SOUTH),
      NORTH(4, "north", EnumFacing.NORTH),
      UP_Z(5, "up_z", EnumFacing.UP),
      UP_X(6, "up_x", EnumFacing.UP),
      DOWN_Z(7, "down_z", EnumFacing.DOWN);

      private static final BlockLever.EnumOrientation[] META_LOOKUP = new BlockLever.EnumOrientation[values().length];
      private final String name2;
      private final EnumFacing facing;
      private final int meta;

      private EnumOrientation(int meta, String name2, EnumFacing facing) {
         this.meta = meta;
         this.name2 = name2;
         this.facing = facing;
      }

      public EnumFacing getFacing() {
         return this.facing;
      }

      public int getMetadata() {
         return this.meta;
      }

      public static BlockLever.EnumOrientation byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      @Override
      public String getName() {
         return this.name2;
      }

      public static BlockLever.EnumOrientation forFacings(EnumFacing enumFacing, EnumFacing enumFacing2) {
         switch (enumFacing) {
            case DOWN:
               switch (enumFacing2.getAxis()) {
                  case X:
                     return DOWN_X;
                  case Z:
                     return DOWN_Z;
                  default:
                     throw new IllegalArgumentException("Invalid entityFacing " + enumFacing2 + " for facing " + enumFacing);
               }
            case UP:
               switch (enumFacing2.getAxis()) {
                  case X:
                     return UP_X;
                  case Z:
                     return UP_Z;
                  default:
                     throw new IllegalArgumentException("Invalid entityFacing " + enumFacing2 + " for facing " + enumFacing);
               }
            case NORTH:
               return NORTH;
            case SOUTH:
               return SOUTH;
            case WEST:
               return WEST;
            case EAST:
               return EAST;
            default:
               throw new IllegalArgumentException("Invalid facing: " + enumFacing);
         }
      }

      static {
         for (BlockLever.EnumOrientation enumOrientation : values()) {
            META_LOOKUP[enumOrientation.getMetadata()] = enumOrientation;
         }
      }

      public String toString() {
         return this.name2;
      }
   }
}
