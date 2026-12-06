package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.World;

public class BlockHugeMushroom extends Block {
   public static final PropertyEnum<BlockHugeMushroom.EnumType> VARIANT = PropertyEnum.create(
      "variant", BlockHugeMushroom.EnumType.class, Predicates.alwaysTrue()
   );
   private final Block smallBlock;

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      return Item.getItemFromBlock(this.smallBlock);
   }

   @Override
   public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
      return this.getDefaultState();
   }

   @Override
   public MapColor getMapColor(IBlockState iBlockState) {
      switch ((BlockHugeMushroom.EnumType)iBlockState.getValue(VARIANT)) {
         case ALL_STEM:
            return MapColor.clothColor;
         case ALL_INSIDE:
            return MapColor.sandColor;
         case STEM:
            return MapColor.sandColor;
         default:
            return super.getMapColor(iBlockState);
      }
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(VARIANT, BlockHugeMushroom.EnumType.byMetadata(n));
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockHugeMushroom.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public int quantityDropped(Random random) {
      return Math.max(0, random.nextInt(10) - 7);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, VARIANT);
   }

   public BlockHugeMushroom(Material material, MapColor blockMapColor, Block smallBlock) {
      super(material, blockMapColor);
      this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, BlockHugeMushroom.EnumType.ALL_OUTSIDE));
      this.smallBlock = smallBlock;
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Item.getItemFromBlock(this.smallBlock);
   }

   public static enum EnumType implements IStringSerializable {
      NORTH_WEST(1, "north_west"),
      NORTH(2, "north"),
      NORTH_EAST(3, "north_east"),
      WEST(4, "west"),
      CENTER(5, "center"),
      EAST(6, "east"),
      SOUTH_WEST(7, "south_west"),
      SOUTH(8, "south"),
      SOUTH_EAST(9, "south_east"),
      STEM(10, "stem"),
      ALL_INSIDE(0, "all_inside"),
      ALL_OUTSIDE(14, "all_outside"),
      ALL_STEM(15, "all_stem");

      private static final BlockHugeMushroom.EnumType[] META_LOOKUP = new BlockHugeMushroom.EnumType[16];
      private final int meta;
      private final String name2;

      @Override
      public String getName() {
         return this.name2;
      }

      public String toString() {
         return this.name2;
      }

      private EnumType(int meta, String name2) {
         this.meta = meta;
         this.name2 = name2;
      }

      public static BlockHugeMushroom.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         BlockHugeMushroom.EnumType enumType = META_LOOKUP[n];
         return enumType == null ? META_LOOKUP[0] : enumType;
      }

      static {
         for (BlockHugeMushroom.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMetadata()] = enumType;
         }
      }

      public int getMetadata() {
         return this.meta;
      }
   }
}
