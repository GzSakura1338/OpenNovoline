package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.AchievementList;

public class ContainerBrewingStand extends Container {
   private IInventory tileBrewingStand;
   private final Slot theSlot;
   private int brewTime;

   @Override
   public void onCraftGuiOpened(ICrafting iCrafting) {
      super.onCraftGuiOpened(iCrafting);
      iCrafting.sendAllWindowProperties(this, this.tileBrewingStand);
   }

   @Override
   public void detectAndSendChanges() {
      super.detectAndSendChanges();

      for (ICrafting iCrafting : this.crafters) {
         if (this.brewTime != this.tileBrewingStand.getField(0)) {
            iCrafting.sendProgressBarUpdate(this, 0, this.tileBrewingStand.getField(0));
         }
      }

      this.brewTime = this.tileBrewingStand.getField(0);
   }

   @Override
   public void updateProgressBar(int n, int n2) {
      this.tileBrewingStand.setField(n, n2);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
      ItemStack itemStack = null;
      Slot slot = (Slot)this.inventorySlots.get(n);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack = slot.getStack();
         itemStack = stack.copy();
         if ((n < 0 || n > 2) && n != 3) {
            if (!this.theSlot.getHasStack() && this.theSlot.isItemValid(stack)) {
               if (!this.mergeItemStack(stack, 3, 4, false)) {
                  return null;
               }
            } else if (ContainerBrewingStand.Potion.canHoldPotion(itemStack)) {
               if (!this.mergeItemStack(stack, 0, 3, false)) {
                  return null;
               }
            } else if (n >= 4 && n < 31) {
               if (!this.mergeItemStack(stack, 31, 40, false)) {
                  return null;
               }
            } else if (n >= 31 && n < 40) {
               if (!this.mergeItemStack(stack, 4, 31, false)) {
                  return null;
               }
            } else if (!this.mergeItemStack(stack, 4, 40, false)) {
               return null;
            }
         } else {
            if (!this.mergeItemStack(stack, 4, 40, true)) {
               return null;
            }

            slot.onSlotChange(stack, itemStack);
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

   public ContainerBrewingStand(InventoryPlayer inventoryPlayer, IInventory iInventory) {
      this.tileBrewingStand = iInventory;
      this.addSlotToContainer(new ContainerBrewingStand.Potion(inventoryPlayer.player, iInventory, 0, 56, 46));
      this.addSlotToContainer(new ContainerBrewingStand.Potion(inventoryPlayer.player, iInventory, 1, 79, 53));
      this.addSlotToContainer(new ContainerBrewingStand.Potion(inventoryPlayer.player, iInventory, 2, 102, 46));
      this.theSlot = this.addSlotToContainer(new ContainerBrewingStand.Ingredient(iInventory, 3, 79, 17));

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
   public boolean canInteractWith(EntityPlayer entityPlayer) {
      return this.tileBrewingStand.isUseableByPlayer(entityPlayer);
   }

   public class Ingredient extends Slot {
      public Ingredient(IInventory inventory, int slotIndex, int xDisplayPosition, int yDisplayPosition) {
         super(inventory, slotIndex, xDisplayPosition, yDisplayPosition);
      }

      @Override
      public boolean isItemValid(ItemStack itemStack) {
         return itemStack != null && itemStack.getItem().isPotionIngredient(itemStack);
      }

      @Override
      public int getSlotStackLimit() {
         return 64;
      }
   }

   public static class Potion extends Slot {
      private EntityPlayer player;

      @Override
      public boolean isItemValid(ItemStack itemStack) {
         return canHoldPotion(itemStack);
      }

      public Potion(EntityPlayer player, IInventory inventory, int slotIndex, int xDisplayPosition, int yDisplayPosition) {
         super(inventory, slotIndex, xDisplayPosition, yDisplayPosition);
         this.player = player;
      }

      @Override
      public void onPickupFromSlot(EntityPlayer entityPlayer, ItemStack itemStack) {
         if (itemStack.getItem() == Items.potionitem && itemStack.getMetadata() > 0) {
            this.player.triggerAchievement(AchievementList.potion);
         }

         super.onPickupFromSlot(entityPlayer, itemStack);
      }

      public static boolean canHoldPotion(ItemStack itemStack) {
         return itemStack != null && (itemStack.getItem() == Items.potionitem || itemStack.getItem() == Items.glass_bottle);
      }

      @Override
      public int getSlotStackLimit() {
         return 1;
      }
   }
}
