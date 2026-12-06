package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;

public class BlockMushroom extends BlockBush implements IGrowable {
   @Override
   public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag) {
      return true;
   }

   @Override
   public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      this.generateBigMushroom(world, blockPos, iBlockState, random);
   }

   @Override
   public boolean canPlaceBlockOn(Block block) {
      return block.isFullBlock();
   }

   @Override
   public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      return random.nextFloat() < 0.4;
   }

   @Override
   public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
         IBlockState iBlockState2 = world.getBlockState(blockPos.down());
         return iBlockState2.getBlock() == Blocks.mycelium
            || iBlockState2.getBlock() == Blocks.dirt && iBlockState2.getValue(BlockDirt.VARIANT) == BlockDirt.DirtType.PODZOL
            || world.getLight(blockPos) < 13 && this.canPlaceBlockOn(iBlockState2.getBlock());
      } else {
         return false;
      }
   }

   public boolean generateBigMushroom(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      world.setBlockToAir(blockPos);
      WorldGenBigMushroom worldGenBigMushroom = null;
      if (this == Blocks.brown_mushroom) {
         worldGenBigMushroom = new WorldGenBigMushroom(Blocks.brown_mushroom_block);
      } else if (this == Blocks.red_mushroom) {
         worldGenBigMushroom = new WorldGenBigMushroom(Blocks.red_mushroom_block);
      }

      if (worldGenBigMushroom != null && worldGenBigMushroom.generate(world, random, blockPos)) {
         return true;
      } else {
         world.setBlockState(blockPos, iBlockState, 3);
         return false;
      }
   }

   public BlockMushroom() {
      this.setBlockBounds(0.3F, 0.0F, 0.3F, 0.7F, 0.4F, 0.7F);
      this.setTickRandomly(true);
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (random.nextInt(25) == 0) {
         int n = 5;

         for (BlockPos blockPos2 : BlockPos.getAllInBoxMutable(blockPos.add(-4, -1, -4), blockPos.add(4, 1, 4))) {
            if (world.getBlockState(blockPos2).getBlock() == this) {
               if (--n <= 0) {
                  return;
               }
            }
         }

         BlockPos blockPos3 = blockPos.add(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);

         for (int i = 0; i < 4; i++) {
            if (world.isAirBlock(blockPos3) && this.canBlockStay(world, blockPos3, this.getDefaultState())) {
               blockPos = blockPos3;
            }

            blockPos3 = blockPos.add(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
         }

         if (world.isAirBlock(blockPos3) && this.canBlockStay(world, blockPos3, this.getDefaultState())) {
            world.setBlockState(blockPos3, this.getDefaultState(), 2);
         }
      }
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return super.canPlaceBlockAt(world, blockPos) && this.canBlockStay(world, blockPos, this.getDefaultState());
   }
}
