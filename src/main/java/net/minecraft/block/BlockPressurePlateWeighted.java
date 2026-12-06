package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockPressurePlateWeighted extends BlockBasePressurePlate {
   public static final PropertyInteger POWER = PropertyInteger.create("power", 0, 15);
   private final int maxWeight;

   public BlockPressurePlateWeighted(Material material, int maxWeight) {
      this(material, maxWeight, material.getMaterialMapColor());
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(POWER, n);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(POWER);
   }

   public BlockPressurePlateWeighted(Material material, int maxWeight, MapColor blockMapColor) {
      super(material, blockMapColor);
      this.setDefaultState(this.blockState.getBaseState().withProperty(POWER, 0));
      this.maxWeight = maxWeight;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, POWER);
   }

   @Override
   public int getRedstoneStrength(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(POWER);
   }

   @Override
   public int computeRedstoneStrength(World world, BlockPos blockPos) {
      int n = Math.min(world.getEntitiesWithinAABB(Entity.class, this.getSensitiveAABB(blockPos)).size(), this.maxWeight);
      if (n > 0) {
         float f = (float)Math.min(this.maxWeight, n) / this.maxWeight;
         return MathHelper.ceiling_float_int(f * 15.0F);
      } else {
         return 0;
      }
   }

   @Override
   public int tickRate(World world) {
      return 10;
   }

   @Override
   public IBlockState setRedstoneStrength(IBlockState iBlockState, int n) {
      return iBlockState.withProperty(POWER, n);
   }
}
