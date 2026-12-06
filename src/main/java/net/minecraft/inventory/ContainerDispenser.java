package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ContainerDispenser extends Container {
   private IInventory dispenserInventory;

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if (n < 9) {
            if (!this.mergeItemStack(stack, 9, 45, true)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack, 0, 9, false)) {
            return null;
         }

         if (stack.stackSize == 0) {
            slot.putStack((ItemStack)null);
         } else {
            slot.onSlotChanged();
         }

         if (stack.stackSize == itemStack.stackSize) {
            return null;
         }

         slot.onPickupFromSlot(entityPlayer, stack);
      }

      return itemStack;
   }

   public ContainerDispenser(IInventory iInventory, IInventory iInventory2) {
      this.dispenserInventory = iInventory2;

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            this.addSlotToContainer(new Slot(iInventory2, j + i * 3, 62 + j * 18, 17 + i * 18));
         }
      }

      for (int k = 0; k < 3; k++) {
         for (int l = 0; l < 9; l++) {
            this.addSlotToContainer(new Slot(iInventory, l + k * 9 + 9, 8 + l * 18, 84 + k * 18));
         }
      }

      for (int m = 0; m < 9; m++) {
         this.addSlotToContainer(new Slot(iInventory, m, 8 + m * 18, 142));
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.dispenserInventory.isUseableByPlayer(entityPlayer);
   }
}
