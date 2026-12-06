package net.minecraft.entity.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.LockCode;
import net.minecraft.world.World;

public abstract class EntityMinecartContainer extends EntityMinecart implements ILockableContainer {
   private boolean dropContentsWhenDead;
   private ItemStack[] minecartContainerItems = new ItemStack[36];

   @Override
   public String getName() {
      return this.hasCustomName() ? this.getCustomNameTag() : "container.minecart";
   }

   @Override
   public void setDead() {
      if (this.dropContentsWhenDead) {
         InventoryHelper.dropInventoryItems(this.worldObj, this, this);
      }

      super.setDead();
   }

   @Override
   public boolean isLocked() {
      return false;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return !this.isDead && entityPlayer.getDistanceSqToEntity(this) <= 64.0;
   }

   @Override
   public void setLockCode(LockCode lockCode) {
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      return this.minecartContainerItems[n];
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      this.minecartContainerItems[n] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      if (this.minecartContainerItems[n] != null) {
         if (this.minecartContainerItems[n].stackSize <= n2) {
            ItemStack itemStack = this.minecartContainerItems[n];
            this.minecartContainerItems[n] = null;
            return itemStack;
         } else {
            ItemStack itemStack2 = this.minecartContainerItems[n].splitStack(n2);
            if (this.minecartContainerItems[n].stackSize == 0) {
               this.minecartContainerItems[n] = null;
            }

            return itemStack2;
         }
      } else {
         return null;
      }
   }

   @Override
   public boolean interactFirst(EntityPlayer entityPlayer) {
      if (!this.worldObj.isRemote) {
         entityPlayer.displayGUIChest(this);
      }

      return true;
   }

   @Override
   public void clear() {
      for (int i = 0; i < this.minecartContainerItems.length; i++) {
         this.minecartContainerItems[i] = null;
      }
   }

   @Override
   public void travelToDimension(int n) {
      this.dropContentsWhenDead = false;
      super.travelToDimension(n);
   }

   public EntityMinecartContainer(World world, double d, double d2, double d3) {
      super(world, d, d2, d3);
      this.dropContentsWhenDead = true;
   }

   @Override
   public ItemStack removeStackFromSlot(int n) {
      if (this.minecartContainerItems[n] != null) {
         ItemStack itemStack = this.minecartContainerItems[n];
         this.minecartContainerItems[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return true;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      NBTTagList nbtTagList = new NBTTagList();

      for (int i = 0; i < this.minecartContainerItems.length; i++) {
         if (this.minecartContainerItems[i] != null) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setByte("Slot", (byte)i);
            this.minecartContainerItems[i].writeToNBT(nbtTagCompound2);
            nbtTagList.appendTag(nbtTagCompound2);
         }
      }

      nbtTagCompound.setTag("Items", nbtTagList);
   }

   @Override
   public int getField(int n) {
      return 0;
   }

   @Override
   public LockCode getLockCode() {
      return LockCode.EMPTY_CODE;
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public void setField(int n, int n2) {
   }

   @Override
   public void killMinecart(DamageSource damageSource) {
      super.killMinecart(damageSource);
      if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
         InventoryHelper.dropInventoryItems(this.worldObj, this, this);
      }
   }

   public EntityMinecartContainer(World world) {
      super(world);
      this.dropContentsWhenDead = true;
   }

   @Override
   public void markDirty() {
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Items", 10);
      this.minecartContainerItems = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         int n = nbtTagCompound2.getByte("Slot") & 255;
         if (n >= 0 && n < this.minecartContainerItems.length) {
            this.minecartContainerItems[n] = ItemStack.loadItemStackFromNBT(nbtTagCompound2);
         }
      }
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public void applyDrag() {
      int n = 15 - Container.calcRedstoneFromInventory(this);
      float f = 0.98F + n * 0.001F;
      this.motionX *= f;
      this.motionY *= 0.0;
      this.motionZ *= f;
   }
}
