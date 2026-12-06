package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.World;

public class BlockStainedGlassPane extends BlockPane {
   public static final PropertyEnum<EnumDyeColor> COLOR = PropertyEnum.create("color", EnumDyeColor.class, Predicates.alwaysTrue());

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, BlockPane.NORTH, BlockPane.EAST, BlockPane.WEST, BlockPane.SOUTH, COLOR);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(COLOR, EnumDyeColor.byMetadata(n));
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.TRANSLUCENT;
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return ((EnumDyeColor)iBlockState.getValue(COLOR)).getMetadata();
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isRemote) {
         BlockBeacon.updateColorAsync(world, blockPos);
      }
   }

   public BlockStainedGlassPane() {
      super(Material.glass, false);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(BlockPane.NORTH, Boolean.FALSE)
            .withProperty(BlockPane.EAST, Boolean.FALSE)
            .withProperty(BlockPane.SOUTH, Boolean.FALSE)
            .withProperty(BlockPane.WEST, Boolean.FALSE)
            .withProperty(COLOR, EnumDyeColor.WHITE)
      );
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (int i = 0; i < EnumDyeColor.values().length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((EnumDyeColor)iBlockState.getValue(COLOR)).getMetadata();
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return ((EnumDyeColor)iBlockState.getValue(COLOR)).getMapColor();
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isRemote) {
         BlockBeacon.updateColorAsync(world, blockPos);
      }
   }
}
