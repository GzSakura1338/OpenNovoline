package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.World;

public class BlockQuartz extends Block {
   public static final PropertyEnum<BlockQuartz.EnumType> VARIANT = PropertyEnum.create("variant", BlockQuartz.EnumType.class, Predicates.alwaysTrue());

   public BlockQuartz() {
      super(Material.rock);
      this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, BlockQuartz.EnumType.DEFAULT));
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, VARIANT);
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      BlockQuartz.EnumType enumType = iBlockState.getValue(VARIANT);
      return enumType != BlockQuartz.EnumType.LINES_X && enumType != BlockQuartz.EnumType.LINES_Z ? enumType.getMetadata() : BlockQuartz.EnumType.LINES_Y.getMetadata();
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(VARIANT, BlockQuartz.EnumType.byMetadata(n));
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      list.add(new ItemStack(item, 1, BlockQuartz.EnumType.DEFAULT.getMetadata()));
      list.add(new ItemStack(item, 1, BlockQuartz.EnumType.CHISELED.getMetadata()));
      list.add(new ItemStack(item, 1, BlockQuartz.EnumType.LINES_Y.getMetadata()));
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockQuartz.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      return MapColor.quartzColor;
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      if (n == BlockQuartz.EnumType.LINES_Y.getMetadata()) {
         switch (enumFacing.getAxis()) {
            case Z:
               return this.getDefaultState().withProperty(VARIANT, BlockQuartz.EnumType.LINES_Z);
            case X:
               return this.getDefaultState().withProperty(VARIANT, BlockQuartz.EnumType.LINES_X);
            case Y:
            default:
               return this.getDefaultState().withProperty(VARIANT, BlockQuartz.EnumType.LINES_Y);
         }
      } else {
         return n == BlockQuartz.EnumType.CHISELED.getMetadata()
            ? this.getDefaultState().withProperty(VARIANT, BlockQuartz.EnumType.CHISELED)
            : this.getDefaultState().withProperty(VARIANT, BlockQuartz.EnumType.DEFAULT);
      }
   }

   @Override
   public ItemStack createStackedBlock(IBlockState iBlockState) {
      BlockQuartz.EnumType enumType = iBlockState.getValue(VARIANT);
      return enumType != BlockQuartz.EnumType.LINES_X && enumType != BlockQuartz.EnumType.LINES_Z
         ? super.createStackedBlock(iBlockState)
         : new ItemStack(Item.getItemFromBlock(this), 1, BlockQuartz.EnumType.LINES_Y.getMetadata());
   }

   public static enum EnumType implements IStringSerializable {
      DEFAULT(0, "default", "default"),
      CHISELED(1, "chiseled", "chiseled"),
      LINES_Y(2, "lines_y", "lines"),
      LINES_X(3, "lines_x", "lines"),
      LINES_Z(4, "lines_z", "lines");

      private static final BlockQuartz.EnumType[] META_LOOKUP = new BlockQuartz.EnumType[values().length];
      private final String name2;
      private final String unlocalizedName;
      private final int meta;

      public static BlockQuartz.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      public String toString() {
         return this.unlocalizedName;
      }

      static {
         for (BlockQuartz.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMetadata()] = enumType;
         }
      }

      private EnumType(int meta, String name2, String unlocalizedName) {
         this.meta = meta;
         this.name2 = name2;
         this.unlocalizedName = unlocalizedName;
      }

      public int getMetadata() {
         return this.meta;
      }

      @Override
      public String getName() {
         return this.name2;
      }
   }
}
