package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenMegaPineTree extends WorldGenHugeTrees {
   private static final IBlockState SPRUCE_LOG = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.SPRUCE);
   private static final IBlockState SPRUCE_LEAVES = Blocks.leaves
      .getDefaultState()
      .withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.SPRUCE)
      .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);
   private static final IBlockState PODZOL = Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.PODZOL);
   private boolean useBaseHeight;

   public WorldGenMegaPineTree(boolean doBlockNotify, boolean useBaseHeight) {
      super(doBlockNotify, 13, 15, SPRUCE_LOG, SPRUCE_LEAVES);
      this.useBaseHeight = useBaseHeight;
   }

   private void generateCanopy(World world, int n, int n2, int n3, int n4, Random random) {
      int n5 = random.nextInt(5) + (this.useBaseHeight ? this.baseHeight : 3);
      int n6 = 0;

      for (int i = n3 - n5; i <= n3; i++) {
         int n7 = n3 - i;
         int n8 = n4 + MathHelper.floor_float((float)n7 / n5 * 3.5F);
         this.generateLeafLayer(world, new BlockPos(n, i, n2), n8 + (n7 > 0 && n8 == n6 && (i & 1) == 0 ? 1 : 0));
         n6 = n8;
      }
   }

   @Override
   public boolean generate(World world, Random random, BlockPos blockPos) {
      int n = this.getHeight(random);
      if (!this.canGenerateTree(world, random, blockPos, n)) {
         return false;
      } else {
         this.generateCanopy(world, blockPos.getX(), blockPos.getZ(), blockPos.getY() + n, 0, random);

         for (int i = 0; i < n; i++) {
            Block block = world.getBlockState(blockPos.up(i)).getBlock();
            if (block.getMaterial() == Material.air || block.getMaterial() == Material.leaves) {
               this.setBlockAndNotifyAdequately(world, blockPos.up(i), this.woodMetadata);
            }

            if (i < n - 1) {
               block = world.getBlockState(blockPos.add(1, i, 0)).getBlock();
               if (block.getMaterial() == Material.air || block.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(world, blockPos.add(1, i, 0), this.woodMetadata);
               }

               block = world.getBlockState(blockPos.add(1, i, 1)).getBlock();
               if (block.getMaterial() == Material.air || block.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(world, blockPos.add(1, i, 1), this.woodMetadata);
               }

               block = world.getBlockState(blockPos.add(0, i, 1)).getBlock();
               if (block.getMaterial() == Material.air || block.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(world, blockPos.add(0, i, 1), this.woodMetadata);
               }
            }
         }

         return true;
      }
   }

   private void placePodzol(World world, BlockPos blockPos) {
      for (int i = 2; i >= -3; i--) {
         BlockPos blockPos2 = blockPos.up(i);
         Block block = world.getBlockState(blockPos2).getBlock();
         if (block == Blocks.grass || block == Blocks.dirt) {
            this.setBlockAndNotifyAdequately(world, blockPos2, PODZOL);
            break;
         }

         if (block.getMaterial() != Material.air && i < 0) {
            break;
         }
      }
   }

   @Override
   public void generateExtraTreeFeatures(World world, Random random, BlockPos blockPos) {
      this.generatePodzolPatch(world, blockPos.west().north());
      this.generatePodzolPatch(world, blockPos.east(2).north());
      this.generatePodzolPatch(world, blockPos.west().south(2));
      this.generatePodzolPatch(world, blockPos.east(2).south(2));

      for (int i = 0; i < 5; i++) {
         int n = random.nextInt(64);
         int n2 = n % 8;
         int n3 = n / 8;
         if (n2 == 0 || n2 == 7 || n3 == 0 || n3 == 7) {
            this.generatePodzolPatch(world, blockPos.add(-3 + n2, 0, -3 + n3));
         }
      }
   }

   private void generatePodzolPatch(World world, BlockPos blockPos) {
      for (int i = -2; i <= 2; i++) {
         for (int j = -2; j <= 2; j++) {
            if (Math.abs(i) != 2 || Math.abs(j) != 2) {
               this.placePodzol(world, blockPos.add(i, 0, j));
            }
         }
      }
   }
}
