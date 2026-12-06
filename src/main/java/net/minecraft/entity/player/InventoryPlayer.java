package net.minecraft.entity.player;

import java.util.Arrays;
import net.minecraft.block.Block;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ReportedException;

public class InventoryPlayer implements IInventory {
   public ItemStack[] armorInventory;
   private ItemStack itemStack;
   public EntityPlayer player;
   public int currentItem;
   public boolean inventoryChanged;
   public ItemStack[] mainInventory = new ItemStack[36];

   @Override
   public String getName() {
      return "container.inventory";
   }

   private int storePartialItemStack(ItemStack itemStack) {
      Item item = itemStack.getItem();
      int n = itemStack.stackSize;
      int n2 = this.storeItemStack(itemStack);
      if (n2 < 0) {
         n2 = this.getFirstEmptyStack();
      }

      if (n2 < 0) {
         return n;
      } else {
         if (this.mainInventory[n2] == null) {
            this.mainInventory[n2] = new ItemStack(item, 0, itemStack.getMetadata());
            if (itemStack.hasTagCompound()) {
               this.mainInventory[n2].setTagCompound((NBTTagCompound)itemStack.getTagCompound().copy());
            }
         }

         int n3 = Math.min(n, this.mainInventory[n2].getMaxStackSize() - this.mainInventory[n2].stackSize);
         if (n3 > this.getInventoryStackLimit() - this.mainInventory[n2].stackSize) {
            n3 = this.getInventoryStackLimit() - this.mainInventory[n2].stackSize;
         }

         if (n3 == 0) {
            return n;
         } else {
            n -= n3;
            this.mainInventory[n2].stackSize += n3;
            this.mainInventory[n2].animationsToGo = 5;
            return n;
         }
      }
   }

   @Override
   public void clear() {
      Arrays.fill(this.mainInventory, null);
      Arrays.fill(this.armorInventory, null);
   }

   public void dropAllItems() {
      for (int i = 0; i < this.mainInventory.length; i++) {
         if (this.mainInventory[i] != null) {
            this.player.dropItem(this.mainInventory[i], true, false);
            this.mainInventory[i] = null;
         }
      }

      for (int j = 0; j < this.armorInventory.length; j++) {
         if (this.armorInventory[j] != null) {
            this.player.dropItem(this.armorInventory[j], true, false);
            this.armorInventory[j] = null;
         }
      }
   }

   public boolean canHeldItemHarvest(Block block) {
      if (block.getMaterial().isToolNotRequired()) {
         return true;
      } else {
         ItemStack itemStack = this.getStackInSlot(this.currentItem);
         return itemStack != null && itemStack.canHarvestBlock(block);
      }
   }

   @Override
   public void markDirty() {
      this.inventoryChanged = true;
   }

