package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;

public class ContainerPlayer extends Container {
   public IInventory craftResult;
   public InventoryCrafting craftMatrix = new InventoryCrafting(this, 2, 2);
   private final EntityPlayer thePlayer;
   public boolean isLocalWorld;

   @Override
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return true;
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if (n == 0) {
            if (!this.mergeItemStack(stack, 9, 45, true)) {
               return null;
            }

            slot.onSlotChange(stack, itemStack);
         } else if (n >= 1 && n < 5) {
            if (!this.mergeItemStack(stack, 9, 45, false)) {
               return null;
            }
         } else if (n >= 5 && n < 9) {
            if (!this.mergeItemStack(stack, 9, 45, false)) {
               return null;
            }
         } else if (itemStack.getItem() instanceof ItemArmor && !((Slot)this.inventorySlots.get(5 + ((ItemArmor)itemStack.getItem()).armorType)).getHasStack()) {
            int n2 = 5 + ((ItemArmor)itemStack.getItem()).armorType;
            if (!this.mergeItemStack(stack, n2, n2 + 1, false)) {
               return null;
            }
         } else if (n >= 9 && n < 36) {
            if (!this.mergeItemStack(stack, 36, 45, false)) {
               return null;
            }
         } else if (n >= 36 && n < 45) {
            if (!this.mergeItemStack(stack, 9, 36, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack, 9, 45, false)) {
            return null;
         }

         if (stack.stackSize == 0) {
            slot.putStack(null);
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
   public void onContainerClosed(EntityPlayer entityPlayer) {
      super.onContainerClosed(entityPlayer);

      for (int i = 0; i < 4; i++) {
         ItemStack itemStack = this.craftMatrix.removeStackFromSlot(i);
         if (itemStack != null) {
            entityPlayer.dropPlayerItemWithRandomChoice(itemStack, false);
         }
      }

      this.craftResult.setInventorySlotContents(0, null);
   }

   @Override
   public void onCraftMatrixChanged(IInventory iInventory) {
      this.craftResult.setInventorySlotContents(0, CraftingManager.getInstance().findMatchingRecipe(this.craftMatrix, this.thePlayer.worldObj));
   }

   @Override
   public boolean canMergeSlot(ItemStack itemStack, Slot slot) {
      return slot.inventory != this.craftResult && super.canMergeSlot(itemStack, slot);
   }

   public ContainerPlayer(InventoryPlayer inventoryPlayer, boolean isLocalWorld, EntityPlayer thePlayer) {
      this.craftResult = new InventoryCraftResult();
      this.isLocalWorld = isLocalWorld;
      this.thePlayer = thePlayer;
      this.addSlotToContainer(new SlotCrafting(inventoryPlayer.player, this.craftMatrix, this.craftResult, 0, 144, 36));

      for (int i = 0; i < 2; i++) {
         for (int j = 0; j < 2; j++) {
            this.addSlotToContainer(new Slot(this.craftMatrix, j + i * 2, 88 + j * 18, 26 + i * 18));
         }
      }

      for (int k = 0; k < 4; k++) {
         final int slotIndex = k;
         this.addSlotToContainer(
            new Slot(inventoryPlayer, inventoryPlayer.getSizeInventory() - 1 - k, 8, 8 + k * 18) {
               @Override
               public boolean isItemValid(ItemStack itemStack) {
                  return itemStack != null
                     && (
                        itemStack.getItem() instanceof ItemArmor
                           ? ((ItemArmor)itemStack.getItem()).armorType == slotIndex
                           : (itemStack.getItem() == Item.getItemFromBlock(Blocks.pumpkin) || itemStack.getItem() == Items.skull) && slotIndex == 0
                     );
               }

               @Override
               public int getSlotStackLimit() {
                  return 1;
               }

               @Override
               public String getSlotTexture() {
                  return ItemArmor.EMPTY_SLOT_NAMES[slotIndex];
               }
            }
         );
      }

      for (int l = 0; l < 3; l++) {
         for (int m = 0; m < 9; m++) {
            this.addSlotToContainer(new Slot(inventoryPlayer, m + (l + 1) * 9, 8 + m * 18, 84 + l * 18));
         }
      }

      for (int index = 0; index < 9; index++) {
         this.addSlotToContainer(new Slot(inventoryPlayer, index, 8 + index * 18, 142));
      }

      this.onCraftMatrixChanged(this.craftMatrix);
   }
}
