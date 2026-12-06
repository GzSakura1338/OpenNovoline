package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTallGrass extends BlockBush implements IGrowable {
   public static final PropertyEnum<BlockTallGrass.EnumType> TYPE = PropertyEnum.create("type", BlockTallGrass.EnumType.class, Predicates.alwaysTrue());

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return random.nextInt(8) == 0 ? Items.wheat_seeds : null;
   }

   @Override
   public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      return true;
   }

   @Override
   public int getRenderColor(IBlockState iBlockState) {
      if (iBlockState.getBlock() != this) {
         return super.getRenderColor(iBlockState);
      } else {
         BlockTallGrass.EnumType enumType = iBlockState.getValue(TYPE);
         return enumType == BlockTallGrass.EnumType.DEAD_BUSH ? 16777215 : ColorizerGrass.getGrassColor(0.5, 1.0);
      }
   }

   @Override
   public Block.EnumOffsetType getOffsetType() {
      return Block.EnumOffsetType.XYZ;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(TYPE, BlockTallGrass.EnumType.byMetadata(n));
   }

   @Override
   public int getDamageValue(World world, BlockPos blockPos) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      return iBlockState.getBlock().getMetaFromState(iBlockState);
   }

   @Override
   public int quantityDroppedWithBonus(int n, Random random) {
      return 1 + random.nextInt(n * 2 + 1);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, TYPE);
   }

   @Override
   public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag) {
      return iBlockState.getValue(TYPE) != BlockTallGrass.EnumType.DEAD_BUSH;
   }

   public BlockTallGrass() {
      super(Material.vine);
      this.setDefaultState(this.blockState.getBaseState().withProperty(TYPE, BlockTallGrass.EnumType.DEAD_BUSH));
      this.setBlockBounds(0.099999994F, 0.0F, 0.099999994F, 0.9F, 0.8F, 0.9F);
   }

   @Override
   public boolean isReplaceable(World world, BlockPos blockPos) {
      return true;
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (int i = 1; i < 3; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @Override
   public int getBlockColor() {
      return ColorizerGrass.getGrassColor(0.5, 1.0);
   }

   @Override
   public void harvestBlock(World world, EntityPlayer entityPlayer, BlockPos blockPos, IBlockState iBlockState, TileEntity tileEntity) {
      if (!world.isRemote && entityPlayer.getCurrentEquippedItem() != null && entityPlayer.getCurrentEquippedItem().getItem() == Items.shears) {
         entityPlayer.triggerAchievement(StatList.mineBlockStatArray[Block.getIdFromBlock(this)]);
         Block.spawnAsEntity(world, blockPos, new ItemStack(Blocks.tallgrass, 1, ((BlockTallGrass.EnumType)iBlockState.getValue(TYPE)).getMeta()));
      } else {
         super.harvestBlock(world, entityPlayer, blockPos, iBlockState, tileEntity);
      }
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return ((BlockTallGrass.EnumType)iBlockState.getValue(TYPE)).getMeta();
   }

   @Override
   public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      BlockDoublePlant.EnumPlantType enumPlantType = BlockDoublePlant.EnumPlantType.GRASS;
      if (iBlockState.getValue(TYPE) == BlockTallGrass.EnumType.FERN) {
         enumPlantType = BlockDoublePlant.EnumPlantType.FERN;
      }

      if (Blocks.double_plant.canPlaceBlockAt(world, blockPos)) {
         Blocks.double_plant.placeAt(world, blockPos, enumPlantType, 2);
      }
   }

   @Override
   public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
      return this.canPlaceBlockOn(world.getBlockState(blockPos.down()).getBlock());
   }

   @Override
   public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
      return iBlockAccess.getBiomeGenForCoords(blockPos).getGrassColorAtPos(blockPos);
   }

   public static enum EnumType implements IStringSerializable {
      DEAD_BUSH(0, "dead_bush"),
      GRASS(1, "tall_grass"),
      FERN(2, "fern");

      private static final BlockTallGrass.EnumType[] META_LOOKUP = new BlockTallGrass.EnumType[values().length];
      private final int meta;
      private final String name2;

      private EnumType(int meta, String name2) {
         this.meta = meta;
         this.name2 = name2;
      }

      static {
         for (BlockTallGrass.EnumType enumType : values()) {
            META_LOOKUP[enumType.getMeta()] = enumType;
         }
      }

      public static BlockTallGrass.EnumType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      @Override
      public String getName() {
         return this.name2;
      }

      public String toString() {
         return this.name2;
      }

      public int getMeta() {
         return this.meta;
      }
   }
}