   public void readFromNBT(NBTTagList nbtTagList) {
      this.mainInventory = new ItemStack[36];
      this.armorInventory = new ItemStack[4];

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound = nbtTagList.getCompoundTagAt(i);
         int n = nbtTagCompound.getByte("Slot") & 255;
         ItemStack itemStack = ItemStack.loadItemStackFromNBT(nbtTagCompound);
         if (itemStack != null) {
            if (n >= 0 && n < this.mainInventory.length) {
               this.mainInventory[n] = itemStack;
            }

            if (n >= 100 && n < this.armorInventory.length + 100) {
               this.armorInventory[n - 100] = itemStack;
            }
         }
      }
   }

   public void changeCurrentItem(int n) {
      if (n > 0) {
         n = 1;
      }

      if (n < 0) {
         n = -1;
      }

      this.currentItem -= n;

      while (this.currentItem < 0) {
         this.currentItem += 9;
      }

      while (this.currentItem >= 9) {
         this.currentItem -= 9;
      }
   }

   private int storeItemStack(ItemStack itemStack) {
      for (int i = 0; i < this.mainInventory.length; i++) {
         if (this.mainInventory[i] != null
            && this.mainInventory[i].getItem() == itemStack.getItem()
            && this.mainInventory[i].isStackable()
            && this.mainInventory[i].stackSize < this.mainInventory[i].getMaxStackSize()
            && this.mainInventory[i].stackSize < this.getInventoryStackLimit()
            && (!this.mainInventory[i].getHasSubtypes() || this.mainInventory[i].getMetadata() == itemStack.getMetadata())
            && ItemStack.areItemStackTagsEqual(this.mainInventory[i], itemStack)) {
            return i;
         }
      }

      return -1;
   }

   public int clearMatchingItems(Item item, int n, int n2, NBTTagCompound nbtTagCompound) {
      int n3 = 0;

      for (int i = 0; i < this.mainInventory.length; i++) {
         ItemStack itemStack2 = this.mainInventory[i];
         if (itemStack2 != null
            && (item == null || itemStack2.getItem() == item)
            && (n <= -1 || itemStack2.getMetadata() == n)
            && (nbtTagCompound == null || NBTUtil.areNBTEquals(nbtTagCompound, itemStack2.getTagCompound(), true))) {
            int n4 = n2 <= 0 ? itemStack2.stackSize : Math.min(n2 - n3, itemStack2.stackSize);
            n3 += n4;
            if (n2 != 0) {
               this.mainInventory[i].stackSize -= n4;
               if (this.mainInventory[i].stackSize == 0) {
                  this.mainInventory[i] = null;
               }

               if (n2 > 0 && n3 >= n2) {
                  return n3;
               }
            }
         }
      }

      for (int j = 0; j < this.armorInventory.length; j++) {
         ItemStack itemStack = this.armorInventory[j];
         if (itemStack != null
            && (item == null || itemStack.getItem() == item)
            && (n <= -1 || itemStack.getMetadata() == n)
            && (nbtTagCompound == null || NBTUtil.areNBTEquals(nbtTagCompound, itemStack.getTagCompound(), false))) {
            int n5 = n2 <= 0 ? itemStack.stackSize : Math.min(n2 - n3, itemStack.stackSize);
            n3 += n5;
            if (n2 != 0) {
               this.armorInventory[j].stackSize -= n5;
               if (this.armorInventory[j].stackSize == 0) {
                  this.armorInventory[j] = null;
               }

               if (n2 > 0 && n3 >= n2) {
                  return n3;
               }
            }
         }
      }

      if (this.itemStack != null) {
         if (item != null && this.itemStack.getItem() != item) {
            return n3;
         }

         if (n > -1 && this.itemStack.getMetadata() != n) {
            return n3;
         }

         if (nbtTagCompound != null && !NBTUtil.areNBTEquals(nbtTagCompound, this.itemStack.getTagCompound(), false)) {
            return n3;
         }

         int n6 = n2 <= 0 ? this.itemStack.stackSize : Math.min(n2 - n3, this.itemStack.stackSize);
         n3 += n6;
         if (n2 != 0) {
            this.itemStack.stackSize -= n6;
            if (this.itemStack.stackSize == 0) {
               this.itemStack = null;
            }

            if (n2 > 0 && n3 >= n2) {
               return n3;
            }
         }
      }

      return n3;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return !this.player.isDead && entityPlayer.getDistanceSqToEntity(this.player) <= 64.0;
   }

   @Override
   public IChatComponent getDisplayName() {
      return (IChatComponent)(this.hasCustomName() ? new ChatComponentText(this.getName()) : new ChatComponentTranslation(this.getName()));
   }

   public float calculateAmount(Block block, ItemStack itemStack) {
      float f = 1.0F;
      if (itemStack != null) {
         f *= itemStack.getStrVsBlock(block);
      }

      return f;
   }

   public void setCurrentItem(Item item, int n, boolean flag, boolean flag2) {
      ItemStack currentItem = this.getCurrentItem();
      int n2 = flag ? this.getInventorySlotContainItemAndDamage(item, n) : this.getInventorySlotContainItem(item);
      if (n2 >= 0 && n2 < 9) {
         this.currentItem = n2;
      } else if (flag2 && item != null) {
         int firstEmptyStack = this.getFirstEmptyStack();
         if (firstEmptyStack >= 0 && firstEmptyStack < 9) {
            this.currentItem = firstEmptyStack;
         }

         if (currentItem == null || !currentItem.isItemEnchantable() || this.getInventorySlotContainItemAndDamage(currentItem.getItem(), currentItem.getItemDamage()) != this.currentItem) {
            int n4 = this.getInventorySlotContainItemAndDamage(item, n);
            int n5;
            if (n4 >= 0) {
               n5 = this.mainInventory[n4].stackSize;
               this.mainInventory[n4] = this.mainInventory[this.currentItem];
            } else {
               n5 = 1;
            }

            this.mainInventory[this.currentItem] = new ItemStack(item, n5, n);
         }
      }
   }

   public ItemStack armorItemInSlot(int n) {
      return this.armorInventory[n];
   }

   public void setItem(Item item) {
      int n = this.getInventorySlotContainItem(item);
      if (n >= 0 && --this.mainInventory[n].stackSize <= 0) {
         this.mainInventory[n] = null;
      }
   }

   public boolean addItemStackToInventory(ItemStack itemStack) {
      if (itemStack != null && itemStack.stackSize != 0 && itemStack.getItem() != null) {
         try {
            if (itemStack.isItemDamaged()) {
               int firstEmptyStack = this.getFirstEmptyStack();
               if (firstEmptyStack >= 0) {
                  this.mainInventory[firstEmptyStack] = ItemStack.copyItemStack(itemStack);
                  this.mainInventory[firstEmptyStack].animationsToGo = 5;
                  itemStack.stackSize = 0;
                  return true;
               } else if (this.player.capabilities.isCreativeMode()) {
                  itemStack.stackSize = 0;
                  return true;
               } else {
                  return false;
               }
            } else {
               int n;
               do {
                  n = itemStack.stackSize;
                  itemStack.stackSize = this.storePartialItemStack(itemStack);
               } while (itemStack.stackSize > 0 && itemStack.stackSize < n);

               if (itemStack.stackSize == n && this.player.capabilities.isCreativeMode()) {
                  itemStack.stackSize = 0;
                  return true;
               } else {
                  return itemStack.stackSize < n;
               }
            }
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Adding item to inventory");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Item being added");
            crashReportCategory.addCrashSection("Item ID", Item.getIdFromItem(itemStack.getItem()));
            crashReportCategory.addCrashSection("Item data", itemStack.getMetadata());
            crashReportCategory.addCrashSectionCallable("Item name", itemStack::getDisplayName);
            throw new ReportedException(crashReport);
         }
      } else {
         return false;
      }
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      ItemStack[] itemStackArray = this.mainInventory;
      if (n >= this.mainInventory.length) {
         itemStackArray = this.armorInventory;
         n -= this.mainInventory.length;
      }

      if (itemStackArray[n] != null) {
         if (itemStackArray[n].stackSize <= n2) {
            ItemStack itemStack2 = itemStackArray[n];
            itemStackArray[n] = null;
            return itemStack2;
         } else {
            ItemStack itemStack = itemStackArray[n].splitStack(n2);
            if (itemStackArray[n].stackSize == 0) {
               itemStackArray[n] = null;
            }

            return itemStack;
         }
      } else {
         return null;
      }
   }

   public boolean hasItemStack(ItemStack itemStack) {
      for (int i = 0; i < this.armorInventory.length; i++) {
         if (this.armorInventory[i] != null && this.armorInventory[i].isItemEqual(itemStack)) {
            return true;
         }
      }

      for (int j = 0; j < this.mainInventory.length; j++) {
         if (this.mainInventory[j] != null && this.mainInventory[j].isItemEqual(itemStack)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return true;
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      ItemStack[] itemStackArray = this.mainInventory;
      if (n >= itemStackArray.length) {
         n -= itemStackArray.length;
         itemStackArray = this.armorInventory;
      }

      itemStackArray[n] = itemStack;
   }

   public void damageArmor(float f) {
      f /= 4.0F;
      if (f < 1.0F) {
         f = 1.0F;
      }

      for (int i = 0; i < this.armorInventory.length; i++) {
         if (this.armorInventory[i] != null && this.armorInventory[i].getItem() instanceof ItemArmor) {
            this.armorInventory[i].damageItem((int)f, this.player);
            if (this.armorInventory[i].stackSize == 0) {
               this.armorInventory[i] = null;
            }
         }
      }
   }

   public boolean checkBlock(Block block, ItemStack itemStack) {
      return block.getMaterial().isToolNotRequired() ? true : itemStack != null && itemStack.canHarvestBlock(block);
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public boolean hasCustomName() {
      return false;
   }

   public float getStrVsBlock(Block block) {
      float f = 1.0F;
      if (this.mainInventory[this.currentItem] != null) {
         f *= this.mainInventory[this.currentItem].getStrVsBlock(block);
      }

      return f;
   }

   public int getFirstEmptyStack() {
      for (int i = 0; i < this.mainInventory.length; i++) {
         if (this.mainInventory[i] == null) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public int getField(int n) {
      return 0;
   }

   @Override
   public void setField(int n, int n2) {
   }

   public int getInventorySlotContainItem(Item item) {
      for (int i = 0; i < this.mainInventory.length; i++) {
         if (this.mainInventory[i] != null && this.mainInventory[i].getItem() == item) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public ItemStack removeStackFromSlot(int n) {
      ItemStack[] itemStackArray = this.mainInventory;
      if (n >= this.mainInventory.length) {
         itemStackArray = this.armorInventory;
         n -= this.mainInventory.length;
      }

      if (itemStackArray[n] != null) {
         ItemStack itemStack = itemStackArray[n];
         itemStackArray[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   public int getTotalArmorValue() {
      int n = 0;

      for (int i = 0; i < this.armorInventory.length; i++) {
         if (this.armorInventory[i] != null && this.armorInventory[i].getItem() instanceof ItemArmor) {
            int n2 = ((ItemArmor)this.armorInventory[i].getItem()).damageReduceAmount;
            n += n2;
         }
      }

      return n;
   }

   public boolean hasItem(Item item) {
      int n = this.getInventorySlotContainItem(item);
      return n >= 0;
   }

   public NBTTagList writeToNBT(NBTTagList nbtTagList) {
      for (int i = 0; i < this.mainInventory.length; i++) {
         if (this.mainInventory[i] != null) {
            NBTTagCompound nbtTagCompound = new NBTTagCompound();
            nbtTagCompound.setByte("Slot", (byte)i);
            this.mainInventory[i].writeToNBT(nbtTagCompound);
            nbtTagList.appendTag(nbtTagCompound);
         }
      }

      for (int j = 0; j < this.armorInventory.length; j++) {
         if (this.armorInventory[j] != null) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setByte("Slot", (byte)(j + 100));
            this.armorInventory[j].writeToNBT(nbtTagCompound2);
            nbtTagList.appendTag(nbtTagCompound2);
         }
      }

      return nbtTagList;
   }

   public void copyInventory(InventoryPlayer inventoryPlayer) {
      for (int i = 0; i < this.mainInventory.length; i++) {
         this.mainInventory[i] = ItemStack.copyItemStack(inventoryPlayer.mainInventory[i]);
      }

      for (int j = 0; j < this.armorInventory.length; j++) {
         this.armorInventory[j] = ItemStack.copyItemStack(inventoryPlayer.armorInventory[j]);
      }

      this.currentItem = inventoryPlayer.currentItem;
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
   }

   public void decrementAnimations() {
      for (int i = 0; i < this.mainInventory.length; i++) {
         if (this.mainInventory[i] != null) {
            this.mainInventory[i].updateAnimation(this.player.worldObj, this.player, i, this.currentItem == i);
         }
      }
   }

   public InventoryPlayer(EntityPlayer player) {
      this.armorInventory = new ItemStack[4];
      this.player = player;
   }

   @Override
   public int getSizeInventory() {
      return this.mainInventory.length + 4;
   }

   private int getInventorySlotContainItemAndDamage(Item item, int n) {
      for (int i = 0; i < this.mainInventory.length; i++) {
         if (this.mainInventory[i] != null && this.mainInventory[i].getItem() == item && this.mainInventory[i].getMetadata() == n) {
            return i;
         }
      }

      return -1;
   }

   public void setItemStack(ItemStack itemStack) {
      this.itemStack = itemStack;
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      ItemStack[] itemStackArray = this.mainInventory;
      if (n >= itemStackArray.length) {
         n -= itemStackArray.length;
         itemStackArray = this.armorInventory;
      }

      return itemStackArray[n];
   }

   public ItemStack getCurrentItem() {
      return this.currentItem < 9 && this.currentItem >= 0 ? this.mainInventory[this.currentItem] : null;
   }
}
