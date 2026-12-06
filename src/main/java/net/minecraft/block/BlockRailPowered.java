package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockRailPowered extends BlockRailBase {
   public static final PropertyEnum<BlockRailBase.EnumRailDirection> SHAPE = PropertyEnum.create(
      "shape",
      BlockRailBase.EnumRailDirection.class,
      new Predicate<BlockRailBase.EnumRailDirection>() {
         public boolean apply(BlockRailBase.EnumRailDirection enumRailDirection) {
            return enumRailDirection != BlockRailBase.EnumRailDirection.NORTH_EAST
               && enumRailDirection != BlockRailBase.EnumRailDirection.NORTH_WEST
               && enumRailDirection != BlockRailBase.EnumRailDirection.SOUTH_EAST
               && enumRailDirection != BlockRailBase.EnumRailDirection.SOUTH_WEST;
         }
      }
   );
   public static final PropertyBool POWERED = PropertyBool.create("powered");

   public boolean isConnectedToPoweredRail(World world, BlockPos blockPos, boolean flag, int n, BlockRailBase.EnumRailDirection enumRailDirection) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (iBlockState.getBlock() != this) {
         return false;
      } else {
         BlockRailBase.EnumRailDirection enumRailDirection2 = iBlockState.getValue(SHAPE);
         return (
               enumRailDirection != BlockRailBase.EnumRailDirection.EAST_WEST
                  || enumRailDirection2 != BlockRailBase.EnumRailDirection.NORTH_SOUTH
                     && enumRailDirection2 != BlockRailBase.EnumRailDirection.ASCENDING_NORTH
                     && enumRailDirection2 != BlockRailBase.EnumRailDirection.ASCENDING_SOUTH
            )
            && (
               enumRailDirection != BlockRailBase.EnumRailDirection.NORTH_SOUTH
                  || enumRailDirection2 != BlockRailBase.EnumRailDirection.EAST_WEST
                     && enumRailDirection2 != BlockRailBase.EnumRailDirection.ASCENDING_EAST
                     && enumRailDirection2 != BlockRailBase.EnumRailDirection.ASCENDING_WEST
            )
            && (Boolean)iBlockState.getValue(POWERED)
            && (world.isBlockPowered(blockPos) || this.isPoweredAlongRail(world, blockPos, iBlockState, flag, n + 1));
      }
   }

   public BlockRailPowered() {
      super(true);
      this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, BlockRailBase.EnumRailDirection.NORTH_SOUTH).withProperty(POWERED, Boolean.FALSE));
   }

   @Override
   public IProperty<BlockRailBase.EnumRailDirection> getShapeProperty() {
      return SHAPE;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, SHAPE, POWERED);
   }

   public boolean isPoweredAlongRail(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag, int n) {
      if (n >= 8) {
         return false;
      } else {
         int n2 = blockPos.getX();
         int n3 = blockPos.getY();
         int n4 = blockPos.getZ();
         boolean flag2 = true;
         BlockRailBase.EnumRailDirection enumRailDirection = iBlockState.getValue(SHAPE);
         switch (enumRailDirection) {
            case NORTH_SOUTH:
               if (flag) {
                  n4++;
               } else {
                  n4--;
               }
               break;
            case EAST_WEST:
               if (flag) {
                  n2--;
               } else {
                  n2++;
               }
               break;
            case ASCENDING_EAST:
               if (flag) {
                  n2--;
               } else {
                  n2++;
                  n3++;
                  flag2 = false;
               }

               enumRailDirection = BlockRailBase.EnumRailDirection.EAST_WEST;
               break;
            case ASCENDING_WEST:
               if (flag) {
                  n2--;
                  n3++;
                  flag2 = false;
               } else {
                  n2++;
               }

               enumRailDirection = BlockRailBase.EnumRailDirection.EAST_WEST;
               break;
            case ASCENDING_NORTH:
               if (flag) {
                  n4++;
               } else {
                  n4--;
                  n3++;
                  flag2 = false;
               }

               enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_SOUTH;
               break;
            case ASCENDING_SOUTH:
               if (flag) {
                  n4++;
                  n3++;
                  flag2 = false;
               } else {
                  n4--;
               }

               enumRailDirection = BlockRailBase.EnumRailDirection.NORTH_SOUTH;
         }

         return this.isConnectedToPoweredRail(world, new BlockPos(n2, n3, n4), flag, n, enumRailDirection)
            || flag2 && this.isConnectedToPoweredRail(world, new BlockPos(n2, n3 - 1, n4), flag, n, enumRailDirection);
      }
   }

   @Override
   public void onNeighborChangedInternal(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      boolean flag = (Boolean)iBlockState.getValue(POWERED);
      boolean flag2 = world.isBlockPowered(blockPos) || this.isPoweredAlongRail(world, blockPos, iBlockState, true, 0) || this.isPoweredAlongRail(world, blockPos, iBlockState, false, 0);
      if (flag2 != flag) {
         world.setBlockState(blockPos, iBlockState.withProperty(POWERED, flag2), 3);
         world.notifyNeighborsOfStateChange(blockPos.down(), this);
         if (((BlockRailBase.EnumRailDirection)iBlockState.getValue(SHAPE)).isAscending()) {
            world.notifyNeighborsOfStateChange(blockPos.up(), this);
         }
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((BlockRailBase.EnumRailDirection)iBlockState.getValue(SHAPE)).getMetadata();
      if ((Boolean)iBlockState.getValue(POWERED)) {
         n |= 8;
      }

      return n;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(SHAPE, BlockRailBase.EnumRailDirection.byMetadata(n & 7)).withProperty(POWERED, (n & 8) > 0);
   }
}
