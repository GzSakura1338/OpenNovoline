package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityEnderChest;

public class InventoryEnderChest extends InventoryBasic {
   private TileEntityEnderChest associatedChest;

   public InventoryEnderChest() {
      super("container.enderchest", false, 27);
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return (this.associatedChest == null || this.associatedChest.canBeUsed(entityPlayer)) && super.isUseableByPlayer(entityPlayer);
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
      if (this.associatedChest != null) {
         this.associatedChest.closeChest();
      }

      super.closeInventory(entityPlayer);
      this.associatedChest = null;
   }

   public void loadInventoryFromNBT(NBTTagList nbtTagList) {
      for (int i = 0; i < this.getSizeInventory(); i++) {
         this.setInventorySlotContents(i, (ItemStack)null);
      }

      for (int j = 0; j < nbtTagList.tagCount(); j++) {
         NBTTagCompound nbtTagCompound = nbtTagList.getCompoundTagAt(j);
         int n = nbtTagCompound.getByte("Slot") & 255;
         if (n >= 0 && n < this.getSizeInventory()) {
            this.setInventorySlotContents(n, ItemStack.loadItemStackFromNBT(nbtTagCompound));
         }
      }
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
      if (this.associatedChest != null) {
         this.associatedChest.openChest();
      }

      super.openInventory(entityPlayer);
   }

   public NBTTagList saveInventoryToNBT() {
      NBTTagList nbtTagList = new NBTTagList();

      for (int i = 0; i < this.getSizeInventory(); i++) {
         ItemStack itemStack = this.getStackInSlot(i);
         if (itemStack != null) {
            NBTTagCompound nbtTagCompound = new NBTTagCompound();
            nbtTagCompound.setByte("Slot", (byte)i);
            itemStack.writeToNBT(nbtTagCompound);
            nbtTagList.appendTag(nbtTagCompound);
         }
      }

      return nbtTagList;
   }

   public void setChestTileEntity(TileEntityEnderChest tileEntityEnderChest) {
      this.associatedChest = tileEntityEnderChest;
   }
}
