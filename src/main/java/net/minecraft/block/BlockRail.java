package net.minecraft.block;

import com.google.common.base.Predicates;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockRail extends BlockRailBase {
   public static final PropertyEnum<BlockRailBase.EnumRailDirection> SHAPE = PropertyEnum.create(
      "shape", BlockRailBase.EnumRailDirection.class, Predicates.alwaysTrue()
   );

   public BlockRail() {
      super(false);
      this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, BlockRailBase.EnumRailDirection.NORTH_SOUTH));
   }

   @Override
   public IProperty<BlockRailBase.EnumRailDirection> getShapeProperty() {
      return SHAPE;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(SHAPE, BlockRailBase.EnumRailDirection.byMetadata(n));
   }

   @Override
   public void onNeighborChangedInternal(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (block.canProvidePower() && new BlockRailBase.Rail(world, blockPos, iBlockState).countAdjacentRails() == 3) {
         this.getStateForPlacement(world, blockPos, iBlockState, false);
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockRailBase.EnumRailDirection)iBlockState.getValue(SHAPE)).getMetadata();
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, SHAPE);
   }
}
