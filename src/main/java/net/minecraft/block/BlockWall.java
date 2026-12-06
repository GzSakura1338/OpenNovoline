package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockWall extends Block {
   public static final PropertyBool UP = PropertyBool.create("up");
   public static final PropertyBool NORTH = PropertyBool.create("north");
   public static final PropertyBool EAST = PropertyBool.create("east");
   public static final PropertyBool SOUTH = PropertyBool.create("south");
   public static final PropertyBool WEST = PropertyBool.create("west");
   public static final PropertyEnum<BlockWall.EnumType> VARIANT = PropertyEnum.create("variant", BlockWall.EnumType.class, Predicates.alwaysTrue());

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockWall.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, UP, NORTH, EAST, WEST, SOUTH, VARIANT);
   }

   public BlockWall(Block block) {
      super(block.blockMaterial);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(UP, Boolean.FALSE)
            .withProperty(NORTH, Boolean.FALSE)
            .withProperty(EAST, Boolean.FALSE)
            .withProperty(SOUTH, Boolean.FALSE)
            .withProperty(WEST, Boolean.FALSE)
            .withProperty(VARIANT, BlockWall.EnumType.NORMAL)
      );
      this.setHardness(block.blockHardness);
      this.setResistance(block.blockResistance / 3.0F);
      this.setStepSound(block.stepSound);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return ((BlockWall.EnumType)iBlockState.getValue(VARIANT)).getMetadata();
   }

   @Override
   public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
      return false;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      boolean flag = this.canConnectTo(iBlockAccess, blockPos.north());
      boolean flag2 = this.canConnectTo(iBlockAccess, blockPos.south());
      boolean flag3 = this.canConnectTo(iBlockAccess, blockPos.west());
      boolean flag4 = this.canConnectTo(iBlockAccess, blockPos.east());
      float f = 0.25F;
      float f2 = 0.75F;
      float f3 = 0.25F;
      float f4 = 0.75F;
      float f5 = 1.0F;
      if (flag) {
         f3 = 0.0F;
      }

      if (flag2) {
         f4 = 1.0F;
      }

      if (flag3) {
         f = 0.0F;
      }

      if (flag4) {
         f2 = 1.0F;
      }

      if (flag && flag2 && !flag3 && !flag4) {
         f5 = 0.8125F;
         f = 0.3125F;
         f2 = 0.6875F;
      } else if (!flag && !flag2 && flag3 && flag4) {
         f5 = 0.8125F;
         f3 = 0.3125F;
         f4 = 0.6875F;
      }

      this.setBlockBounds(f, 0.0F, f3, f2, f5, f4);
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal(this.getUnlocalizedName() + "." + BlockWall.EnumType.NORMAL.getUnlocalizedName() + ".name");
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(VARIANT, BlockWall.EnumType.byMetadata(n));
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (BlockWall.EnumType enumType : BlockWall.EnumType.values()) {
         list.add(new ItemStack(item, 1, enumType.getMetadata()));
      }
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean shouldSideBeRendered2(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
      return enumFacing != EnumFacing.DOWN || super.shouldSideBeRendered2(iBlockAccess, blockPos, enumFacing);
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      return iBlockState.withProperty(UP, !iBlockAccess.isAirBlock(blockPos.up()))
         .withProperty(NORTH, this.canConnectTo(iBlockAccess, blockPos.north()))
         .withProperty(EAST, this.canConnectTo(iBlockAccess, blockPos.east()))
         .withProperty(SOUTH, this.canConnectTo(iBlockAccess, blockPos.south()))
         .withProperty(WEST, this.canConnectTo(iBlockAccess, blockPos.west()));
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.setBlockBoundsBasedOnState(world, blockPos);
      this.maxY = 1.5;
      return super.getCollisionBoundingBox(world, blockPos, iBlockState);
   }

   public boolean canConnectTo(IBlockAccess iBlockAccess, BlockPos blockPos) {
      Block block = iBlockAccess.getBlockState(blockPos).getBlock();
      return block != Blocks.barrier
         && (block == this || block instanceof BlockFenceGate || block.blockMaterial.isOpaque() && block.isFullCube() && block.blockMaterial != Material.gourd);
   }

   public static enum EnumType implements IStringSerializable {
      NORMAL(0, "cobblestone", "normal"),
      MOSSY(1, "mossy_cobblestone", "mossy");

      private static final BlockWall.EnumType[] META_LOOKUP = new BlockWall.EnumType[values().length];
      private final String name2;
      private final String unlocalizedName;
      private final int meta;

      public String toString() {
         return this.name2;
      }

      static {
         for (BlockWall.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMetadata()] = enumType;
         }
      }

      public String getUnlocalizedName() {
         return this.unlocalizedName;
      }

      public int getMetadata() {
         return this.meta;
      }

      private EnumType(int meta, String name2, String unlocalizedName) {
         this.meta = meta;
         this.name2 = name2;
         this.unlocalizedName = unlocalizedName;
      }

      public static BlockWall.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      @Override
      public String getName() {
         return this.name2;
      }
   }
}
