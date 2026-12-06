package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class ContainerBeacon extends Container {
   private IInventory tileBeacon;
   private final ContainerBeacon.BeaconSlot beaconSlot;

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.tileBeacon.isUseableByPlayer(entityPlayer);
   }

   public IInventory getBeaconInventory() {
      return this.tileBeacon;
   }

   @Override
   public void onContainerClosed(EntityPlayer entityPlayer) {
      super.onContainerClosed(entityPlayer);
      if (entityPlayer != null && !entityPlayer.worldObj.isRemote) {
         ItemStack itemStack = this.beaconSlot.decrStackSize(this.beaconSlot.getSlotStackLimit());
         if (itemStack != null) {
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
         }
      }
   }

   public ContainerBeacon(IInventory iInventory, IInventory iInventory2) {
      this.tileBeacon = iInventory2;
      this.addSlotToContainer(this.beaconSlot = new ContainerBeacon.BeaconSlot(iInventory2, 0, 136, 110));
      int n = 36;
      int n2 = 137;

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(iInventory, j + i * 9 + 9, n + j * 18, n2 + i * 18));
         }
      }

      for (int k = 0; k < 9; k++) {
         this.addSlotToContainer(new Slot(iInventory, k, n + k * 18, 58 + n2));
      }
   }

   @Override
   public void updateProgressBar(int n, int n2) {
      this.tileBeacon.setField(n, n2);
   }

   @Override
   public void onCraftGuiOpened(ICrafting iCrafting) {
      super.onCraftGuiOpened(iCrafting);
      iCrafting.sendAllWindowProperties(this, this.tileBeacon);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if (n == 0) {
            if (!this.mergeItemStack(stack, 1, 37, true)) {
               return null;
            }

            slot.onSlotChange(stack, itemStack);
         } else if (!this.beaconSlot.getHasStack() && this.beaconSlot.isItemValid(stack) && stack.stackSize == 1) {
            if (!this.mergeItemStack(stack, 0, 1, false)) {
               return null;
            }
         } else if (n >= 1 && n < 28) {
            if (!this.mergeItemStack(stack, 28, 37, false)) {
               return null;
            }
         } else if (n >= 28 && n < 37) {
            if (!this.mergeItemStack(stack, 1, 28, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack, 1, 37, false)) {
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

   public class BeaconSlot extends Slot {
      @Override
      public boolean isItemValid(ItemStack itemStack) {
         return itemStack != null
            && (itemStack.getItem() == Items.emerald || itemStack.getItem() == Items.diamond || itemStack.getItem() == Items.gold_ingot || itemStack.getItem() == Items.iron_ingot);
      }

      @Override
      public int getSlotStackLimit() {
         return 1;
      }

      public BeaconSlot(IInventory inventory, int slotIndex, int xDisplayPosition, int yDisplayPosition) {
         super(inventory, slotIndex, xDisplayPosition, yDisplayPosition);
      }
   }
}
