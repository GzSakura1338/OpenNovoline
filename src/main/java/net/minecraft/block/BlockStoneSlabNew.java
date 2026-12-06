package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public abstract class BlockStoneSlabNew extends BlockSlab {
   public static final PropertyBool SEAMLESS = PropertyBool.create("seamless");
   public static final PropertyEnum<BlockStoneSlabNew.EnumType> VARIANT = PropertyEnum.create(
      "variant", BlockStoneSlabNew.EnumType.class, Predicates.alwaysTrue()
   );

   @Override
   public IBlockState getStateFromMeta(int n) {
      IBlockState iBlockState = this.getDefaultState().withProperty(VARIANT, BlockStoneSlabNew.EnumType.byMetadata(n & 7));
      if (this.isDouble()) {
         iBlockState = iBlockState.withProperty(SEAMLESS, (n & 8) != 0);
      } else {
         iBlockState = iBlockState.withProperty(BlockSlab.HALF, (n & 8) == 0 ? BlockSlab.EnumBlockHalf.BOTTOM : BlockSlab.EnumBlockHalf.TOP);
      }

      return iBlockState;
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      if (item != Item.getItemFromBlock(Blocks.double_stone_slab2)) {
         for (BlockStoneSlabNew.EnumType enumType : BlockStoneSlabNew.EnumType.values()) {
            list.add(new ItemStack(item, 1, enumType.getMetadata()));
         }
      }
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal(this.getUnlocalizedName() + ".red_sandstone.name");
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((BlockStoneSlabNew.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
      if (this.isDouble()) {
         if ((Boolean)iBlockState.getValue(SEAMLESS)) {
            n |= 8;
         }
      } else if (iBlockState.getValue(BlockSlab.HALF) == BlockSlab.EnumBlockHalf.TOP) {
         n |= 8;
      }

      return n;
   }

   @Override
   public BlockState createBlockState() {
      return this.isDouble() ? new BlockState(this, SEAMLESS, VARIANT) : new BlockState(this, BlockSlab.HALF, VARIANT);
   }

   @Override
   public IProperty<?> getVariantProperty() {
      return VARIANT;
   }

   @Override
   public String getUnlocalizedName(int n) {
      return super.getUnlocalizedName() + "." + BlockStoneSlabNew.EnumType.byMetadata(n).getUnlocalizedName();
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return ((BlockStoneSlabNew.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public Object getVariant(ItemStack itemStack) {
      return BlockStoneSlabNew.EnumType.byMetadata(itemStack.getMetadata() & 7);
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Item.getItemFromBlock(Blocks.stone_slab2);
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return ((BlockStoneSlabNew.EnumType)iBlockState.getValue(VARIANT)).getMapColor();
   }

   public BlockStoneSlabNew() {
      super(Material.rock);
      IBlockState baseState = this.blockState.getBaseState();
      if (this.isDouble()) {
         baseState = baseState.withProperty(SEAMLESS, Boolean.FALSE);
      } else {
         baseState = baseState.withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.BOTTOM);
      }

      this.setDefaultState(baseState.withProperty(VARIANT, BlockStoneSlabNew.EnumType.RED_SANDSTONE));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Item.getItemFromBlock(Blocks.stone_slab2);
   }

   public static enum EnumType implements IStringSerializable {
      RED_SANDSTONE(0, "red_sandstone", BlockSand.EnumType.RED_SAND.getMapColor());

      private static final BlockStoneSlabNew.EnumType[] META_LOOKUP = new BlockStoneSlabNew.EnumType[values().length];
      private final int meta;
      private final String name2;
      private final MapColor mapColor;

      @Override
      public String getName() {
         return this.name2;
      }

      public static BlockStoneSlabNew.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      public String getUnlocalizedName() {
         return this.name2;
      }

      static {
         for (BlockStoneSlabNew.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMetadata()] = enumType;
         }
      }

      private EnumType(int meta, String name2, MapColor mapColor) {
         this.meta = meta;
         this.name2 = name2;
         this.mapColor = mapColor;
      }

      public MapColor getMapColor() {
         return this.mapColor;
      }

      public String toString() {
         return this.name2;
      }

      public int getMetadata() {
         return this.meta;
      }
   }
}
