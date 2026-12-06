package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenHellLava extends WorldGenerator {
   private final boolean insideRock;
   private final Block block;

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      if (world.getBlockState(blockPos.up()).getBlock() != Blocks.netherrack) {
         return false;
      } else if (world.getBlockState(blockPos).getBlock().getMaterial() != Material.air && world.getBlockState(blockPos).getBlock() != Blocks.netherrack) {
         return false;
      } else {
         int n = 0;
         if (world.getBlockState(blockPos.west()).getBlock() == Blocks.netherrack) {
            n++;
         }

         if (world.getBlockState(blockPos.east()).getBlock() == Blocks.netherrack) {
            n++;
         }

         if (world.getBlockState(blockPos.north()).getBlock() == Blocks.netherrack) {
            n++;
         }

         if (world.getBlockState(blockPos.south()).getBlock() == Blocks.netherrack) {
            n++;
         }

         if (world.getBlockState(blockPos.down()).getBlock() == Blocks.netherrack) {
            n++;
         }

         int n2 = 0;
         if (world.isAirBlock(blockPos.west())) {
            n2++;
         }

         if (world.isAirBlock(blockPos.east())) {
            n2++;
         }

         if (world.isAirBlock(blockPos.north())) {
            n2++;
         }

         if (world.isAirBlock(blockPos.south())) {
            n2++;
         }

         if (world.isAirBlock(blockPos.down())) {
            n2++;
         }

         if (!this.insideRock && n == 4 && n2 == 1 || n == 5) {
            world.setBlockState(blockPos, this.block.getDefaultState(), 2);
            world.forceBlockUpdateTick(this.block, blockPos, random);
         }

         return true;
      }
   }

   public WorldGenHellLava(Block block, boolean insideRock) {
      this.block = block;
      this.insideRock = insideRock;
   }
}
