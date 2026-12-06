package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ContainerChest extends Container {
   private IInventory lowerChestInventory;
   private int numRows;

   @Override
   public void onContainerClosed(EntityPlayer entityPlayer) {
      super.onContainerClosed(entityPlayer);
      this.lowerChestInventory.closeInventory(entityPlayer);
   }

   public ContainerChest(IInventory iInventory, IInventory iInventory2, EntityPlayer entityPlayer) {
      this.lowerChestInventory = iInventory2;
      this.numRows = iInventory2.getSizeInventory() / 9;
      iInventory2.openInventory(entityPlayer);
      int n = (this.numRows - 4) * 18;

      for (int i = 0; i < this.numRows; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(iInventory2, j + i * 9, 8 + j * 18, 18 + i * 18));
         }
      }

      for (int k = 0; k < 3; k++) {
         for (int l = 0; l < 9; l++) {
            this.addSlotToContainer(new Slot(iInventory, l + k * 9 + 9, 8 + l * 18, 103 + k * 18 + n));
         }
      }

      for (int m = 0; m < 9; m++) {
         this.addSlotToContainer(new Slot(iInventory, m, 8 + m * 18, 161 + n));
      }
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if (n < this.numRows * 9) {
            if (!this.mergeItemStack(stack, this.numRows * 9, this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack, 0, this.numRows * 9, false)) {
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

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.lowerChestInventory.isUseableByPlayer(entityPlayer);
   }

   public IInventory getLowerChestInventory() {
      return this.lowerChestInventory;
   }
}
