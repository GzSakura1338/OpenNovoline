package net.minecraft.tileentity;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerDispenser;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public class TileEntityDispenser extends TileEntityLockable implements IInventory {
   private static final Random RNG = new Random();
   public String customName;
   private ItemStack[] stacks = new ItemStack[9];

   @Override
   public boolean hasCustomName() {
      return this.customName != null;
   }

   @Override
   public String getGuiID() {
      return "minecraft:dispenser";
   }

   @Override
   public String getName() {
      return this.hasCustomName() ? this.customName : "container.dispenser";
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Items", 10);
      this.stacks = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         int n = nbtTagCompound2.getByte("Slot") & 255;
         if (n >= 0 && n < this.stacks.length) {
            this.stacks[n] = ItemStack.loadItemStackFromNBT(nbtTagCompound2);
         }
      }

      if (nbtTagCompound.hasKey("CustomName", 8)) {
         this.customName = nbtTagCompound.getString("CustomName");
      }
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return this.worldObj.getTileEntity(this.pos) == this && entityPlayer.getDistanceSq(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public int getSizeInventory() {
      return 9;
   }

   @Override
   public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
      return new ContainerDispenser(inventoryPlayer, this);
   }

   @Override
   public ItemStack removeStackFromSlot(int n) {
      if (this.stacks[n] != null) {
         ItemStack itemStack = this.stacks[n];
         this.stacks[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   public void setCustomName(String string) {
      this.customName = string;
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   public int addItemStack(ItemStack itemStack) {
      for (int i = 0; i < this.stacks.length; i++) {
         if (this.stacks[i] == null || this.stacks[i].getItem() == null) {
            this.setInventorySlotContents(i, itemStack);
            return i;
         }
      }

      return -1;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      NBTTagList nbtTagList = new NBTTagList();

      for (int i = 0; i < this.stacks.length; i++) {
         if (this.stacks[i] != null) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setByte("Slot", (byte)i);
            this.stacks[i].writeToNBT(nbtTagCompound2);
            nbtTagList.appendTag(nbtTagCompound2);
         }
      }

      nbtTagCompound.setTag("Items", nbtTagList);
      if (this.hasCustomName()) {
         nbtTagCompound.setString("CustomName", this.customName);
      }
   }

   public int getDispenseSlot() {
      int n = -1;
      int n2 = 1;

      for (int i = 0; i < this.stacks.length; i++) {
         if (this.stacks[i] != null && RNG.nextInt(n2++) == 0) {
            n = i;
         }
      }

      return n;
   }

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return true;
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      return this.stacks[n];
   }

   @Override
   public int getField(int n) {
      return 0;
   }

   @Override
   public void clear() {
      for (int i = 0; i < this.stacks.length; i++) {
         this.stacks[i] = null;
      }
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public void setField(int n, int n2) {
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      this.stacks[n] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      if (this.stacks[n] != null) {
         if (this.stacks[n].stackSize <= n2) {
            ItemStack itemStack = this.stacks[n];
            this.stacks[n] = null;
            this.markDirty();
            return itemStack;
         } else {
            ItemStack itemStack2 = this.stacks[n].splitStack(n2);
            if (this.stacks[n].stackSize == 0) {
               this.stacks[n] = null;
            }

            this.markDirty();
            return itemStack2;
         }
      } else {
         return null;
      }
   }
}
