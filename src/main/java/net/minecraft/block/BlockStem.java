package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockStem extends BlockBush implements IGrowable {
   public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 7);
   public static final PropertyDirection FACING = PropertyDirection.create("facing", new Predicate<EnumFacing>() {
      public boolean apply(EnumFacing enumFacing) {
         return enumFacing != EnumFacing.DOWN;
      }
   });
   private final Block crop;

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      super.updateTick(world, blockPos, iBlockState, random);
      if (world.getLightFromNeighbors(blockPos.up()) >= 9) {
         float f = BlockCrops.getGrowthChance(this, world, blockPos);
         if (random.nextInt((int)(25.0F / f) + 1) == 0) {
            int n = (Integer)iBlockState.getValue(AGE);
            if (n < 7) {
               iBlockState = iBlockState.withProperty(AGE, n + 1);
               world.setBlockState(blockPos, iBlockState, 2);
            } else {
               for (Object object : EnumFacing.Plane.HORIZONTAL) {
                  if (world.getBlockState(blockPos.offset((EnumFacing)object)).getBlock() == this.crop) {
                     return;
                  }
               }

               blockPos = blockPos.offset(EnumFacing.Plane.HORIZONTAL.random(random));
               Block block = world.getBlockState(blockPos.down()).getBlock();
               if (world.getBlockState(blockPos).getBlock().blockMaterial == Material.air
                  && (block == Blocks.farmland || block == Blocks.dirt || block == Blocks.grass)) {
                  world.setBlockState(blockPos, this.crop.getDefaultState());
               }
            }
         }
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(AGE);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      this.maxY = ((Integer)iBlockAccess.getBlockState(blockPos).getValue(AGE) * 2 + 2) / 16.0F;
      this.setBlockBounds(0.375F, 0.0F, 0.375F, 0.625F, (float)this.maxY, 0.625F);
   }

   @Override
   public int getRenderColor(IBlockState iBlockState) {
      if (iBlockState.getBlock() != this) {
         return super.getRenderColor(iBlockState);
      } else {
         int n = (Integer)iBlockState.getValue(AGE);
         int n2 = n * 32;
         int n3 = 255 - n * 8;
         int n4 = n * 4;
         return n2 << 16 | n3 << 8 | n4;
      }
   }

   public BlockStem(Block crop) {
      this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0).withProperty(FACING, EnumFacing.UP));
      this.crop = crop;
      this.setTickRandomly(true);
      this.setBlockBounds(0.375F, 0.0F, 0.375F, 0.625F, 0.25F, 0.625F);
      this.setCreativeTab(null);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, AGE, FACING);
   }

   @Override
   public boolean canPlaceBlockOn(Block block) {
      return block == Blocks.farmland;
   }

   @Override
   public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      return true;
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.375F, 0.0F, 0.375F, 0.625F, 0.25F, 0.625F);
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      iBlockState = iBlockState.withProperty(FACING, EnumFacing.UP);

      for (Object object : EnumFacing.Plane.HORIZONTAL) {
         if (iBlockAccess.getBlockState(blockPos.offset((EnumFacing)object)).getBlock() == this.crop) {
            iBlockState = iBlockState.withProperty(FACING, (EnumFacing)object);
            break;
         }
      }

      return iBlockState;
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return null;
   }

   @Override
   public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
      return this.getRenderColor(iBlockAccess.getBlockState(blockPos));
   }

   @Override
   public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      this.growStem(world, blockPos, iBlockState);
   }

   public void growStem(World world, BlockPos blockPos, IBlockState iBlockState) {
      int n = (Integer)iBlockState.getValue(AGE) + MathHelper.getRandomIntegerInRange(world.rand, 2, 5);
      world.setBlockState(blockPos, iBlockState.withProperty(AGE, Math.min(7, n)), 2);
   }

   @Override
   public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag) {
      return (Integer)iBlockState.getValue(AGE) != 7;
   }

   @Override
   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
      super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, n);
      if (!world.isRemote) {
         Item seedItem = this.getSeedItem();
         if (seedItem != null) {
            int n2 = (Integer)iBlockState.getValue(AGE);

            for (int i = 0; i < 3; i++) {
               if (world.rand.nextInt(15) <= n2) {
                  Block.spawnAsEntity(world, blockPos, new ItemStack(seedItem));
               }
            }
         }
      }
   }

   public Item getSeedItem() {
      return this.crop == Blocks.pumpkin ? Items.pumpkin_seeds : (this.crop == Blocks.melon_block ? Items.melon_seeds : null);
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return this.getSeedItem();
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(AGE, n);
   }
}
