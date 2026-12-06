package net.minecraft.inventory;

import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.village.MerchantRecipe;

public class SlotMerchantResult extends Slot {
   private final InventoryMerchant theMerchantInventory;
   private final IMerchant theMerchant;
   private EntityPlayer thePlayer;
   private int amountCrafted;

   @Override
   public void onCrafting(ItemStack itemStack, int n) {
      this.amountCrafted += n;
      this.onCrafting(itemStack);
   }

   public SlotMerchantResult(EntityPlayer thePlayer, IMerchant theMerchant, InventoryMerchant inventory, int slotIndex, int xDisplayPosition, int yDisplayPosition) {
      super(inventory, slotIndex, xDisplayPosition, yDisplayPosition);
      this.thePlayer = thePlayer;
      this.theMerchant = theMerchant;
      this.theMerchantInventory = inventory;
   }

   private boolean doTrade(MerchantRecipe merchantRecipe, ItemStack itemStack, ItemStack itemStack2) {
      ItemStack itemToBuy = merchantRecipe.getItemToBuy();
      ItemStack secondItemToBuy = merchantRecipe.getSecondItemToBuy();
      if (itemStack != null && itemStack.getItem() == itemToBuy.getItem()) {
         if (secondItemToBuy != null && itemStack2 != null && secondItemToBuy.getItem() == itemStack2.getItem()) {
            itemStack.stackSize = itemStack.stackSize - itemToBuy.stackSize;
            itemStack2.stackSize = itemStack2.stackSize - secondItemToBuy.stackSize;
            return true;
         }

         if (secondItemToBuy == null && itemStack2 == null) {
            itemStack.stackSize = itemStack.stackSize - itemToBuy.stackSize;
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isItemValid(ItemStack itemStack) {
      return false;
   }

   @Override
   public ItemStack decrStackSize(int n) {
      if (this.getHasStack()) {
         this.amountCrafted = this.amountCrafted + Math.min(n, this.getStack().stackSize);
      }

      return super.decrStackSize(n);
   }

   @Override
   public void onCrafting(ItemStack itemStack) {
      itemStack.onCrafting(this.thePlayer.worldObj, this.thePlayer, this.amountCrafted);
      this.amountCrafted = 0;
   }

   @Override
   public void onPickupFromSlot(EntityPlayer entityPlayer, ItemStack itemStack) {
      this.onCrafting(itemStack);
      MerchantRecipe currentRecipe = this.theMerchantInventory.getCurrentRecipe();
      if (currentRecipe != null) {
         ItemStack itemStack2 = this.theMerchantInventory.getStackInSlot(0);
         ItemStack itemStack3 = this.theMerchantInventory.getStackInSlot(1);
         if (this.doTrade(currentRecipe, itemStack2, itemStack3) || this.doTrade(currentRecipe, itemStack3, itemStack2)) {
            this.theMerchant.useRecipe(currentRecipe);
            entityPlayer.triggerAchievement(StatList.timesTradedWithVillagerStat);
            if (itemStack2 != null && itemStack2.stackSize <= 0) {
               itemStack2 = null;
            }

            if (itemStack3 != null && itemStack3.stackSize <= 0) {
               itemStack3 = null;
            }

            this.theMerchantInventory.setInventorySlotContents(0, itemStack2);
            this.theMerchantInventory.setInventorySlotContents(1, itemStack3);
         }
      }
   }
}
