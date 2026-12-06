package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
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
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDirt extends Block {
   public static final PropertyEnum<BlockDirt.DirtType> VARIANT = PropertyEnum.create("variant", BlockDirt.DirtType.class, Predicates.alwaysTrue());
   public static final PropertyBool SNOWY = PropertyBool.create("snowy");

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockDirt.DirtType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      if (iBlockState.getValue(VARIANT) == BlockDirt.DirtType.PODZOL) {
         Block block = iBlockAccess.getBlockState(blockPos.up()).getBlock();
         iBlockState = iBlockState.withProperty(SNOWY, block == Blocks.snow || block == Blocks.snow_layer);
      }

      return iBlockState;
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      list.add(new ItemStack(this, 1, BlockDirt.DirtType.DIRT.getMetadata()));
      list.add(new ItemStack(this, 1, BlockDirt.DirtType.COARSE_DIRT.getMetadata()));
      list.add(new ItemStack(this, 1, BlockDirt.DirtType.PODZOL.getMetadata()));
   }

   public BlockDirt() {
      super(Material.ground);
      this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, BlockDirt.DirtType.DIRT).withProperty(SNOWY, Boolean.FALSE));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      BlockDirt.DirtType dirtType = iBlockState.getValue(VARIANT);
      if (dirtType == BlockDirt.DirtType.PODZOL) {
         dirtType = BlockDirt.DirtType.DIRT;
      }

      return dirtType.getMetadata();
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return ((BlockDirt.DirtType)iBlockState.getValue(VARIANT)).getMapColor();
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, VARIANT, SNOWY);
   }

   @Override
   public int getDamageValue(World world, BlockPos blockPos) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      return iBlockState.getBlock() != this ? 0 : ((BlockDirt.DirtType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(VARIANT, BlockDirt.DirtType.byMetadata(n));
   }

   public static enum DirtType implements IStringSerializable {
      DIRT(0, "dirt", "default", MapColor.dirtColor),
      COARSE_DIRT(1, "coarse_dirt", "coarse", MapColor.dirtColor),
      PODZOL(2, "podzol", MapColor.obsidianColor);

      private static final BlockDirt.DirtType[] METADATA_LOOKUP = new BlockDirt.DirtType[values().length];
      private final MapColor mapColor;
      private final int metadata;
      private final String unlocalizedName;
      private final String name2;

      private DirtType(int metadata, String unlocalizedName, MapColor mapColor) {
         this(metadata, unlocalizedName, unlocalizedName, mapColor);
      }

      public String toString() {
         return this.name2;
      }

      public MapColor getMapColor() {
         return this.mapColor;
      }

      public static BlockDirt.DirtType byMetadata(int n) {
         if (n < 0 || n >= METADATA_LOOKUP.length) {
            n = 0;
         }

         return METADATA_LOOKUP[n];
      }

      static {
         for (BlockDirt.DirtType dirtType : values()) {
            METADATA_LOOKUP[dirtType.getMetadata()] = dirtType;
         }
      }

      public int getMetadata() {
         return this.metadata;
      }

      private DirtType(int metadata, String name2, String unlocalizedName, MapColor mapColor) {
         this.metadata = metadata;
         this.name2 = name2;
         this.unlocalizedName = unlocalizedName;
         this.mapColor = mapColor;
      }

      @Override
      public String getName() {
         return this.name2;
      }

      public String getUnlocalizedName() {
         return this.unlocalizedName;
      }
   }
}
