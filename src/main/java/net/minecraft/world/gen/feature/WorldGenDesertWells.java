package net.minecraft.world.gen.feature;

import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.BlockSand;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStoneSlab;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockStateHelper;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class WorldGenDesertWells extends WorldGenerator {
   private static final BlockStateHelper SAND_MATCHER = BlockStateHelper.forBlock(Blocks.sand)
      .where(BlockSand.VARIANT, Predicates.equalTo(BlockSand.EnumType.SAND));
   private final IBlockState sandstoneSlabState = Blocks.stone_slab
      .getDefaultState()
      .withProperty(BlockStoneSlab.VARIANT, BlockStoneSlab.EnumType.SAND)
      .withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.BOTTOM);
   private final IBlockState waterState;
   private final IBlockState sandstoneState = Blocks.sandstone.getDefaultState();

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      while (world.isAirBlock(blockPos) && blockPos.getY() > 2) {
         blockPos = blockPos.down();
      }

      if (!SAND_MATCHER.apply(world.getBlockState(blockPos))) {
         return false;
      } else {
         for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
               if (world.isAirBlock(blockPos.add(i, -1, j)) && world.isAirBlock(blockPos.add(i, -2, j))) {
                  return false;
               }
            }
         }

         for (int k = -1; k <= 0; k++) {
            for (int l = -2; l <= 2; l++) {
               for (int m = -2; m <= 2; m++) {
                  world.setBlockState(blockPos.add(l, k, m), this.sandstoneState, 2);
               }
            }
         }

         world.setBlockState(blockPos, this.waterState, 2);

         for (Object object : EnumFacing.Plane.HORIZONTAL) {
            world.setBlockState(blockPos.offset((EnumFacing)object), this.waterState, 2);
         }

         for (int index = -2; index <= 2; index++) {
            for (int index2 = -2; index2 <= 2; index2++) {
               if (index == -2 || index == 2 || index2 == -2 || index2 == 2) {
                  world.setBlockState(blockPos.add(index, 1, index2), this.sandstoneState, 2);
               }
            }
         }

         world.setBlockState(blockPos.add(2, 1, 0), this.sandstoneSlabState, 2);
         world.setBlockState(blockPos.add(-2, 1, 0), this.sandstoneSlabState, 2);
         world.setBlockState(blockPos.add(0, 1, 2), this.sandstoneSlabState, 2);
         world.setBlockState(blockPos.add(0, 1, -2), this.sandstoneSlabState, 2);

         for (int index3 = -1; index3 <= 1; index3++) {
            for (int index4 = -1; index4 <= 1; index4++) {
               if (index3 == 0 && index4 == 0) {
                  world.setBlockState(blockPos.add(index3, 4, index4), this.sandstoneState, 2);
               } else {
                  world.setBlockState(blockPos.add(index3, 4, index4), this.sandstoneSlabState, 2);
               }
            }
         }

         for (int index5 = 1; index5 <= 3; index5++) {
            world.setBlockState(blockPos.add(-1, index5, -1), this.sandstoneState, 2);
            world.setBlockState(blockPos.add(-1, index5, 1), this.sandstoneState, 2);
            world.setBlockState(blockPos.add(1, index5, -1), this.sandstoneState, 2);
            world.setBlockState(blockPos.add(1, index5, 1), this.sandstoneState, 2);
         }

         return true;
      }
   }

   public WorldGenDesertWells() {
      this.waterState = Blocks.flowing_water.getDefaultState();
   }
}
