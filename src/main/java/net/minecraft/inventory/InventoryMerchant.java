package net.minecraft.inventory;

import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

public class InventoryMerchant implements IInventory {
   private int currentRecipeIndex;
   private final IMerchant theMerchant;
   private final EntityPlayer thePlayer;
   private ItemStack[] theInventory = new ItemStack[3];
   private MerchantRecipe currentRecipe;

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return true;
   }

   @Override
   public boolean hasCustomName() {
      return false;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return this.theMerchant.getCustomer() == entityPlayer;
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      if (this.theInventory[n] != null) {
         if (n == 2) {
            ItemStack itemStack = this.theInventory[n];
            this.theInventory[n] = null;
            return itemStack;
         } else if (this.theInventory[n].stackSize <= n2) {
            ItemStack itemStack2 = this.theInventory[n];
            this.theInventory[n] = null;
            if (this.inventoryResetNeededOnSlotChange(n)) {
               this.resetRecipeAndSlots();
            }

            return itemStack2;
         } else {
            ItemStack itemStack3 = this.theInventory[n].splitStack(n2);
            if (this.theInventory[n].stackSize == 0) {
               this.theInventory[n] = null;
            }

            if (this.inventoryResetNeededOnSlotChange(n)) {
               this.resetRecipeAndSlots();
            }

            return itemStack3;
         }
      } else {
         return null;
      }
   }

   @Override
   public int getSizeInventory() {
      return this.theInventory.length;
   }

   public void setCurrentRecipeIndex(int n) {
      this.currentRecipeIndex = n;
      this.resetRecipeAndSlots();
   }

   @Override
   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatComponentTranslation(this.getName()));
   }

   @Override
   public ItemStack removeStackFromSlot(int n) {
      if (this.theInventory[n] != null) {
         ItemStack itemStack = this.theInventory[n];
         this.theInventory[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   @Override
   public void clear() {
      for (int i = 0; i < this.theInventory.length; i++) {
         this.theInventory[i] = null;
      }
   }

   public InventoryMerchant(EntityPlayer thePlayer, IMerchant theMerchant) {
      this.thePlayer = thePlayer;
      this.theMerchant = theMerchant;
   }

   @Override
   public String getName() {
      return "mob.villager";
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      return this.theInventory[n];
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   @Override
   public void markDirty() {
      this.resetRecipeAndSlots();
   }

   public void resetRecipeAndSlots() {
      this.currentRecipe = null;
      ItemStack itemStack = this.theInventory[0];
      ItemStack itemStack2 = this.theInventory[1];
      if (itemStack == null) {
         itemStack = itemStack2;
         itemStack2 = null;
      }

      if (itemStack == null) {
         this.setInventorySlotContents(2, (ItemStack)null);
      } else {
         MerchantRecipeList merchantRecipeList = this.theMerchant.getRecipes(this.thePlayer);
         if (merchantRecipeList != null) {
            MerchantRecipe merchantRecipe = merchantRecipeList.canRecipeBeUsed(itemStack, itemStack2, this.currentRecipeIndex);
            if (merchantRecipe != null && !merchantRecipe.isRecipeDisabled()) {
               this.currentRecipe = merchantRecipe;
               this.setInventorySlotContents(2, merchantRecipe.getItemToSell().copy());
            } else if (itemStack2 != null) {
               merchantRecipe = merchantRecipeList.canRecipeBeUsed(itemStack2, itemStack, this.currentRecipeIndex);
               if (merchantRecipe != null && !merchantRecipe.isRecipeDisabled()) {
                  this.currentRecipe = merchantRecipe;
                  this.setInventorySlotContents(2, merchantRecipe.getItemToSell().copy());
               } else {
                  this.setInventorySlotContents(2, (ItemStack)null);
               }
            } else {
               this.setInventorySlotContents(2, (ItemStack)null);
            }
         }
      }

      this.theMerchant.verifySellingItem(this.getStackInSlot(2));
   }

   private boolean inventoryResetNeededOnSlotChange(int n) {
      return n == 0 || n == 1;
   }

   @Override
   public int getField(int n) {
      return 0;
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
   }

   public MerchantRecipe getCurrentRecipe() {
      return this.currentRecipe;
   }

   @Override
   public void setField(int n, int n2) {
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      this.theInventory[n] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }

      if (this.inventoryResetNeededOnSlotChange(n)) {
         this.resetRecipeAndSlots();
      }
   }
}
