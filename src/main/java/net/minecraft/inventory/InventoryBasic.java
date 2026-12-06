package net.minecraft.inventory;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public class InventoryBasic implements IInventory {
   private int slotsCount;
   private boolean hasCustomName;
   private ItemStack[] inventoryContents;
   private String inventoryTitle;
   private List<IInvBasic> changeListeners;

   @Override
   public void clear() {
      for (int i = 0; i < this.inventoryContents.length; i++) {
         this.inventoryContents[i] = null;
      }
   }

   @Override
   public void setField(int n, int n2) {
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      this.inventoryContents[n] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   @Override
   public String getName() {
      return this.inventoryTitle;
   }

   @Override
   public void markDirty() {
      if (this.changeListeners != null) {
         for (IInvBasic iInvBasic : this.changeListeners) {
            iInvBasic.onInventoryChanged(this);
         }
      }
   }

   @Override
   public ItemStack removeStackFromSlot(int n) {
      if (this.inventoryContents[n] != null) {
         ItemStack itemStack = this.inventoryContents[n];
         this.inventoryContents[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return true;
   }

   public void addInventoryChangeListener(IInvBasic iInvBasic) {
      if (this.changeListeners == null) {
         this.changeListeners = Lists.<IInvBasic>newArrayList();
      }

      this.changeListeners.add(iInvBasic);
   }

   @Override
   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatComponentTranslation(this.getName()));
   }

   public void removeInventoryChangeListener(IInvBasic iInvBasic) {
      this.changeListeners.remove(iInvBasic);
   }

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return true;
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   public InventoryBasic(String inventoryTitle, boolean hasCustomName, int n) {
      this.inventoryTitle = inventoryTitle;
      this.hasCustomName = hasCustomName;
      this.slotsCount = n;
      this.inventoryContents = new ItemStack[n];
   }

   @Override
   public boolean hasCustomName() {
      return this.hasCustomName;
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      if (this.inventoryContents[n] != null) {
         if (this.inventoryContents[n].stackSize <= n2) {
            ItemStack itemStack = this.inventoryContents[n];
            this.inventoryContents[n] = null;
            this.markDirty();
            return itemStack;
         } else {
            ItemStack itemStack2 = this.inventoryContents[n].splitStack(n2);
            if (this.inventoryContents[n].stackSize == 0) {
               this.inventoryContents[n] = null;
            }

            this.markDirty();
            return itemStack2;
         }
      } else {
         return null;
      }
   }

   public InventoryBasic(IChatComponent iChatComponent, int n) {
      this(iChatComponent.getUnformattedText(), true, n);
   }

   @Override
   public int getSizeInventory() {
      return this.slotsCount;
   }

   public void setCustomName(String string) {
      this.hasCustomName = true;
      this.inventoryTitle = string;
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      return n >= 0 && n < this.inventoryContents.length ? this.inventoryContents[n] : null;
   }

   @Override
   public int getField(int n) {
      return 0;
   }

   public ItemStack addItem(ItemStack itemStack) {
      ItemStack itemStack2 = itemStack.copy();

      for (int i = 0; i < this.slotsCount; i++) {
         ItemStack itemStack3 = this.getStackInSlot(i);
         if (itemStack3 == null) {
            this.setInventorySlotContents(i, itemStack2);
            this.markDirty();
            return null;
         }

         if (ItemStack.areItemsEqual(itemStack3, itemStack2)) {
            int n = Math.min(this.getInventoryStackLimit(), itemStack3.getMaxStackSize());
            int n2 = Math.min(itemStack2.stackSize, n - itemStack3.stackSize);
            if (n2 > 0) {
               itemStack3.stackSize += n2;
               itemStack2.stackSize -= n2;
               if (itemStack2.stackSize <= 0) {
                  this.markDirty();
                  return null;
               }
            }
         }
      }

      if (itemStack2.stackSize != itemStack.stackSize) {
         this.markDirty();
      }

      return itemStack2;
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
   }
}
