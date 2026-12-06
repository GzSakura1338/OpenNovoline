package net.minecraft.inventory;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class ContainerHorseInventory extends Container {
   private IInventory horseInventory;
   private EntityHorse theHorse;

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if (n < this.horseInventory.getSizeInventory()) {
            if (!this.mergeItemStack(stack, this.horseInventory.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (this.getSlot(1).isItemValid(stack) && !this.getSlot(1).getHasStack()) {
            if (!this.mergeItemStack(stack, 1, 2, false)) {
               return null;
            }
         } else if (this.getSlot(0).isItemValid(stack)) {
            if (!this.mergeItemStack(stack, 0, 1, false)) {
               return null;
            }
         } else if (this.horseInventory.getSizeInventory() <= 2 || !this.mergeItemStack(stack, 2, this.horseInventory.getSizeInventory(), false)) {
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

   public ContainerHorseInventory(IInventory iInventory, IInventory iInventory2, final EntityHorse entityHorse, EntityPlayer entityPlayer) {
      this.horseInventory = iInventory2;
      this.theHorse = entityHorse;
      int n = 3;
      iInventory2.openInventory(entityPlayer);
      int n2 = (n - 4) * 18;
      this.addSlotToContainer(new Slot(iInventory2, 0, 8, 18) {
         @Override
         public boolean isItemValid(ItemStack itemStack) {
            return super.isItemValid(itemStack) && itemStack.getItem() == Items.saddle && !this.getHasStack();
         }
      });
      this.addSlotToContainer(new Slot(iInventory2, 1, 8, 36) {
         @Override
         public boolean isItemValid(ItemStack itemStack2) {
            return super.isItemValid(itemStack2) && entityHorse.isEnabled() && EntityHorse.isArmorItem(itemStack2.getItem());
         }

         @Override
         public boolean canBeHovered() {
            return entityHorse.isEnabled();
         }
      });
      if (entityHorse.isChested()) {
         for (int i = 0; i < n; i++) {
            for (int j = 0; j < 5; j++) {
               this.addSlotToContainer(new Slot(iInventory2, 2 + j + i * 5, 80 + j * 18, 18 + i * 18));
            }
         }
      }

      for (int k = 0; k < 3; k++) {
         for (int l = 0; l < 9; l++) {
            this.addSlotToContainer(new Slot(iInventory, l + k * 9 + 9, 8 + l * 18, 102 + k * 18 + n2));
         }
      }

      for (int m = 0; m < 9; m++) {
         this.addSlotToContainer(new Slot(iInventory, m, 8 + m * 18, 160 + n2));
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.horseInventory.isUseableByPlayer(entityPlayer) && this.theHorse.isEntityAlive() && this.theHorse.getDistanceToEntity(entityPlayer) < 8.0F;
   }

   @Override
   public void onContainerClosed(EntityPlayer entityPlayer) {
      super.onContainerClosed(entityPlayer);
      this.horseInventory.closeInventory(entityPlayer);
   }
}
