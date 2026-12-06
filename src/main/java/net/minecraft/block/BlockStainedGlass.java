package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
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

public class BlockStainedGlass extends BlockBreakable {
   public static final PropertyEnum<EnumDyeColor> COLOR = PropertyEnum.create("color", EnumDyeColor.class, Predicates.alwaysTrue());

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.TRANSLUCENT;
   }

   public BlockStainedGlass(Material material) {
      super(material, false);
      this.setDefaultState(this.blockState.getBaseState().withProperty(COLOR, EnumDyeColor.WHITE));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isRemote) {
         BlockBeacon.updateColorAsync(world, blockPos);
      }
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isRemote) {
         BlockBeacon.updateColorAsync(world, blockPos);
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
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(COLOR, EnumDyeColor.byMetadata(n));
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, COLOR);
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (EnumDyeColor enumDyeColor : EnumDyeColor.values()) {
         list.add(new ItemStack(item, 1, enumDyeColor.getMetadata()));
      }
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return ((EnumDyeColor)iBlockState.getValue(COLOR)).getMetadata();
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean canSilkHarvest() {
      return true;
   }
}
