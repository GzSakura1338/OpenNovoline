package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;

public class BlockBreakable extends Block {
   private final boolean ignoreSimilarity;

   public BlockBreakable(Material material, boolean ignoreSimilarity, MapColor blockMapColor) {
      super(material, blockMapColor);
      this.ignoreSimilarity = ignoreSimilarity;
   }

   public BlockBreakable(Material material, boolean ignoreSimilarity) {
      this(material, ignoreSimilarity, material.getMaterialMapColor());
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      if (this == Blocks.glass || this == Blocks.stained_glass) {
         if (iBlockAccess.getBlockState(blockPos.offset(enumFacing.getOpposite())) != iBlockState) {
            return true;
         }

         if (block == this) {
            return false;
         }
      }

      return (this.ignoreSimilarity || block != this) && super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }
}
