package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;

public class BlockSand extends BlockFalling {
   public static final PropertyEnum<BlockSand.EnumType> VARIANT = PropertyEnum.create("variant", BlockSand.EnumType.class, Predicates.alwaysTrue());

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return ((BlockSand.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockSand.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (BlockSand.EnumType enumType : BlockSand.EnumType.values()) {
         list.add(new ItemStack(item, 1, enumType.getMetadata()));
      }
   }

   public BlockSand() {
      this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, BlockSand.EnumType.SAND));
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, VARIANT);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(VARIANT, BlockSand.EnumType.byMetadata(n));
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return ((BlockSand.EnumType)iBlockState.getValue(VARIANT)).getMapColor();
   }

   public static enum EnumType implements IStringSerializable {
      SAND(0, "sand", "default", MapColor.sandColor),
      RED_SAND(1, "red_sand", "red", MapColor.adobeColor);

      private static final BlockSand.EnumType[] META_LOOKUP = new BlockSand.EnumType[values().length];
      private final MapColor mapColor;
      private final String name2;
      private final String unlocalizedName;
      private final int meta;

      public int getMetadata() {
         return this.meta;
      }

      public static BlockSand.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      public String toString() {
         return this.name2;
      }

      private EnumType(int meta, String name2, String unlocalizedName, MapColor mapColor) {
         this.meta = meta;
         this.name2 = name2;
         this.mapColor = mapColor;
         this.unlocalizedName = unlocalizedName;
      }

      public String getUnlocalizedName() {
         return this.unlocalizedName;
      }

      public MapColor getMapColor() {
         return this.mapColor;
      }

      static {
         for (BlockSand.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMetadata()] = enumType;
         }
      }

      @Override
      public String getName() {
         return this.name2;
      }
   }
}
