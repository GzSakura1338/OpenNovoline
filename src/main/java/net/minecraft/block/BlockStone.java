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
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.StatCollector;

public class BlockStone extends Block {
   public static final PropertyEnum<BlockStone.EnumType> VARIANT = PropertyEnum.create("variant", BlockStone.EnumType.class, Predicates.alwaysTrue());

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return ((BlockStone.EnumType)iBlockState.getValue(VARIANT)).getMapColor();
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(VARIANT, BlockStone.EnumType.byMetadata(n));
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return iBlockState.getValue(VARIANT) == BlockStone.EnumType.STONE ? Item.getItemFromBlock(Blocks.cobblestone) : Item.getItemFromBlock(Blocks.stone);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, VARIANT);
   }

   public BlockStone() {
      super(Material.rock);
      this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, BlockStone.EnumType.STONE));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (BlockStone.EnumType enumType : BlockStone.EnumType.values()) {
         list.add(new ItemStack(item, 1, enumType.getMetadata()));
      }
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return ((BlockStone.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockStone.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal(this.getUnlocalizedName() + "." + BlockStone.EnumType.STONE.getUnlocalizedName() + ".name");
   }

   public static enum EnumType implements IStringSerializable {
      STONE(0, MapColor.stoneColor, "stone"),
      GRANITE(1, MapColor.dirtColor, "granite"),
      GRANITE_SMOOTH(2, MapColor.dirtColor, "smooth_granite", "graniteSmooth"),
      DIORITE(3, MapColor.quartzColor, "diorite"),
      DIORITE_SMOOTH(4, MapColor.quartzColor, "smooth_diorite", "dioriteSmooth"),
      ANDESITE(5, MapColor.stoneColor, "andesite"),
      ANDESITE_SMOOTH(6, MapColor.stoneColor, "smooth_andesite", "andesiteSmooth");

      private static final BlockStone.EnumType[] META_LOOKUP = new BlockStone.EnumType[values().length];
      private final MapColor mapColor;
      private final int meta;
      private final String unlocalizedName;
      private final String name2;

      private EnumType(int meta, MapColor mapColor, String unlocalizedName) {
         this(meta, mapColor, unlocalizedName, unlocalizedName);
      }

      private EnumType(int meta, MapColor mapColor, String name2, String unlocalizedName) {
         this.meta = meta;
         this.name2 = name2;
         this.unlocalizedName = unlocalizedName;
         this.mapColor = mapColor;
      }

      public int getMetadata() {
         return this.meta;
      }

      public String toString() {
         return this.name2;
      }

      static {
         for (BlockStone.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMetadata()] = enumType;
         }
      }

      public static BlockStone.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      @Override
      public String getName() {
         return this.name2;
      }

      public MapColor getMapColor() {
         return this.mapColor;
      }

      public String getUnlocalizedName() {
         return this.unlocalizedName;
      }
   }
}
