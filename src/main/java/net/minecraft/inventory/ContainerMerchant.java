package net.minecraft.inventory;

import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ContainerMerchant extends Container {
   private InventoryMerchant merchantInventory;
   private IMerchant theMerchant;
   private final World theWorld;

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if (n == 2) {
            if (!this.mergeItemStack(stack, 3, 39, true)) {
               return null;
            }

            slot.onSlotChange(stack, itemStack);
         } else if (n != 0 && n != 1) {
            if (n >= 3 && n < 30) {
               if (!this.mergeItemStack(stack, 30, 39, false)) {
                  return null;
               }
            } else if (n >= 30 && n < 39 && !this.mergeItemStack(stack, 3, 30, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack, 3, 39, false)) {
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

   @Override
   public void onCraftMatrixChanged(IInventory iInventory) {
      this.merchantInventory.resetRecipeAndSlots();
      super.onCraftMatrixChanged(iInventory);
   }

   public ContainerMerchant(InventoryPlayer inventoryPlayer, IMerchant iMerchant, World theWorld) {
      this.theMerchant = iMerchant;
      this.theWorld = theWorld;
      this.merchantInventory = new InventoryMerchant(inventoryPlayer.player, iMerchant);
      this.addSlotToContainer(new Slot(this.merchantInventory, 0, 36, 53));
      this.addSlotToContainer(new Slot(this.merchantInventory, 1, 62, 53));
      this.addSlotToContainer(new SlotMerchantResult(inventoryPlayer.player, iMerchant, this.merchantInventory, 2, 120, 53));

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(inventoryPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
         }
      }

      for (int k = 0; k < 9; k++) {
         this.addSlotToContainer(new Slot(inventoryPlayer, k, 8 + k * 18, 142));
      }
   }

   public InventoryMerchant getMerchantInventory() {
      return this.merchantInventory;
   }

   public void setCurrentRecipeIndex(int n) {
      this.merchantInventory.setCurrentRecipeIndex(n);
   }

   @Override
   public void onContainerClosed(EntityPlayer entityPlayer) {
      super.onContainerClosed(entityPlayer);
      this.theMerchant.setCustomer((EntityPlayer)null);
      super.onContainerClosed(entityPlayer);
      if (!this.theWorld.isRemote) {
         ItemStack itemStack = this.merchantInventory.removeStackFromSlot(0);
         if (itemStack != null) {
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
         }

         itemStack = this.merchantInventory.removeStackFromSlot(1);
         if (itemStack != null) {
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
         }
      }
   }

   @Override
   public void onCraftGuiOpened(ICrafting iCrafting) {
      super.onCraftGuiOpened(iCrafting);
   }

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.theMerchant.getCustomer() == entityPlayer;
   }

   @Override
   public void detectAndSendChanges() {
      super.detectAndSendChanges();
   }

   @Override
   public void updateProgressBar(int n, int n2) {
   }
}
