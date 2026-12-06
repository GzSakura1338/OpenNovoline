package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public class InventoryCrafting implements IInventory {
   private final int inventoryHeight;
   private final ItemStack[] stackList;
   private final Container eventHandler;
   private final int inventoryWidth;

   @Override
   public boolean hasCustomName() {
      return false;
   }

   @Override
   public int getSizeInventory() {
      return this.stackList.length;
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public void clear() {
      for (int i = 0; i < this.stackList.length; i++) {
         this.stackList[i] = null;
      }
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      return n >= this.getSizeInventory() ? null : this.stackList[n];
   }

   @Override
   public void setField(int n, int n2) {
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   public int getHeight() {
      return this.inventoryHeight;
   }

   @Override
   public int getField(int n) {
      return 0;
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public String getName() {
      return "container.crafting";
   }

   public InventoryCrafting(Container eventHandler, int n, int n2) {
      int n3 = n * n2;
      this.stackList = new ItemStack[n3];
      this.eventHandler = eventHandler;
      this.inventoryWidth = n;
      this.inventoryHeight = n2;
   }

   @Override
   public ItemStack removeStackFromSlot(int n) {
      if (this.stackList[n] != null) {
         ItemStack itemStack = this.stackList[n];
         this.stackList[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      if (this.stackList[n] != null) {
         if (this.stackList[n].stackSize <= n2) {
            ItemStack itemStack = this.stackList[n];
            this.stackList[n] = null;
            this.eventHandler.onCraftMatrixChanged(this);
            return itemStack;
         } else {
            ItemStack itemStack2 = this.stackList[n].splitStack(n2);
            if (this.stackList[n].stackSize == 0) {
               this.stackList[n] = null;
            }

            this.eventHandler.onCraftMatrixChanged(this);
            return itemStack2;
         }
      } else {
         return null;
      }
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      this.stackList[n] = itemStack;
      this.eventHandler.onCraftMatrixChanged(this);
   }

   @Override
   public void markDirty() {
   }

   public int getWidth() {
      return this.inventoryWidth;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return true;
   }

   @Override
   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatComponentTranslation(this.getName()));
   }

   public ItemStack getStackInRowAndColumn(int n, int n2) {
      return n >= 0 && n < this.inventoryWidth && n2 >= 0 && n2 <= this.inventoryHeight
         ? this.getStackInSlot(n + n2 * this.inventoryWidth)
         : null;
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return true;
   }
}
