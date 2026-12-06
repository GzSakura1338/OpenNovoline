package net.minecraft.block;

import wtf.novoline.module.Modules;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;
import wtf.novoline.module.Module;

public class BlockGrass extends Block implements IGrowable {
   public static final PropertyBool SNOWY = PropertyBool.create("snowy");

   @Override
   public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      BlockPos blockPos2 = blockPos.up();

      label38:
      for (int i = 0; i < 128; i++) {
         BlockPos blockPos3 = blockPos2;

         for (int j = 0; j < i / 16; j++) {
            blockPos3 = blockPos3.add(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
            if (world.getBlockState(blockPos3.down()).getBlock() != Blocks.grass || world.getBlockState(blockPos3).getBlock().isNormalCube()) {
               continue label38;
            }
         }

         if (world.getBlockState(blockPos3).getBlock().blockMaterial == Material.air) {
            if (random.nextInt(8) == 0) {
               BlockFlower.EnumFlowerType enumFlowerType = world.getBiomeGenForCoords(blockPos3).pickRandomFlower(random, blockPos3);
               BlockFlower block = enumFlowerType.getBlockType().getBlock();
               IBlockState iBlockState2 = block.getDefaultState().withProperty(block.getTypeProperty(), enumFlowerType);
               if (block.canBlockStay(world, blockPos3, iBlockState2)) {
                  world.setBlockState(blockPos3, iBlockState2, 3);
               }
            } else {
               IBlockState iBlockState3 = Blocks.tallgrass.getDefaultState().withProperty(BlockTallGrass.TYPE, BlockTallGrass.EnumType.GRASS);
               if (Blocks.tallgrass.canBlockStay(world, blockPos3, iBlockState3)) {
                  world.setBlockState(blockPos3, iBlockState3, 3);
               }
            }
         }
      }
   }

   @Override
   public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
      if (!world.isRemote) {
         if (world.getLightFromNeighbors(blockPos.up()) < 4 && world.getBlockState(blockPos.up()).getBlock().getLightOpacity() > 2) {
            world.setBlockState(blockPos, Blocks.dirt.getDefaultState());
         } else if (world.getLightFromNeighbors(blockPos.up()) >= 9) {
            for (int i = 0; i < 4; i++) {
               BlockPos blockPos2 = blockPos.add(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
               Block block = world.getBlockState(blockPos2.up()).getBlock();
               IBlockState iBlockState2 = world.getBlockState(blockPos2);
               if (iBlockState2.getBlock() == Blocks.dirt
                  && iBlockState2.getValue(BlockDirt.VARIANT) == BlockDirt.DirtType.DIRT
                  && world.getLightFromNeighbors(blockPos2.up()) >= 4
                  && block.getLightOpacity() <= 2) {
                  world.setBlockState(blockPos2, Blocks.grass.getDefaultState());
               }
            }
         }
      }
   }

   public BlockGrass() {
      super(Material.grass);
      this.setDefaultState(this.blockState.getBaseState().withProperty(SNOWY, Boolean.FALSE));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, SNOWY);
   }

   @Override
   public int getRenderColor(IBlockState iBlockState) {
      return this.getBlockColor();
   }

   @Override
   public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag) {
      return true;
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Blocks.dirt.getItemDropped(Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT), random, n);
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return Modules.XRAY.<Module>getModule().isEnabled() ? super.getBlockLayer() : EnumWorldBlockLayer.CUTOUT_MIPPED;
   }

   @Override
   public int getBlockColor() {
      return ColorizerGrass.getGrassColor(0.5, 1.0);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return 0;
   }

   @Override
   public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      return true;
   }

   @Override
   public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
      return BiomeColorHelper.getGrassColorAtPos(iBlockAccess, blockPos);
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      Block block = iBlockAccess.getBlockState(blockPos.up()).getBlock();
      return iBlockState.withProperty(SNOWY, block == Blocks.snow || block == Blocks.snow_layer);
   }
}
