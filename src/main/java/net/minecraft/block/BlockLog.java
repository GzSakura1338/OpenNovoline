package net.minecraft.block;

import com.google.common.base.Predicates;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.World;

public abstract class BlockLog extends BlockRotatedPillar {
   public static final PropertyEnum<BlockLog.EnumAxis> LOG_AXIS = PropertyEnum.create("axis", BlockLog.EnumAxis.class, Predicates.alwaysTrue());

   public BlockLog() {
      super(Material.wood);
      this.setCreativeTab(CreativeTabs.tabBlock);
      this.setHardness(2.0F);
      this.setStepSound(Block.soundTypeWood);
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return super.onBlockPlaced(world, blockPos, enumFacing, f, f2, f3, n, entityLivingBase).withProperty(LOG_AXIS, BlockLog.EnumAxis.fromFacingAxis(enumFacing.getAxis()));
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (world.isAreaLoaded(blockPos.add(-5, -5, -5), blockPos.add(5, 5, 5))) {
         for (BlockPos blockPos2 : BlockPos.getAllInBox(blockPos.add(-4, -4, -4), blockPos.add(4, 4, 4))) {
            IBlockState iBlockState2 = world.getBlockState(blockPos2);
            if (iBlockState2.getBlock().getMaterial() == Material.leaves && !(Boolean)iBlockState2.getValue(BlockLeaves.CHECK_DECAY)) {
               world.setBlockState(blockPos2, iBlockState2.withProperty(BlockLeaves.CHECK_DECAY, Boolean.TRUE), 4);
            }
         }
      }
   }

   public static enum EnumAxis implements IStringSerializable {
      X("x"),
      Y("y"),
      Z("z"),
      NONE("none");

      private final String name2;

      private EnumAxis(String name2) {
         this.name2 = name2;
      }

      public String toString() {
         return this.name2;
      }

      public static BlockLog.EnumAxis fromFacingAxis(EnumFacing.Axis axis) {
         switch (axis) {
            case X:
               return X;
            case Y:
               return Y;
            case Z:
               return Z;
            default:
               return NONE;
         }
      }

      @Override
      public String getName() {
         return this.name2;
      }
   }
}
