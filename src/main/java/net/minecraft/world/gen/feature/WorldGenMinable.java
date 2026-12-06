package net.minecraft.world.gen.feature;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockHelper;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenMinable extends WorldGenerator {
   private final int numberOfBlocks;
   private final Predicate<IBlockState> predicate;
   private final IBlockState oreBlock;

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      float f = random.nextFloat() * (float) Math.PI;
      double d = blockPos.getX() + 8 + MathHelper.sin(f) * this.numberOfBlocks / 8.0F;
      double d2 = blockPos.getX() + 8 - MathHelper.sin(f) * this.numberOfBlocks / 8.0F;
      double d3 = blockPos.getZ() + 8 + MathHelper.cos(f) * this.numberOfBlocks / 8.0F;
      double d4 = blockPos.getZ() + 8 - MathHelper.cos(f) * this.numberOfBlocks / 8.0F;
      double d5 = blockPos.getY() + random.nextInt(3) - 2;
      double d6 = blockPos.getY() + random.nextInt(3) - 2;

      for (int i = 0; i < this.numberOfBlocks; i++) {
         float f2 = (float)i / this.numberOfBlocks;
         double d7 = d + (d2 - d) * f2;
         double d8 = d5 + (d6 - d5) * f2;
         double d9 = d3 + (d4 - d3) * f2;
         double d10 = random.nextDouble() * this.numberOfBlocks / 16.0;
         double d11 = (MathHelper.sin((float) Math.PI * f2) + 1.0F) * d10 + 1.0;
         double d12 = (MathHelper.sin((float) Math.PI * f2) + 1.0F) * d10 + 1.0;
         int n = MathHelper.floor_double(d7 - d11 / 2.0);
         int n2 = MathHelper.floor_double(d8 - d12 / 2.0);
         int n3 = MathHelper.floor_double(d9 - d11 / 2.0);
         int n4 = MathHelper.floor_double(d7 + d11 / 2.0);
         int n5 = MathHelper.floor_double(d8 + d12 / 2.0);
         int n6 = MathHelper.floor_double(d9 + d11 / 2.0);

         for (int j = n; j <= n4; j++) {
            double d13 = (j + 0.5 - d7) / (d11 / 2.0);
            if (d13 * d13 < 1.0) {
               for (int k = n2; k <= n5; k++) {
                  double d14 = (k + 0.5 - d8) / (d12 / 2.0);
                  if (d13 * d13 + d14 * d14 < 1.0) {
                     for (int l = n3; l <= n6; l++) {
                        double d15 = (l + 0.5 - d9) / (d11 / 2.0);
                        if (d13 * d13 + d14 * d14 + d15 * d15 < 1.0) {
                           BlockPos blockPos2 = new BlockPos(j, k, l);
                           if (this.predicate.apply(world.getBlockState(blockPos2))) {
                              world.setBlockState(blockPos2, this.oreBlock, 2);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return true;
   }

   public WorldGenMinable(IBlockState oreBlock, int numberOfBlocks, Predicate<IBlockState> predicate) {
      this.oreBlock = oreBlock;
      this.numberOfBlocks = numberOfBlocks;
      this.predicate = predicate;
   }

   public WorldGenMinable(IBlockState oreBlock, int numberOfBlocks) {
      this(oreBlock, numberOfBlocks, BlockHelper.forBlock(Blocks.stone));
   }
}
