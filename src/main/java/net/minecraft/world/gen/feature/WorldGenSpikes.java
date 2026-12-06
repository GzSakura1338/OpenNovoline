package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class WorldGenSpikes extends WorldGenerator {
   private Block baseBlockRequired;

   public WorldGenSpikes(Block baseBlockRequired) {
      this.baseBlockRequired = baseBlockRequired;
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      if (world.isAirBlock(blockPos) && world.getBlockState(blockPos.down()).getBlock() == this.baseBlockRequired) {
         int n = random.nextInt(32) + 6;
         int n2 = random.nextInt(4) + 1;
         BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

         for (int i = blockPos.getX() - n2; i <= blockPos.getX() + n2; i++) {
            for (int j = blockPos.getZ() - n2; j <= blockPos.getZ() + n2; j++) {
               int n3 = i - blockPos.getX();
               int n4 = j - blockPos.getZ();
               if (n3 * n3 + n4 * n4 <= n2 * n2 + 1
                  && world.getBlockState(mutableBlockPos.set(i, blockPos.getY() - 1, j)).getBlock() != this.baseBlockRequired) {
                  return false;
               }
            }
         }

         for (int k = blockPos.getY(); k < blockPos.getY() + n && k < 256; k++) {
            for (int l = blockPos.getX() - n2; l <= blockPos.getX() + n2; l++) {
               for (int m = blockPos.getZ() - n2; m <= blockPos.getZ() + n2; m++) {
                  int n5 = l - blockPos.getX();
                  int n6 = m - blockPos.getZ();
                  if (n5 * n5 + n6 * n6 <= n2 * n2 + 1) {
                     world.setBlockState(new BlockPos(l, k, m), Blocks.obsidian.getDefaultState(), 2);
                  }
               }
            }
         }

         EntityEnderCrystal entityEnderCrystal = new EntityEnderCrystal(world);
         entityEnderCrystal.setLocationAndAngles(blockPos.getX() + 0.5F, blockPos.getY() + n, blockPos.getZ() + 0.5F, random.nextFloat() * 360.0F, 0.0F);
         world.spawnEntityInWorld(entityEnderCrystal);
         world.setBlockState(blockPos.up(n), Blocks.bedrock.getDefaultState(), 2);
         return true;
      } else {
         return false;
      }
   }
}
