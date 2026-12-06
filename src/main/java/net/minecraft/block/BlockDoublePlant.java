package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

public class BlockDoublePlant extends BlockBush implements IGrowable {
   public static final PropertyEnum<BlockDoublePlant.EnumPlantType> VARIANT = PropertyEnum.create(
      "variant", BlockDoublePlant.EnumPlantType.class, Predicates.alwaysTrue()
   );
   public static final PropertyEnum<BlockDoublePlant.EnumBlockHalf> HALF = PropertyEnum.create(
      "half", BlockDoublePlant.EnumBlockHalf.class, Predicates.alwaysTrue()
   );
   public static final PropertyEnum<EnumFacing> FACING = BlockDirectional.FACING;

   @Override
   public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
      world.setBlockState(blockPos.up(), this.getDefaultState().withProperty(HALF, BlockDoublePlant.EnumBlockHalf.UPPER), 2);
   }

   @Override
   public int damageDropped(IBlockState iBlockState) {
      return iBlockState.getValue(HALF) != BlockDoublePlant.EnumBlockHalf.UPPER && iBlockState.getValue(VARIANT) != BlockDoublePlant.EnumPlantType.GRASS
         ? ((BlockDoublePlant.EnumPlantType)iBlockState.getValue(VARIANT)).getMeta()
         : 0;
   }

   @Override
   public void grow(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      Block.spawnAsEntity(world, blockPos, new ItemStack(this, 1, this.getVariant(world, blockPos).getMeta()));
   }

   @Override
   public void checkAndDropBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!this.canBlockStay(world, blockPos, iBlockState)) {
         boolean flag = iBlockState.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.UPPER;
         BlockPos blockPos2 = flag ? blockPos : blockPos.up();
         BlockPos blockPos3 = flag ? blockPos.down() : blockPos;
         Object object = flag ? this : world.getBlockState(blockPos2).getBlock();
         Object object2 = flag ? world.getBlockState(blockPos3).getBlock() : this;
         if (object == this) {
            world.setBlockState(blockPos2, Blocks.air.getDefaultState(), 2);
         }

         if (object2 == this) {
            world.setBlockState(blockPos3, Blocks.air.getDefaultState(), 3);
            if (!flag) {
               this.dropBlockAsItem(world, blockPos3, iBlockState, 0);
            }
         }
      }
   }

   @Override
   public void harvestBlock(World world, EntityPlayer entityPlayer, BlockPos blockPos, IBlockState iBlockState, TileEntity tileEntity) {
      if (world.isRemote
         || entityPlayer.getCurrentEquippedItem() == null
         || entityPlayer.getCurrentEquippedItem().getItem() != Items.shears
         || iBlockState.getValue(HALF) != BlockDoublePlant.EnumBlockHalf.LOWER
         || !this.onHarvest(world, blockPos, iBlockState, entityPlayer)) {
         super.harvestBlock(world, entityPlayer, blockPos, iBlockState, tileEntity);
      }
   }

   @Override
   public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
      return super.canPlaceBlockAt(world, blockPos) && world.isAirBlock(blockPos.up());
   }

   @Override
   public boolean canBlockStay(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (iBlockState.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.UPPER) {
         return world.getBlockState(blockPos.down()).getBlock() == this;
      } else {
         IBlockState iBlockState2 = world.getBlockState(blockPos.up());
         return iBlockState2.getBlock() == this && super.canBlockStay(world, blockPos, iBlockState2);
      }
   }

   @Override
   public boolean canGrow(World world, BlockPos blockPos, IBlockState iBlockState, boolean flag) {
      BlockDoublePlant.EnumPlantType enumPlantType = this.getVariant(world, blockPos);
      return enumPlantType != BlockDoublePlant.EnumPlantType.GRASS && enumPlantType != BlockDoublePlant.EnumPlantType.FERN;
   }

   @Override
   public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
      if (iBlockState.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.UPPER) {
         IBlockState iBlockState2 = iBlockAccess.getBlockState(blockPos.down());
         if (iBlockState2.getBlock() == this) {
            iBlockState = iBlockState.withProperty(VARIANT, iBlockState2.getValue(VARIANT));
         }
      }

      return iBlockState;
   }

   private boolean onHarvest(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
      BlockDoublePlant.EnumPlantType enumPlantType = iBlockState.getValue(VARIANT);
      if (enumPlantType != BlockDoublePlant.EnumPlantType.FERN && enumPlantType != BlockDoublePlant.EnumPlantType.GRASS) {
         return false;
      } else {
         entityPlayer.triggerAchievement(StatList.mineBlockStatArray[Block.getIdFromBlock(this)]);
         int meta = (enumPlantType == BlockDoublePlant.EnumPlantType.GRASS ? BlockTallGrass.EnumType.GRASS : BlockTallGrass.EnumType.FERN).getMeta();
         Block.spawnAsEntity(world, blockPos, new ItemStack(Blocks.tallgrass, 2, meta));
         return true;
      }
   }

   @Override
   public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
      BlockDoublePlant.EnumPlantType enumPlantType = this.getVariant(iBlockAccess, blockPos);
      return enumPlantType != BlockDoublePlant.EnumPlantType.GRASS && enumPlantType != BlockDoublePlant.EnumPlantType.FERN
         ? 16777215
         : BiomeColorHelper.getGrassColorAtPos(iBlockAccess, blockPos);
   }

   public void placeAt(World world, BlockPos blockPos, BlockDoublePlant.EnumPlantType enumPlantType, int n) {
      world.setBlockState(blockPos, this.getDefaultState().withProperty(HALF, BlockDoublePlant.EnumBlockHalf.LOWER).withProperty(VARIANT, enumPlantType), n);
      world.setBlockState(blockPos.up(), this.getDefaultState().withProperty(HALF, BlockDoublePlant.EnumBlockHalf.UPPER), n);
   }

   @Override
   public boolean isReplaceable(World world, BlockPos blockPos) {
      IBlockState iBlockState = world.getBlockState(blockPos);
      if (iBlockState.getBlock() != this) {
         return true;
      } else {
         BlockDoublePlant.EnumPlantType enumPlantType = this.getActualState(iBlockState, world, blockPos).getValue(VARIANT);
         return enumPlantType == BlockDoublePlant.EnumPlantType.FERN || enumPlantType == BlockDoublePlant.EnumPlantType.GRASS;
      }
   }

   public BlockDoublePlant() {
      super(Material.vine);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(VARIANT, BlockDoublePlant.EnumPlantType.SUNFLOWER)
            .withProperty(HALF, BlockDoublePlant.EnumBlockHalf.LOWER)
            .withProperty(FACING, EnumFacing.NORTH)
      );
      this.setHardness(0.0F);
      this.setStepSound(Block.soundTypeGrass);
      this.setUnlocalizedName("doublePlant");
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
      if (iBlockState.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.UPPER) {
         return null;
      } else {
         BlockDoublePlant.EnumPlantType enumPlantType = iBlockState.getValue(VARIANT);
         return enumPlantType == BlockDoublePlant.EnumPlantType.FERN
            ? null
            : (enumPlantType == BlockDoublePlant.EnumPlantType.GRASS ? (random.nextInt(8) == 0 ? Items.wheat_seeds : null) : Item.getItemFromBlock(this));
      }
   }

   @Override
   public boolean canUseBonemeal(World world, Random random, BlockPos blockPos, IBlockState iBlockState) {
      return true;
   }

   public BlockDoublePlant.EnumPlantType getVariant(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      if (iBlockState.getBlock() == this) {
         iBlockState = this.getActualState(iBlockState, iBlockAccess, blockPos);
         return iBlockState.getValue(VARIANT);
      } else {
         return BlockDoublePlant.EnumPlantType.FERN;
      }
   }

   @Override
   public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
      if (iBlockState.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.UPPER) {
         if (world.getBlockState(blockPos.down()).getBlock() == this) {
            if (!entityPlayer.capabilities.isCreativeMode()) {
               IBlockState iBlockState2 = world.getBlockState(blockPos.down());
               BlockDoublePlant.EnumPlantType enumPlantType = iBlockState2.getValue(VARIANT);
               if (enumPlantType != BlockDoublePlant.EnumPlantType.FERN && enumPlantType != BlockDoublePlant.EnumPlantType.GRASS) {
                  world.destroyBlock(blockPos.down(), true);
               } else if (!world.isRemote) {
                  if (entityPlayer.getCurrentEquippedItem() != null && entityPlayer.getCurrentEquippedItem().getItem() == Items.shears) {
                     this.onHarvest(world, blockPos, iBlockState2, entityPlayer);
                     world.setBlockToAir(blockPos.down());
                  } else {
                     world.destroyBlock(blockPos.down(), true);
                  }
               } else {
                  world.setBlockToAir(blockPos.down());
               }
            } else {
               world.setBlockToAir(blockPos.down());
            }
         }
      } else if (entityPlayer.capabilities.isCreativeMode() && world.getBlockState(blockPos.up()).getBlock() == this) {
         world.setBlockState(blockPos.up(), Blocks.air.getDefaultState(), 2);
      }

      super.onBlockHarvested(world, blockPos, iBlockState, entityPlayer);
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, HALF, VARIANT, FACING);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return iBlockState.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.UPPER
         ? 8 | ((EnumFacing)iBlockState.getValue(FACING)).getHorizontalIndex()
         : ((BlockDoublePlant.EnumPlantType)iBlockState.getValue(VARIANT)).getMeta();
   }

   @Override
   public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
      for (BlockDoublePlant.EnumPlantType enumPlantType : BlockDoublePlant.EnumPlantType.values()) {
         list.add(new ItemStack(item, 1, enumPlantType.getMeta()));
      }
   }

   @Override
   public int getDamageValue(World world, BlockPos blockPos) {
      return this.getVariant(world, blockPos).getMeta();
   }

   @Override
   public Block.EnumOffsetType getOffsetType() {
      return Block.EnumOffsetType.XZ;
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return (n & 8) > 0
         ? this.getDefaultState().withProperty(HALF, BlockDoublePlant.EnumBlockHalf.UPPER)
         : this.getDefaultState()
            .withProperty(HALF, BlockDoublePlant.EnumBlockHalf.LOWER)
            .withProperty(VARIANT, BlockDoublePlant.EnumPlantType.byMetadata(n & 7));
   }

   public static enum EnumBlockHalf implements IStringSerializable {
      UPPER,
      LOWER;

      public String toString() {
         return this.getName();
      }

      @Override
      public String getName() {
         return this == UPPER ? "upper" : "lower";
      }
   }

   public static enum EnumPlantType implements IStringSerializable {
      SUNFLOWER(0, "sunflower"),
      SYRINGA(1, "syringa"),
      GRASS(2, "double_grass", "grass"),
      FERN(3, "double_fern", "fern"),
      ROSE(4, "double_rose", "rose"),
      PAEONIA(5, "paeonia");

      private static final BlockDoublePlant.EnumPlantType[] META_LOOKUP = new BlockDoublePlant.EnumPlantType[values().length];
      private final int meta;
      private final String unlocalizedName;
      private final String name2;

      static {
         for (BlockDoublePlant.EnumPlantType enumPlantType : values()) {
            META_LOOKUP[enumPlantType.getMeta()] = enumPlantType;
         }
      }

      public static BlockDoublePlant.EnumPlantType byMetadata(int n) {
         if (n < 0 || n >= META_LOOKUP.length) {
            n = 0;
         }

         return META_LOOKUP[n];
      }

      private EnumPlantType(int meta, String name2, String unlocalizedName) {
         this.meta = meta;
         this.name2 = name2;
         this.unlocalizedName = unlocalizedName;
      }

      public int getMeta() {
         return this.meta;
      }

      public String getUnlocalizedName() {
         return this.unlocalizedName;
      }

      private EnumPlantType(int meta, String unlocalizedName) {
         this(meta, unlocalizedName, unlocalizedName);
      }

      @Override
      public String getName() {
         return this.name2;
      }

      public String toString() {
         return this.name2;
      }
   }
}
