package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Slot {
   public int slotNumber;
   private final int slotIndex;
   public final IInventory inventory;
   public int yDisplayPosition;
   public int xDisplayPosition;

   public boolean getHasStack() {
      return this.getStack() != null;
   }

   public void onPickupFromSlot(EntityPlayer entityPlayer, ItemStack itemStack) {
      this.onSlotChanged();
   }

   public Slot(IInventory inventory, int slotIndex, int xDisplayPosition, int yDisplayPosition) {
      this.inventory = inventory;
      this.slotIndex = slotIndex;
      this.xDisplayPosition = xDisplayPosition;
      this.yDisplayPosition = yDisplayPosition;
   }

   public void onCrafting(ItemStack itemStack, int n) {
   }

   public int getItemStackLimit(ItemStack itemStack) {
      return this.getSlotStackLimit();
   }

   public void onCrafting(ItemStack itemStack) {
   }

   public boolean canTakeStack(EntityPlayer entityPlayer) {
      return true;
   }

   public ItemStack getStack() {
      return this.inventory.getStackInSlot(this.slotIndex);
   }

   public ItemStack decrStackSize(int n) {
      return this.inventory.decrStackSize(this.slotIndex, n);
   }

   public String getSlotTexture() {
      return null;
   }

   public boolean canBeHovered() {
      return true;
   }

   public boolean isItemValid(ItemStack itemStack) {
      return true;
   }

   public boolean isHere(IInventory iInventory, int n) {
      return iInventory == this.inventory && n == this.slotIndex;
   }

   public int getSlotStackLimit() {
      return this.inventory.getInventoryStackLimit();
   }

   public void onSlotChanged() {
      this.inventory.markDirty();
   }

   public boolean checkItem(Item item) {
      return this.getStack().getItem() != null && this.getStack().getItem() == item;
   }

   public void putStack(ItemStack itemStack) {
      this.inventory.setInventorySlotContents(this.slotIndex, itemStack);
      this.onSlotChanged();
   }

   public void onSlotChange(ItemStack itemStack, ItemStack itemStack2) {
      if (itemStack != null && itemStack2 != null && itemStack.getItem() == itemStack2.getItem()) {
         int n = itemStack2.stackSize - itemStack.stackSize;
         if (n > 0) {
            this.onCrafting(itemStack, n);
         }
      }
   }
}
