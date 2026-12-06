package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockStaticLiquid extends BlockLiquid {
   public BlockStaticLiquid(Material material) {
      super(material);
      this.setTickRandomly(false);
      if (material == Material.lava) {
         this.setTickRandomly(true);
      }
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (this.blockMaterial == Material.lava && world.getGameRules().getBoolean("doFireTick")) {
         int n = random.nextInt(3);
         if (n > 0) {
            BlockPos blockPos2 = blockPos;

            for (int i = 0; i < n; i++) {
               blockPos2 = blockPos2.add(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
               Block block = world.getBlockState(blockPos2).getBlock();
               if (block.blockMaterial == Material.air) {
                  if (this.isSurroundingBlockFlammable(world, blockPos2)) {
                     world.setBlockState(blockPos2, Blocks.fire.getDefaultState());
                     return;
                  }
               } else if (block.blockMaterial.blocksMovement()) {
                  return;
               }
            }
         } else {
            for (int j = 0; j < 3; j++) {
               BlockPos blockPos3 = blockPos.add(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
               if (world.isAirBlock(blockPos3.up()) && this.getCanBlockBurn(world, blockPos3)) {
                  world.setBlockState(blockPos3.up(), Blocks.fire.getDefaultState());
               }
            }
         }
      }
   }

   private void updateLiquid(World world, BlockPos blockPos, IBlockState iBlockState) {
      BlockDynamicLiquid blockDynamicLiquid = BlockLiquid.getFlowingBlock(this.blockMaterial);
      world.setBlockState(blockPos, blockDynamicLiquid.getDefaultState().withProperty(BlockLiquid.LEVEL, iBlockState.getValue(BlockLiquid.LEVEL)), 2);
      world.scheduleUpdate(blockPos, blockDynamicLiquid, this.tickRate(world));
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!this.checkForMixing(world, blockPos, iBlockState)) {
         this.updateLiquid(world, blockPos, iBlockState);
      }
   }

   private boolean getCanBlockBurn(World world, BlockPos blockPos) {
      return world.getBlockState(blockPos).getBlock().getMaterial().getCanBurn();
   }

   public boolean isSurroundingBlockFlammable(World world, BlockPos blockPos) {
      for (EnumFacing enumFacing : EnumFacing.values()) {
         if (this.getCanBlockBurn(world, blockPos.offset(enumFacing))) {
            return true;
         }
      }

      return false;
   }
}
