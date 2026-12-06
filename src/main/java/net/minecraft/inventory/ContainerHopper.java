package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

public class ContainerHopper extends Container {
   private final IInventory hopperInventory;

   public ContainerHopper(InventoryPlayer inventoryPlayer, IInventory iInventory, EntityPlayer entityPlayer) {
      this.hopperInventory = iInventory;
      iInventory.openInventory(entityPlayer);
      int n = 51;

      for (int i = 0; i < iInventory.getSizeInventory(); i++) {
         this.addSlotToContainer(new Slot(iInventory, i, 44 + i * 18, 20));
      }

      for (int j = 0; j < 3; j++) {
         for (int k = 0; k < 9; k++) {
            this.addSlotToContainer(new Slot(inventoryPlayer, k + j * 9 + 9, 8 + k * 18, j * 18 + n));
         }
      }

      for (int l = 0; l < 9; l++) {
         this.addSlotToContainer(new Slot(inventoryPlayer, l, 8 + l * 18, 58 + n));
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.hopperInventory.isUseableByPlayer(entityPlayer);
   }

   @Override
   public void onContainerClosed(EntityPlayer entityPlayer) {
      super.onContainerClosed(entityPlayer);
      this.hopperInventory.closeInventory(entityPlayer);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if (n < this.hopperInventory.getSizeInventory()) {
            if (!this.mergeItemStack(stack, this.hopperInventory.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack, 0, this.hopperInventory.getSizeInventory(), false)) {
            return null;
         }

         if (stack.stackSize == 0) {
            slot.putStack((ItemStack)null);
         } else {
            slot.onSlotChanged();
         }
      }

      return itemStack;
   }
}
