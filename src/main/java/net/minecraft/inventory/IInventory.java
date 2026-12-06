package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IWorldNameable;

public interface IInventory extends IWorldNameable {
   void setField(int n, int n2);

   int getField(int n);

   int getSizeInventory();

   void markDirty();

   ItemStack getStackInSlot(int n);

   void setInventorySlotContents(int n, ItemStack itemStack);

   int getInventoryStackLimit();

   void openInventory(EntityPlayer entityPlayer);

   void closeInventory(EntityPlayer entityPlayer);

   ItemStack decrStackSize(int n, int n2);

   ItemStack removeStackFromSlot(int n);

   boolean isUseableByPlayer(EntityPlayer entityPlayer);

   int getFieldCount();

   void clear();

   boolean isItemValidForSlot(int n, ItemStack itemStack);
}
