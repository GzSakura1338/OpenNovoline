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

public class BlockPlanks extends Block {
   public static final PropertyEnum<BlockPlanks.EnumType> VARIANT = PropertyEnum.create("variant", BlockPlanks.EnumType.class, Predicates.alwaysTrue());

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, VARIANT);
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return ((BlockPlanks.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockPlanks.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   public BlockPlanks() {
      super(Material.wood);
      this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, BlockPlanks.EnumType.OAK));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (BlockPlanks.EnumType enumType : BlockPlanks.EnumType.values()) {
         list.add(new ItemStack(item, 1, enumType.getMetadata()));
      }
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return ((BlockPlanks.EnumType)iBlockState.getValue(VARIANT)).getMapColor();
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(VARIANT, BlockPlanks.EnumType.byMetadata(n));
   }

   public static enum EnumType implements IStringSerializable {
      OAK(0, "oak", MapColor.woodColor),
      SPRUCE(1, "spruce", MapColor.obsidianColor),
      BIRCH(2, "birch", MapColor.sandColor),
      JUNGLE(3, "jungle", MapColor.dirtColor),
      ACACIA(4, "acacia", MapColor.adobeColor),
      DARK_OAK(5, "dark_oak", "big_oak", MapColor.brownColor);

      private static final BlockPlanks.EnumType[] META_LOOKUP = new BlockPlanks.EnumType[values().length];
      private final int meta;
      private final String name2;
      private final MapColor mapColor;
      private final String unlocalizedName;

      static {
         for (BlockPlanks.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMetadata()] = enumType;
         }
      }

      public int getMetadata() {
         return this.meta;
      }

      @Override
      public String getName() {
         return this.name2;
      }

      public MapColor getMapColor() {
         return this.mapColor;
      }

      public String toString() {
         return this.name2;
      }

      private EnumType(int meta, String unlocalizedName, MapColor mapColor) {
         this(meta, unlocalizedName, unlocalizedName, mapColor);
      }

      private EnumType(int meta, String name2, String unlocalizedName, MapColor mapColor) {
         this.meta = meta;
         this.name2 = name2;
         this.unlocalizedName = unlocalizedName;
         this.mapColor = mapColor;
      }

      public static BlockPlanks.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      public String getUnlocalizedName() {
         return this.unlocalizedName;
      }
   }
}
