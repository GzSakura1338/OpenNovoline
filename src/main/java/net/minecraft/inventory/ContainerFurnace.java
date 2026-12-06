package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.tileentity.TileEntityFurnace;

public class ContainerFurnace extends Container {
   private int totalCookTime;
   private int currentItemBurnTime;
   private int furnaceBurnTime;
   private final IInventory tileFurnace;
   private int cookTime;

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
         } else if (n != 1 && n != 0) {
            if (FurnaceRecipes.instance().getSmeltingResult(stack) != null) {
               if (!this.mergeItemStack(stack, 0, 1, false)) {
                  return null;
               }
            } else if (TileEntityFurnace.isItemFuel(stack)) {
               if (!this.mergeItemStack(stack, 1, 2, false)) {
                  return null;
               }
            } else if (n >= 3 && n < 30) {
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
   public void updateProgressBar(int n, int n2) {
      this.tileFurnace.setField(n, n2);
   }

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.tileFurnace.isUseableByPlayer(entityPlayer);
   }

   public ContainerFurnace(InventoryPlayer inventoryPlayer, IInventory iInventory) {
      this.tileFurnace = iInventory;
      this.addSlotToContainer(new Slot(iInventory, 0, 56, 17));
      this.addSlotToContainer(new SlotFurnaceFuel(iInventory, 1, 56, 53));
      this.addSlotToContainer(new SlotFurnaceOutput(inventoryPlayer.player, iInventory, 2, 116, 35));

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(inventoryPlayer, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
         }
      }

      for (int k = 0; k < 9; k++) {
         this.addSlotToContainer(new Slot(inventoryPlayer, k, 8 + k * 18, 142));
      }
   }

   @Override
   public void detectAndSendChanges() {
      super.detectAndSendChanges();

      for (ICrafting iCrafting : this.crafters) {
         if (this.cookTime != this.tileFurnace.getField(2)) {
            iCrafting.sendProgressBarUpdate(this, 2, this.tileFurnace.getField(2));
         }

         if (this.furnaceBurnTime != this.tileFurnace.getField(0)) {
            iCrafting.sendProgressBarUpdate(this, 0, this.tileFurnace.getField(0));
         }

         if (this.currentItemBurnTime != this.tileFurnace.getField(1)) {
            iCrafting.sendProgressBarUpdate(this, 1, this.tileFurnace.getField(1));
         }

         if (this.totalCookTime != this.tileFurnace.getField(3)) {
            iCrafting.sendProgressBarUpdate(this, 3, this.tileFurnace.getField(3));
         }
      }

      this.cookTime = this.tileFurnace.getField(2);
      this.furnaceBurnTime = this.tileFurnace.getField(0);
      this.currentItemBurnTime = this.tileFurnace.getField(1);
      this.totalCookTime = this.tileFurnace.getField(3);
   }

   @Override
   public void onCraftGuiOpened(ICrafting iCrafting) {
      super.onCraftGuiOpened(iCrafting);
      iCrafting.sendAllWindowProperties(this, this.tileFurnace);
   }
}
