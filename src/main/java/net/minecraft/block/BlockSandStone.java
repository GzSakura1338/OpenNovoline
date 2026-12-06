package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;

public class BlockSandStone extends Block {
   public static final PropertyEnum<BlockSandStone.EnumType> TYPE = PropertyEnum.create("type", BlockSandStone.EnumType.class, Predicates.alwaysTrue());

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return ((BlockSandStone.EnumType)iBlockState.getValue(TYPE)).getMetadata();
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return MapColor.sandColor;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(TYPE, BlockSandStone.EnumType.byMetadata(n));
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (BlockSandStone.EnumType enumType : BlockSandStone.EnumType.values()) {
         list.add(new ItemStack(item, 1, enumType.getMetadata()));
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockSandStone.EnumType)iBlockState.getValue(TYPE)).getMetadata();
   }

   public BlockSandStone() {
      super(Material.rock);
      this.setDefaultState(this.blockState.getBaseState().withProperty(TYPE, BlockSandStone.EnumType.DEFAULT));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, TYPE);
   }

   public static enum EnumType implements IStringSerializable {
      DEFAULT(0, "sandstone", "default"),
      CHISELED(1, "chiseled_sandstone", "chiseled"),
      SMOOTH(2, "smooth_sandstone", "smooth");

      private static final BlockSandStone.EnumType[] META_LOOKUP = new BlockSandStone.EnumType[values().length];
      private final String name2;
      private final int metadata;
      private final String unlocalizedName;

      public String toString() {
         return this.name2;
      }

      @Override
      public String getName() {
         return this.name2;
      }

      private EnumType(int metadata, String name2, String unlocalizedName) {
         this.metadata = metadata;
         this.name2 = name2;
         this.unlocalizedName = unlocalizedName;
      }

      public int getMetadata() {
         return this.metadata;
      }

      public static BlockSandStone.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      public String getUnlocalizedName() {
         return this.unlocalizedName;
      }

      static {
         for (BlockSandStone.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMetadata()] = enumType;
         }
      }
   }
}
