package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockJukebox extends BlockContainer {
   public static final PropertyBool HAS_RECORD = PropertyBool.create("has_record");

   @Override
   public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
      if (!world.isRemote) {
         super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, 0);
      }
   }

   @Override
   public IBlockState getStateFromMeta(int n) {
      return this.getDefaultState().withProperty(HAS_RECORD, n > 0);
   }

   public void insertRecord(World world, BlockPos blockPos, IBlockState iBlockState, ItemStack itemStack) {
      if (!world.isRemote) {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof BlockJukebox.TileEntityJukebox) {
            ((BlockJukebox.TileEntityJukebox)tileEntity).setRecord(new ItemStack(itemStack.getItem(), 1, itemStack.getMetadata()));
            world.setBlockState(blockPos, iBlockState.withProperty(HAS_RECORD, Boolean.TRUE), 2);
         }
      }
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, HAS_RECORD);
   }

   public BlockJukebox() {
      super(Material.wood, MapColor.dirtColor);
      this.setDefaultState(this.blockState.getBaseState().withProperty(HAS_RECORD, Boolean.FALSE));
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public int getMetaFromState(IBlockState iBlockState) {
      return iBlockState.getValue(HAS_RECORD) ? 1 : 0;
   }

   @Override
   public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
      this.dropRecord(world, blockPos, iBlockState);
      super.breakBlock(world, blockPos, iBlockState);
   }

   @Override
   public int getRenderType() {
      return 3;
   }

   @Override
   public TileEntity createNewTileEntity(World world, int n) {
      return new BlockJukebox.TileEntityJukebox();
   }

   @Override
   public int getComparatorInputOverride(World world, BlockPos blockPos) {
      TileEntity tileEntity = world.getTileEntity(blockPos);
      if (tileEntity instanceof BlockJukebox.TileEntityJukebox) {
         ItemStack record = ((BlockJukebox.TileEntityJukebox)tileEntity).getRecord();
         if (record != null) {
            return Item.getIdFromItem(record.getItem()) + 1 - Item.getIdFromItem(Items.record_13);
         }
      }

      return 0;
   }

   @Override
   public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
      if ((Boolean)iBlockState.getValue(HAS_RECORD)) {
         this.dropRecord(world, blockPos, iBlockState);
         iBlockState = iBlockState.withProperty(HAS_RECORD, Boolean.FALSE);
         world.setBlockState(blockPos, iBlockState, 2);
         return true;
      } else {
         return false;
      }
   }

   private void dropRecord(World world, BlockPos blockPos, IBlockState iBlockState) {
      if (!world.isRemote) {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof BlockJukebox.TileEntityJukebox) {
            BlockJukebox.TileEntityJukebox tileEntityJukebox = (BlockJukebox.TileEntityJukebox)tileEntity;
            ItemStack record = tileEntityJukebox.getRecord();
            if (record != null) {
               world.playAuxSFX(1005, blockPos, 0);
               world.playRecord(blockPos, null);
               tileEntityJukebox.setRecord(null);
               double d = world.rand.nextFloat() * 0.7F + 0.15F;
               double d2 = world.rand.nextFloat() * 0.7F + 0.060000002F + 0.6;
               double d3 = world.rand.nextFloat() * 0.7F + 0.15F;
               ItemStack itemStack = record.copy();
               EntityItem entityItem = new EntityItem(world, blockPos.getX() + d, blockPos.getY() + d2, blockPos.getZ() + d3, itemStack);
               entityItem.setDefaultPickupDelay();
               world.spawnEntityInWorld(entityItem);
            }
         }
      }
   }

   public static class TileEntityJukebox extends TileEntity {
      private ItemStack record;

      public void setRecord(ItemStack itemStack) {
         this.record = itemStack;
         this.markDirty();
      }

      @Override
      public void writeToNBT(NBTTagCompound nbtTagCompound) {
         super.writeToNBT(nbtTagCompound);
         if (this.getRecord() != null) {
            nbtTagCompound.setTag("RecordItem", this.getRecord().writeToNBT(new NBTTagCompound()));
         }
      }

      public ItemStack getRecord() {
         return this.record;
      }

      @Override
      public void readFromNBT(NBTTagCompound nbtTagCompound) {
         super.readFromNBT(nbtTagCompound);
         if (nbtTagCompound.hasKey("RecordItem", 10)) {
            this.setRecord(ItemStack.loadItemStackFromNBT(nbtTagCompound.getCompoundTag("RecordItem")));
         } else if (nbtTagCompound.getInteger("Record") > 0) {
            this.setRecord(new ItemStack(Item.getItemById(nbtTagCompound.getInteger("Record")), 1, 0));
         }
      }
   }
}
