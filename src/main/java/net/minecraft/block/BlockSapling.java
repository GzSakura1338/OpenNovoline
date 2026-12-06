package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenCanopyTree;
import net.minecraft.world.gen.feature.WorldGenForest;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenMegaPineTree;
import net.minecraft.world.gen.feature.WorldGenSavannaTree;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BlockSapling extends BlockBush implements IGrowable {
   public static final PropertyEnum<BlockPlanks.EnumType> TYPE = PropertyEnum.create("type", BlockPlanks.EnumType.class, Predicates.alwaysTrue());
   public static final PropertyInteger STAGE = PropertyInteger.create("stage", 0, 1);

   @Override
   public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag) {
      return true;
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (BlockPlanks.EnumType enumType : BlockPlanks.EnumType.values()) {
         list.add(new ItemStack(item, 1, enumType.getMetadata()));
      }
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return ((BlockPlanks.EnumType)iBlockState.getValue(TYPE)).getMetadata();
   }

   @Override
   public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      this.grow(world, blockPos, iBlockState, random);
   }

   public boolean isTypeAt(World world, BlockPos blockPos, BlockPlanks.EnumType enumType) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      return iBlockState.getBlock() == this && iBlockState.getValue(TYPE) == enumType;
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal(this.getUnlocalizedName() + "." + BlockPlanks.EnumType.OAK.getUnlocalizedName() + ".name");
   }

   @Override
   public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      return world.rand.nextFloat() < 0.45;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, TYPE, STAGE);
   }

   public void grow(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if ((Integer)iBlockState.getValue(STAGE) == 0) {
         world.setBlockState(blockPos, iBlockState.cycleProperty(STAGE), 4);
      } else {
         this.generateTree(world, blockPos, iBlockState, random);
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((BlockPlanks.EnumType)iBlockState.getValue(TYPE)).getMetadata();
      return n | (Integer)iBlockState.getValue(STAGE) << 3;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(TYPE, BlockPlanks.EnumType.byMetadata(n & 7)).withProperty(STAGE, (n & 8) >> 3);
   }

   private boolean isAreaClearForGrowth(World world, BlockPos blockPos, int n, int n2, BlockPlanks.EnumType enumType) {
      return this.isTypeAt(world, blockPos.add(n, 0, n2), enumType)
         && this.isTypeAt(world, blockPos.add(n + 1, 0, n2), enumType)
         && this.isTypeAt(world, blockPos.add(n, 0, n2 + 1), enumType)
         && this.isTypeAt(world, blockPos.add(n + 1, 0, n2 + 1), enumType);
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (!world.isRemote) {
         super.updateTick(world, blockPos, iBlockState, random);
         if (world.getLightFromNeighbors(blockPos.up()) >= 9 && random.nextInt(7) == 0) {
            this.grow(world, blockPos, iBlockState, random);
         }
      }
   }

   public BlockSapling() {
      this.setDefaultState(this.blockState.getBaseState().withProperty(TYPE, BlockPlanks.EnumType.OAK).withProperty(STAGE, 0));
      this.setBlockBounds(0.099999994F, 0.0F, 0.099999994F, 0.9F, 0.8F, 0.9F);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   public void generateTree(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      Object object = random.nextInt(10) == 0 ? new WorldGenBigTree(true) : new WorldGenTrees(true);
      int n = 0;
      int n2 = 0;
      boolean flag = false;
      switch ((BlockPlanks.EnumType)iBlockState.getValue(TYPE)) {
         case SPRUCE:
            label68:
            for (n = 0; n >= -1; n--) {
               for (n2 = 0; n2 >= -1; n2--) {
                  if (this.isAreaClearForGrowth(world, blockPos, n, n2, BlockPlanks.EnumType.SPRUCE)) {
                     object = new WorldGenMegaPineTree(false, random.nextBoolean());
                     flag = true;
                     break label68;
                  }
               }
            }

            if (!flag) {
               n2 = 0;
               n = 0;
               object = new WorldGenTaiga2(true);
            }
            break;
         case BIRCH:
            object = new WorldGenForest(true, false);
            break;
         case JUNGLE:
            IBlockState iBlockState2 = Blocks.log.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.JUNGLE);
            IBlockState iBlockState3 = Blocks.leaves
               .getDefaultState()
               .withProperty(BlockOldLeaf.VARIANT, BlockPlanks.EnumType.JUNGLE)
               .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);

            label82:
            for (n = 0; n >= -1; n--) {
               for (n2 = 0; n2 >= -1; n2--) {
                  if (this.isAreaClearForGrowth(world, blockPos, n, n2, BlockPlanks.EnumType.JUNGLE)) {
                     object = new WorldGenMegaJungle(true, 10, 20, iBlockState2, iBlockState3);
                     flag = true;
                     break label82;
                  }
               }
            }

            if (!flag) {
               n2 = 0;
               n = 0;
               object = new WorldGenTrees(true, 4 + random.nextInt(7), iBlockState2, iBlockState3, false);
            }
            break;
         case ACACIA:
            object = new WorldGenSavannaTree(true);
            break;
         case DARK_OAK:
            label96:
            for (n = 0; n >= -1; n--) {
               for (n2 = 0; n2 >= -1; n2--) {
                  if (this.isAreaClearForGrowth(world, blockPos, n, n2, BlockPlanks.EnumType.DARK_OAK)) {
                     object = new WorldGenCanopyTree(true);
                     flag = true;
                     break label96;
                  }
               }
            }

            if (!flag) {
               return;
            }
         case OAK:
      }

      IBlockState defaultState = Blocks.air.getDefaultState();
      if (flag) {
         world.setBlockState(blockPos.add(n, 0, n2), defaultState, 4);
         world.setBlockState(blockPos.add(n + 1, 0, n2), defaultState, 4);
         world.setBlockState(blockPos.add(n, 0, n2 + 1), defaultState, 4);
         world.setBlockState(blockPos.add(n + 1, 0, n2 + 1), defaultState, 4);
      } else {
         world.setBlockState(blockPos, defaultState, 4);
      }

      if (!((WorldGenerator)object).generate(world, random, blockPos.add(n, 0, n2))) {
         if (flag) {
            world.setBlockState(blockPos.add(n, 0, n2), iBlockState, 4);
            world.setBlockState(blockPos.add(n + 1, 0, n2), iBlockState, 4);
            world.setBlockState(blockPos.add(n, 0, n2 + 1), iBlockState, 4);
            world.setBlockState(blockPos.add(n + 1, 0, n2 + 1), iBlockState, 4);
         } else {
            world.setBlockState(blockPos, iBlockState, 4);
         }
      }
   }
}
