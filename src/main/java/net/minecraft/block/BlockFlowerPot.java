package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockFlowerPot extends BlockContainer {
   public static final PropertyInteger LEGACY_DATA = PropertyInteger.create("legacy_data", 0, 15);
   public static final PropertyEnum<BlockFlowerPot.EnumFlowerType> CONTENTS = PropertyEnum.create(
      "contents", BlockFlowerPot.EnumFlowerType.class, Predicates.alwaysTrue()
   );

   private boolean canNotContain(Block block, int n) {
      return block == Blocks.yellow_flower
         || block == Blocks.red_flower
         || block == Blocks.cactus
         || block == Blocks.brown_mushroom
         || block == Blocks.red_mushroom
         || block == Blocks.sapling
         || block == Blocks.deadbush
         || block == Blocks.tallgrass && n == BlockTallGrass.EnumType.FERN.getMeta();
   }

   @Override
   public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
      super.onBlockHarvested(world, blockPos, iBlockState, entityPlayer);
      if (entityPlayer.capabilities.isCreativeMode()) {
         TileEntityFlowerPot tileEntityFlowerPot = this.getTileEntity(world, blockPos);
         if (tileEntityFlowerPot != null) {
            tileEntityFlowerPot.setFlowerPotData(null, 0);
         }
      }
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return super.canPlaceBlockAt(world, blockPos) && World.doesBlockHaveSolidTopSurface(world, blockPos.down());
   }

   private TileEntityFlowerPot getTileEntity(World world, BlockPos blockPos) {
      TileEntity tileEntity = world.getTileEntity(blockPos);
      return tileEntity instanceof TileEntityFlowerPot ? (TileEntityFlowerPot)tileEntity : null;
   }

   @Override
   public int getRenderType() {
      return 3;
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      ItemStack currentItem = entityPlayer.inventory.getCurrentItem();
      if (currentItem != null && currentItem.getItem() instanceof ItemBlock) {
         TileEntityFlowerPot tileEntityFlowerPot = this.getTileEntity(world, blockPos);
         if (tileEntityFlowerPot == null) {
            return false;
         } else if (tileEntityFlowerPot.getFlowerPotItem() != null) {
            return false;
         } else {
            Block block = Block.getBlockFromItem(currentItem.getItem());
            if (!this.canNotContain(block, currentItem.getMetadata())) {
               return false;
            } else {
               tileEntityFlowerPot.setFlowerPotData(currentItem.getItem(), currentItem.getMetadata());
               tileEntityFlowerPot.markDirty();
               world.markBlockForUpdate(blockPos);
               entityPlayer.triggerAchievement(StatList.flowerPottedStat);
               if (!entityPlayer.capabilities.isCreativeMode() && --currentItem.stackSize <= 0) {
                  entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, null);
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public int getDamageValue(World world, BlockPos blockPos) {
      TileEntityFlowerPot tileEntityFlowerPot = this.getTileEntity(world, blockPos);
      return tileEntityFlowerPot != null && tileEntityFlowerPot.getFlowerPotItem() != null ? tileEntityFlowerPot.getFlowerPotData() : 0;
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      BlockFlowerPot.EnumFlowerType enumFlowerType = BlockFlowerPot.EnumFlowerType.EMPTY;
      TileEntity tileEntity = iBlockAccess.getTileEntity(blockPos);
      if (tileEntity instanceof TileEntityFlowerPot) {
         TileEntityFlowerPot tileEntityFlowerPot = (TileEntityFlowerPot)tileEntity;
         Item flowerPotItem = tileEntityFlowerPot.getFlowerPotItem();
         if (flowerPotItem instanceof ItemBlock) {
            int flowerPotData = tileEntityFlowerPot.getFlowerPotData();
            Block block = Block.getBlockFromItem(flowerPotItem);
            if (block == Blocks.sapling) {
               switch (BlockPlanks.EnumType.byMetadata(flowerPotData)) {
                  case OAK:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.OAK_SAPLING;
                     break;
                  case SPRUCE:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.SPRUCE_SAPLING;
                     break;
                  case BIRCH:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.BIRCH_SAPLING;
                     break;
                  case JUNGLE:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.JUNGLE_SAPLING;
                     break;
                  case ACACIA:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.ACACIA_SAPLING;
                     break;
                  case DARK_OAK:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.DARK_OAK_SAPLING;
                     break;
                  default:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.EMPTY;
               }
            } else if (block == Blocks.tallgrass) {
               switch (flowerPotData) {
                  case 0:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.DEAD_BUSH;
                     break;
                  case 2:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.FERN;
                     break;
                  default:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.EMPTY;
               }
            } else if (block == Blocks.yellow_flower) {
               enumFlowerType = BlockFlowerPot.EnumFlowerType.DANDELION;
            } else if (block == Blocks.red_flower) {
               switch (BlockFlower.EnumFlowerType.getType(BlockFlower.EnumFlowerColor.RED, flowerPotData)) {
                  case POPPY:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.POPPY;
                     break;
                  case BLUE_ORCHID:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.BLUE_ORCHID;
                     break;
                  case ALLIUM:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.ALLIUM;
                     break;
                  case HOUSTONIA:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.HOUSTONIA;
                     break;
                  case RED_TULIP:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.RED_TULIP;
                     break;
                  case ORANGE_TULIP:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.ORANGE_TULIP;
                     break;
                  case WHITE_TULIP:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.WHITE_TULIP;
                     break;
                  case PINK_TULIP:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.PINK_TULIP;
                     break;
                  case OXEYE_DAISY:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.OXEYE_DAISY;
                     break;
                  default:
                     enumFlowerType = BlockFlowerPot.EnumFlowerType.EMPTY;
               }
            } else if (block == Blocks.red_mushroom) {
               enumFlowerType = BlockFlowerPot.EnumFlowerType.MUSHROOM_RED;
            } else if (block == Blocks.brown_mushroom) {
               enumFlowerType = BlockFlowerPot.EnumFlowerType.MUSHROOM_BROWN;
            } else if (block == Blocks.deadbush) {
               enumFlowerType = BlockFlowerPot.EnumFlowerType.DEAD_BUSH;
            } else if (block == Blocks.cactus) {
               enumFlowerType = BlockFlowerPot.EnumFlowerType.CACTUS;
            }
         }
      }

      return iBlockState.withProperty(CONTENTS, enumFlowerType);
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.3125F, 0.0F, 0.3125F, 0.6875F, 0.375F, 0.6875F);
   }

   @Override
   public TileEntity createNewTileEntity(World world, int n) {
      Object object = null;
      int n2 = 0;
      switch (n) {
         case 1:
            object = Blocks.red_flower;
            n2 = BlockFlower.EnumFlowerType.POPPY.getMeta();
            break;
         case 2:
            object = Blocks.yellow_flower;
            break;
         case 3:
            object = Blocks.sapling;
            n2 = BlockPlanks.EnumType.OAK.getMetadata();
            break;
         case 4:
            object = Blocks.sapling;
            n2 = BlockPlanks.EnumType.SPRUCE.getMetadata();
            break;
         case 5:
            object = Blocks.sapling;
            n2 = BlockPlanks.EnumType.BIRCH.getMetadata();
            break;
         case 6:
            object = Blocks.sapling;
            n2 = BlockPlanks.EnumType.JUNGLE.getMetadata();
            break;
         case 7:
            object = Blocks.red_mushroom;
            break;
         case 8:
            object = Blocks.brown_mushroom;
            break;
         case 9:
            object = Blocks.cactus;
            break;
         case 10:
            object = Blocks.deadbush;
            break;
         case 11:
            object = Blocks.tallgrass;
            n2 = BlockTallGrass.EnumType.FERN.getMeta();
            break;
         case 12:
            object = Blocks.sapling;
            n2 = BlockPlanks.EnumType.ACACIA.getMetadata();
            break;
         case 13:
            object = Blocks.sapling;
            n2 = BlockPlanks.EnumType.DARK_OAK.getMetadata();
      }

      return new TileEntityFlowerPot(Item.getItemFromBlock((Block)object), n2);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      return Items.flower_pot;
   }

   @Override
   public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
      TileEntity tileEntity = iBlockAccess.getTileEntity(blockPos);
      if (tileEntity instanceof TileEntityFlowerPot) {
         Item flowerPotItem = ((TileEntityFlowerPot)tileEntity).getFlowerPotItem();
         if (flowerPotItem instanceof ItemBlock) {
            return Block.getBlockFromItem(flowerPotItem).colorMultiplier(iBlockAccess, blockPos, n);
         }
      }

      return 16777215;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public Item getItem(World world, BlockPos blockPos) {
      TileEntityFlowerPot tileEntityFlowerPot = this.getTileEntity(world, blockPos);
      return tileEntityFlowerPot != null && tileEntityFlowerPot.getFlowerPotItem() != null ? tileEntityFlowerPot.getFlowerPotItem() : Items.flower_pot;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, CONTENTS, LEGACY_DATA);
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return (Integer)iBlockState.getValue(LEGACY_DATA);
   }

   @Override
   public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
      if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down())) {
         this.dropBlockAsItem(world, blockPos, iBlockState, 0);
         world.setBlockToAir(blockPos);
      }
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      TileEntityFlowerPot tileEntityFlowerPot = this.getTileEntity(world, blockPos);
      if (tileEntityFlowerPot != null && tileEntityFlowerPot.getFlowerPotItem() != null) {
         Block.spawnAsEntity(world, blockPos, new ItemStack(tileEntityFlowerPot.getFlowerPotItem(), 1, tileEntityFlowerPot.getFlowerPotData()));
      }

      super.breakBlock(world, blockPos, iBlockState);
   }

   @Override
   public boolean isFlowerPot() {
      return true;
   }

   @Override
   public String getLocalizedName() {
      return StatCollector.translateToLocal("item.flowerPot.name");
   }

   public BlockFlowerPot() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(CONTENTS, BlockFlowerPot.EnumFlowerType.EMPTY).withProperty(LEGACY_DATA, 0));
      this.setBlockBoundsForItemRender();
   }

   public static enum EnumFlowerType implements IStringSerializable {
      EMPTY("empty"),
      POPPY("rose"),
      BLUE_ORCHID("blue_orchid"),
      ALLIUM("allium"),
      HOUSTONIA("houstonia"),
      RED_TULIP("red_tulip"),
      ORANGE_TULIP("orange_tulip"),
      WHITE_TULIP("white_tulip"),
      PINK_TULIP("pink_tulip"),
      OXEYE_DAISY("oxeye_daisy"),
      DANDELION("dandelion"),
      OAK_SAPLING("oak_sapling"),
      SPRUCE_SAPLING("spruce_sapling"),
      BIRCH_SAPLING("birch_sapling"),
      JUNGLE_SAPLING("jungle_sapling"),
      ACACIA_SAPLING("acacia_sapling"),
      DARK_OAK_SAPLING("dark_oak_sapling"),
      MUSHROOM_RED("mushroom_red"),
      MUSHROOM_BROWN("mushroom_brown"),
      DEAD_BUSH("dead_bush"),
      FERN("fern"),
      CACTUS("cactus");

      private final String name2;

      @Override
      public String getName() {
         return this.name2;
      }

      public String toString() {
         return this.name2;
      }

      private EnumFlowerType(String name2) {
         this.name2 = name2;
      }
   }
}
