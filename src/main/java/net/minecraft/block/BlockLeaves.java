package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

public abstract class BlockLeaves extends BlockLeavesBase {
   public static final PropertyBool DECAYABLE = PropertyBool.create("decayable");
   public static final PropertyBool CHECK_DECAY = PropertyBool.create("check_decay");
   public boolean isTransparent;
   public int iconIndex;
   public int[] surroundings;

   @Override
   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
      if (!world.isRemote) {
         int n2 = this.getSaplingDropChance(iBlockState);
         if (n > 0) {
            n2 -= 2 << n;
            if (n2 < 10) {
               n2 = 10;
            }
         }

         if (world.rand.nextInt(n2) == 0) {
            Item item = this.getItemDropped(iBlockState, world.rand, n);
            Block.spawnAsEntity(world, blockPos, new ItemStack(item, 1, this.damageDropped(iBlockState)));
         }

         n2 = 200;
         if (n > 0) {
            n2 -= 10 << n;
            if (n2 < 40) {
               n2 = 40;
            }
         }

         this.dropApple(world, blockPos, iBlockState, n2);
      }
   }

   public abstract BlockPlanks.EnumType getWoodType(int n);

   public void setGraphicsLevel(boolean flag) {
      this.isTransparent = flag;
      this.fancyGraphics = flag;
      this.iconIndex = flag ? 0 : 1;
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Item.getItemFromBlock(Blocks.sapling);
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      int n = blockPos.getX();
      int n2 = blockPos.getY();
      int n3 = blockPos.getZ();
      if (world.isAreaLoaded(new BlockPos(n - 2, n2 - 2, n3 - 2), new BlockPos(n + 2, n2 + 2, n3 + 2))) {
         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               for (int k = -1; k <= 1; k++) {
                  BlockPos blockPos2 = blockPos.add(i, j, k);
                  IBlockState iBlockState2 = world.getBlockState(blockPos2);
                  if (iBlockState2.getBlock().getMaterial() == Material.leaves && !(Boolean)iBlockState2.getValue(CHECK_DECAY)) {
                     world.setBlockState(blockPos2, iBlockState2.withProperty(CHECK_DECAY, Boolean.TRUE), 4);
                  }
               }
            }
         }
      }
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (!world.isRemote && (Boolean)iBlockState.getValue(CHECK_DECAY) && (Boolean)iBlockState.getValue(DECAYABLE)) {
         int n = blockPos.getX();
         int n2 = blockPos.getY();
         int n3 = blockPos.getZ();
         if (this.surroundings == null) {
            this.surroundings = new int[32768];
         }

         if (world.isAreaLoaded(new BlockPos(n - 5, n2 - 5, n3 - 5), new BlockPos(n + 5, n2 + 5, n3 + 5))) {
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int i = -4; i <= 4; i++) {
               for (int j = -4; j <= 4; j++) {
                  for (int k = -4; k <= 4; k++) {
                     Block block = world.getBlockState(mutableBlockPos.set(n + i, n2 + j, n3 + k)).getBlock();
                     if (block != Blocks.log && block != Blocks.log2) {
                        if (block.getMaterial() == Material.leaves) {
                           this.surroundings[(i + 16) * 1024 + (j + 16) * 32 + k + 16] = -2;
                        } else {
                           this.surroundings[(i + 16) * 1024 + (j + 16) * 32 + k + 16] = -1;
                        }
                     } else {
                        this.surroundings[(i + 16) * 1024 + (j + 16) * 32 + k + 16] = 0;
                     }
                  }
               }
            }

            for (int l = 1; l <= 4; l++) {
               for (int m = -4; m <= 4; m++) {
                  for (int index = -4; index <= 4; index++) {
                     for (int index2 = -4; index2 <= 4; index2++) {
                        if (this.surroundings[(m + 16) * 1024 + (index + 16) * 32 + index2 + 16] == l - 1) {
                           if (this.surroundings[(m + 16 - 1) * 1024 + (index + 16) * 32 + index2 + 16] == -2) {
                              this.surroundings[(m + 16 - 1) * 1024 + (index + 16) * 32 + index2 + 16] = l;
                           }

                           if (this.surroundings[(m + 16 + 1) * 1024 + (index + 16) * 32 + index2 + 16] == -2) {
                              this.surroundings[(m + 16 + 1) * 1024 + (index + 16) * 32 + index2 + 16] = l;
                           }

                           if (this.surroundings[(m + 16) * 1024 + (index + 16 - 1) * 32 + index2 + 16] == -2) {
                              this.surroundings[(m + 16) * 1024 + (index + 16 - 1) * 32 + index2 + 16] = l;
                           }

                           if (this.surroundings[(m + 16) * 1024 + (index + 16 + 1) * 32 + index2 + 16] == -2) {
                              this.surroundings[(m + 16) * 1024 + (index + 16 + 1) * 32 + index2 + 16] = l;
                           }

                           if (this.surroundings[(m + 16) * 1024 + (index + 16) * 32 + index2 + 16 - 1] == -2) {
                              this.surroundings[(m + 16) * 1024 + (index + 16) * 32 + index2 + 16 - 1] = l;
                           }

                           if (this.surroundings[(m + 16) * 1024 + (index + 16) * 32 + index2 + 16 + 1] == -2) {
                              this.surroundings[(m + 16) * 1024 + (index + 16) * 32 + index2 + 16 + 1] = l;
                           }
                        }
                     }
                  }
               }
            }
         }

         int n4 = this.surroundings[16912];
         if (n4 >= 0) {
            world.setBlockState(blockPos, iBlockState.withProperty(CHECK_DECAY, Boolean.FALSE), 4);
         } else {
            this.destroy(world, blockPos);
         }
      }
   }

   @Override
   public int getRenderColor(IBlockState iBlockState) {
      return 4764952;
   }

   @Override
   public int quantityDropped(Random random) {
      return random.nextInt(20) == 0 ? 1 : 0;
   }

   @Override
   public int getBlockColor() {
      return ColorizerFoliage.getFoliageColor(0.5, 1.0);
   }

   private void destroy(World world, BlockPos blockPos) {
      this.dropBlockAsItem(world, blockPos, world.getBlockState(blockPos), 0);
      world.setBlockToAir(blockPos);
   }

   public int getSaplingDropChance(IBlockState iBlockState) {
      return 20;
   }

   @Override
   public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
      return BiomeColorHelper.getFoliageColorAtPos(iBlockAccess, blockPos);
   }

   public BlockLeaves() {
      super(Material.leaves, false);
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setHardness(0.2F);
      this.setLightOpacity(1);
      this.setStepSound(Block.soundTypeGrass);
   }

   @Override
   public boolean isVisuallyOpaque() {
      return false;
   }

   @Override
   public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (world.isRainingAt(blockPos.up()) && !World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && random.nextInt(15) == 1) {
         double d = blockPos.getX() + random.nextFloat();
         double d2 = blockPos.getY() - 0.05;
         double d3 = blockPos.getZ() + random.nextFloat();
         world.spawnParticle(EnumParticleTypes.DRIP_WATER, d, d2, d3, 0.0, 0.0, 0.0);
      }
   }

   public void dropApple(World world, BlockPos blockPos, IBlockState iBlockState, int n) {
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return this.isTransparent ? EnumWorldBlockLayer.CUTOUT_MIPPED : EnumWorldBlockLayer.SOLID;
   }

   @Override
   public boolean isOpaqueCube() {
      return !this.fancyGraphics;
   }
}
