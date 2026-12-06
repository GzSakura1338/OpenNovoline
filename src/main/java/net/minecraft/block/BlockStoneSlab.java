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
import net.minecraft.world.World;

public abstract class BlockStoneSlab extends BlockSlab {
   public static final PropertyBool SEAMLESS = PropertyBool.create("seamless");
   public static final PropertyEnum<BlockStoneSlab.EnumType> VARIANT = PropertyEnum.create("variant", BlockStoneSlab.EnumType.class, Predicates.alwaysTrue());

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Item.getItemFromBlock(Blocks.stone_slab);
   }

   @Override
   public Object getVariant(ItemStack itemStack) {
      return BlockStoneSlab.EnumType.byMetadata(itemStack.getMetadata() & 7);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Item.getItemFromBlock(Blocks.stone_slab);
   }

   public BlockStoneSlab() {
      super(Material.rock);
      IBlockState baseState = this.blockState.getBaseState();
      if (this.isDouble()) {
         baseState = baseState.withProperty(SEAMLESS, Boolean.FALSE);
      } else {
         baseState = baseState.withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.BOTTOM);
      }

      this.setDefaultState(baseState.withProperty(VARIANT, BlockStoneSlab.EnumType.STONE));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public IProperty<?> getVariantProperty() {
      return VARIANT;
   }

   @Override
   public String getUnlocalizedName(int n) {
      return super.getUnlocalizedName() + "." + BlockStoneSlab.EnumType.byMetadata(n).getUnlocalizedName();
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return ((BlockStoneSlab.EnumType)iBlockState.getValue(VARIANT)).getMapColor();
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      int n = 0;
      n |= ((BlockStoneSlab.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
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
   public int damageDropped(IBlockState iBlockState) {
      return ((BlockStoneSlab.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public BlockState createBlockState() {
      return this.isDouble() ? new BlockState(this, SEAMLESS, VARIANT) : new BlockState(this, BlockSlab.HALF, VARIANT);
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      IBlockState iBlockState = this.getDefaultState().withProperty(VARIANT, BlockStoneSlab.EnumType.byMetadata(n & 7));
      if (this.isDouble()) {
         iBlockState = iBlockState.withProperty(SEAMLESS, (n & 8) != 0);
      } else {
         iBlockState = iBlockState.withProperty(BlockSlab.HALF, (n & 8) == 0 ? BlockSlab.EnumBlockHalf.BOTTOM : BlockSlab.EnumBlockHalf.TOP);
      }

      return iBlockState;
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      if (item != Item.getItemFromBlock(Blocks.double_stone_slab)) {
         for (BlockStoneSlab.EnumType enumType : BlockStoneSlab.EnumType.values()) {
            if (enumType != BlockStoneSlab.EnumType.WOOD) {
               list.add(new ItemStack(item, 1, enumType.getMetadata()));
            }
         }
      }
   }

   public static enum EnumType implements IStringSerializable {
      STONE(0, MapColor.stoneColor, "stone"),
      SAND(1, MapColor.sandColor, "sandstone", "sand"),
      WOOD(2, MapColor.woodColor, "wood_old", "wood"),
      COBBLESTONE(3, MapColor.stoneColor, "cobblestone", "cobble"),
      BRICK(4, MapColor.redColor, "brick"),
      SMOOTHBRICK(5, MapColor.stoneColor, "stone_brick", "smoothStoneBrick"),
      NETHERBRICK(6, MapColor.netherrackColor, "nether_brick", "netherBrick"),
      QUARTZ(7, MapColor.quartzColor, "quartz");

      private static final BlockStoneSlab.EnumType[] META_LOOKUP = new BlockStoneSlab.EnumType[values().length];
      private final MapColor mapColor;
      private final String unlocalizedName;
      private final String name2;
      private final int meta;

      public String toString() {
         return this.name2;
      }

      @Override
      public String getName() {
         return this.name2;
      }

      private EnumType(int meta, MapColor mapColor, String name2, String unlocalizedName) {
         this.meta = meta;
         this.mapColor = mapColor;
         this.name2 = name2;
         this.unlocalizedName = unlocalizedName;
      }

      static {
         for (BlockStoneSlab.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMetadata()] = enumType;
         }
      }

      public MapColor getMapColor() {
         return this.mapColor;
      }

      public int getMetadata() {
         return this.meta;
      }

      private EnumType(int meta, MapColor mapColor, String unlocalizedName) {
         this(meta, mapColor, unlocalizedName, unlocalizedName);
      }

      public String getUnlocalizedName() {
         return this.unlocalizedName;
      }

      public static BlockStoneSlab.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }
   }
}
