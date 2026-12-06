package net.minecraft.tileentity;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.BlockBrewingStand;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileEntityBrewingStand extends TileEntityLockable implements ITickable, ISidedInventory {
   private static final int[] inputSlots = new int[]{3};
   private static final int[] outputSlots = new int[]{0, 1, 2};
   private Item ingredientID;
   private int brewTime;
   private ItemStack[] brewingItemStacks = new ItemStack[4];
   private String customName;
   private boolean[] filledSlots;

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
   }

   private void brewPotions() {
      if (this.canBrew()) {
         ItemStack itemStack = this.brewingItemStacks[3];

         for (int i = 0; i < 3; i++) {
            if (this.brewingItemStacks[i] != null && this.brewingItemStacks[i].getItem() == Items.potionitem) {
               int metadata = this.brewingItemStacks[i].getMetadata();
               int n = this.getPotionResult(metadata, itemStack);
               List list = Items.potionitem.getEffects(metadata);
               List list2 = Items.potionitem.getEffects(n);
               if (metadata > 0 && list == list2 || list != null && (list.equals(list2) || list2 == null)) {
                  if (!ItemPotion.isSplash(metadata) && ItemPotion.isSplash(n)) {
                     this.brewingItemStacks[i].setItemDamage(n);
                  }
               } else if (metadata != n) {
                  this.brewingItemStacks[i].setItemDamage(n);
               }
            }
         }

         if (itemStack.getItem().hasContainerItem()) {
            this.brewingItemStacks[3] = new ItemStack(itemStack.getItem().getContainerItem());
         } else {
            this.brewingItemStacks[3].stackSize--;
            if (this.brewingItemStacks[3].stackSize <= 0) {
               this.brewingItemStacks[3] = null;
            }
         }
      }
   }

   public void setName(String string) {
      this.customName = string;
   }

   @Override
   public int getSizeInventory() {
      return this.brewingItemStacks.length;
   }

   public boolean[] createFilledSlotsArray() {
      boolean[] flagArray = new boolean[3];

      for (int i = 0; i < 3; i++) {
         if (this.brewingItemStacks[i] != null) {
            flagArray[i] = true;
         }
      }

      return flagArray;
   }

   @Override
   public String getName() {
      return this.hasCustomName() ? this.customName : "container.brewing";
   }

   @Override
   public boolean hasCustomName() {
      return this.customName != null && !this.customName.isEmpty();
   }

   @Override
   public String getGuiID() {
      return "minecraft:brewing_stand";
   }

   @Override
   public int getFieldCount() {
      return 1;
   }

   @Override
   public int[] getSlotsForFace(EnumFacing enumFacing) {
      return enumFacing == EnumFacing.UP ? inputSlots : outputSlots;
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      if (n >= 0 && n < this.brewingItemStacks.length) {
         ItemStack itemStack = this.brewingItemStacks[n];
         this.brewingItemStacks[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   @Override
   public void setField(int n, int n2) {
      if (n == 0) {
         this.brewTime = n2;
      }
   }

   @Override
   public boolean canExtractItem(int n, ItemStack itemStack, EnumFacing enumFacing) {
      return true;
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
   }

   private boolean canBrew() {
      if (this.brewingItemStacks[3] != null && this.brewingItemStacks[3].stackSize > 0) {
         ItemStack itemStack = this.brewingItemStacks[3];
         if (!itemStack.getItem().isPotionIngredient(itemStack)) {
            return false;
         } else {
            boolean flag = false;

            for (int i = 0; i < 3; i++) {
               if (this.brewingItemStacks[i] != null && this.brewingItemStacks[i].getItem() == Items.potionitem) {
                  int metadata = this.brewingItemStacks[i].getMetadata();
                  int n = this.getPotionResult(metadata, itemStack);
                  if (!ItemPotion.isSplash(metadata) && ItemPotion.isSplash(n)) {
                     flag = true;
                     break;
                  }

                  List list = Items.potionitem.getEffects(metadata);
                  List list2 = Items.potionitem.getEffects(n);
                  if ((metadata <= 0 || list != list2) && (list == null || !list.equals(list2) && list2 != null) && metadata != n) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         }
      } else {
         return false;
      }
   }

   @Override
   public void update() {
      if (this.brewTime > 0) {
         this.brewTime--;
         if (this.brewTime == 0) {
            this.brewPotions();
            this.markDirty();
         } else if (!this.canBrew()) {
            this.brewTime = 0;
            this.markDirty();
         } else if (this.ingredientID != this.brewingItemStacks[3].getItem()) {
            this.brewTime = 0;
            this.markDirty();
         }
      } else if (this.canBrew()) {
         this.brewTime = 400;
         this.ingredientID = this.brewingItemStacks[3].getItem();
      }

      if (!this.worldObj.isRemote) {
         boolean[] flagArray = this.createFilledSlotsArray();
         if (!Arrays.equals(flagArray, this.filledSlots)) {
            this.filledSlots = flagArray;
            IBlockState iBlockState = this.worldObj.getBlockState(this.getPos());
            if (!(iBlockState.getBlock() instanceof BlockBrewingStand)) {
               return;
            }

            for (int i = 0; i < BlockBrewingStand.HAS_BOTTLE.length; i++) {
               iBlockState = iBlockState.withProperty(BlockBrewingStand.HAS_BOTTLE[i], flagArray[i]);
            }

            this.worldObj.setBlockState(this.pos, iBlockState, 2);
         }
      }
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return this.worldObj.getTileEntity(this.pos) == this && entityPlayer.getDistanceSq(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
   }

   @Override
   public void clear() {
      for (int i = 0; i < this.brewingItemStacks.length; i++) {
         this.brewingItemStacks[i] = null;
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Items", 10);
      this.brewingItemStacks = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         byte b = nbtTagCompound2.getByte("Slot");
         if (b >= 0 && b < this.brewingItemStacks.length) {
            this.brewingItemStacks[b] = ItemStack.loadItemStackFromNBT(nbtTagCompound2);
         }
      }

      this.brewTime = nbtTagCompound.getShort("BrewTime");
      if (nbtTagCompound.hasKey("CustomName", 8)) {
         this.customName = nbtTagCompound.getString("CustomName");
      }
   }

   @Override
   public boolean canInsertItem(int n, ItemStack itemStack, EnumFacing enumFacing) {
      return this.isItemValidForSlot(n, itemStack);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      nbtTagCompound.setShort("BrewTime", (short)this.brewTime);
      NBTTagList nbtTagList = new NBTTagList();

      for (int i = 0; i < this.brewingItemStacks.length; i++) {
         if (this.brewingItemStacks[i] != null) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setByte("Slot", (byte)i);
            this.brewingItemStacks[i].writeToNBT(nbtTagCompound2);
            nbtTagList.appendTag(nbtTagCompound2);
         }
      }

      nbtTagCompound.setTag("Items", nbtTagList);
      if (this.hasCustomName()) {
         nbtTagCompound.setString("CustomName", this.customName);
      }
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      return n >= 0 && n < this.brewingItemStacks.length ? this.brewingItemStacks[n] : null;
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      if (n >= 0 && n < this.brewingItemStacks.length) {
         this.brewingItemStacks[n] = itemStack;
      }
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
      return new ContainerBrewingStand(inventoryPlayer, this);
   }

   @Override
   public int getField(int n) {
      return n == 0 ? this.brewTime : 0;
   }

   private int getPotionResult(int n, ItemStack itemStack) {
      return itemStack == null ? n : (itemStack.getItem().isPotionIngredient(itemStack) ? PotionHelper.applyIngredient(n, itemStack.getItem().getPotionEffect(itemStack)) : n);
   }

   @Override
   public ItemStack removeStackFromSlot(int n) {
      if (n >= 0 && n < this.brewingItemStacks.length) {
         ItemStack itemStack = this.brewingItemStacks[n];
         this.brewingItemStacks[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return n == 3 ? itemStack.getItem().isPotionIngredient(itemStack) : itemStack.getItem() == Items.potionitem || itemStack.getItem() == Items.glass_bottle;
   }
}
