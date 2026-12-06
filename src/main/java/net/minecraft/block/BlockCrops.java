package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockCrops extends BlockBush implements IGrowable {
   public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 7);

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return iBlockState.getValue(AGE) == 7 ? this.getCrop() : this.getSeed();
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(AGE);
   }

   @Override
   public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
      return (world.getLight(blockPos) >= 8 || world.canSeeSky(blockPos)) && this.canPlaceBlockOn(world.getBlockState(blockPos.down()).getBlock());
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return this.getSeed();
   }

   @Override
   public boolean canPlaceBlockOn(Block block) {
      return block == Blocks.farmland;
   }

   public Item getCrop() {
      return Items.wheat;
   }

   public BlockCrops() {
      this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0));
      this.setTickRandomly(true);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
      this.setCreativeTab(null);
      this.setHardness(0.0F);
      this.setStepSound(Block.soundTypeGrass);
      this.disableStats();
   }

   public Item getSeed() {
      return Items.wheat_seeds;
   }

   @Override
   public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag) {
      return (Integer)iBlockState.getValue(AGE) < 7;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, AGE);
   }

   @Override
   public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      return true;
   }

   @Override
   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
      super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, 0);
      if (!world.isRemote) {
         int n2 = (Integer)iBlockState.getValue(AGE);
         if (n2 >= 7) {
            int n3 = 3 + n;

            for (int i = 0; i < n3; i++) {
               if (world.rand.nextInt(15) <= n2) {
                  Block.spawnAsEntity(world, blockPos, new ItemStack(this.getSeed(), 1, 0));
               }
            }
         }
      }
   }

   public static float getGrowthChance(Block block, World world, BlockPos blockPos) {
      float f = 1.0F;
      BlockPos blockPos2 = blockPos.down();

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            float f2 = 0.0F;
            IBlockState iBlockState = world.getBlockState(blockPos2.add(i, 0, j));
            if (iBlockState.getBlock() == Blocks.farmland) {
               f2 = 1.0F;
               if ((Integer)iBlockState.getValue(BlockFarmland.MOISTURE) > 0) {
                  f2 = 3.0F;
               }
            }

            if (i != 0 || j != 0) {
               f2 /= 4.0F;
            }

            f += f2;
         }
      }

      BlockPos blockPos3 = blockPos.north();
      BlockPos blockPos4 = blockPos.south();
      BlockPos blockPos5 = blockPos.west();
      BlockPos blockPos6 = blockPos.east();
      boolean flag = block == world.getBlockState(blockPos5).getBlock() || block == world.getBlockState(blockPos6).getBlock();
      boolean flag2 = block == world.getBlockState(blockPos3).getBlock() || block == world.getBlockState(blockPos4).getBlock();
      if (flag && flag2) {
         f /= 2.0F;
      } else {
         boolean flag3 = block == world.getBlockState(blockPos5.north()).getBlock()
            || block == world.getBlockState(blockPos6.north()).getBlock()
            || block == world.getBlockState(blockPos6.south()).getBlock()
            || block == world.getBlockState(blockPos5.south()).getBlock();
         if (flag3) {
            f /= 2.0F;
         }
      }

      return f;
   }

   public void grow(World world, BlockPos blockPos, IBlockState iBlockState) {
      int n = (Integer)iBlockState.getValue(AGE) + MathHelper.getRandomIntegerInRange(world.rand, 2, 5);
      if (n > 7) {
         n = 7;
      }

      world.setBlockState(blockPos, iBlockState.withProperty(AGE, n), 2);
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      super.updateTick(world, blockPos, iBlockState, random);
      if (world.getLightFromNeighbors(blockPos.up()) >= 9) {
         int n = (Integer)iBlockState.getValue(AGE);
         if (n < 7) {
            float f = getGrowthChance(this, world, blockPos);
            if (random.nextInt((int)(25.0F / f) + 1) == 0) {
               world.setBlockState(blockPos, iBlockState.withProperty(AGE, n + 1), 2);
            }
         }
      }
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(AGE, n);
   }

   @Override
   public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      this.grow(world, blockPos, iBlockState);
   }
}
