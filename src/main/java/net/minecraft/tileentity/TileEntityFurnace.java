package net.minecraft.tileentity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFurnace;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.SlotFurnaceFuel;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;

public class TileEntityFurnace extends TileEntityLockable implements ITickable, ISidedInventory {
   private static final int[] slotsTop = new int[]{0};
   private static final int[] slotsBottom = new int[]{2, 1};
   private static final int[] slotsSides = new int[]{1};
   private String furnaceCustomName;
   private int cookTime;
   private int currentItemBurnTime;
   private int furnaceBurnTime;
   private ItemStack[] furnaceItemStacks = new ItemStack[3];
   private int totalCookTime;

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return n != 2 && (n != 1 || isItemFuel(itemStack) || SlotFurnaceFuel.isBucket(itemStack));
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   public void setCustomInventoryName(String string) {
      this.furnaceCustomName = string;
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      if (this.furnaceItemStacks[n] != null) {
         if (this.furnaceItemStacks[n].stackSize <= n2) {
            ItemStack itemStack = this.furnaceItemStacks[n];
            this.furnaceItemStacks[n] = null;
            return itemStack;
         } else {
            ItemStack itemStack2 = this.furnaceItemStacks[n].splitStack(n2);
            if (this.furnaceItemStacks[n].stackSize == 0) {
               this.furnaceItemStacks[n] = null;
            }

            return itemStack2;
         }
      } else {
         return null;
      }
   }

   @Override
   public void setField(int n, int n2) {
      switch (n) {
         case 0:
            this.furnaceBurnTime = n2;
            break;
         case 1:
            this.currentItemBurnTime = n2;
            break;
         case 2:
            this.cookTime = n2;
            break;
         case 3:
            this.totalCookTime = n2;
      }
   }

   @Override
   public String getGuiID() {
      return "minecraft:furnace";
   }

   @Override
   public void update() {
      boolean burning = this.isBurning();
      boolean flag = false;
      if (this.isBurning()) {
         this.furnaceBurnTime--;
      }

      if (!this.worldObj.isRemote) {
         if (this.isBurning() || this.furnaceItemStacks[1] != null && this.furnaceItemStacks[0] != null) {
            if (!this.isBurning() && this.canSmelt()) {
               this.currentItemBurnTime = this.furnaceBurnTime = getItemBurnTime(this.furnaceItemStacks[1]);
               if (this.isBurning()) {
                  flag = true;
                  if (this.furnaceItemStacks[1] != null) {
                     this.furnaceItemStacks[1].stackSize--;
                     if (this.furnaceItemStacks[1].stackSize == 0) {
                        Item containerItem = this.furnaceItemStacks[1].getItem().getContainerItem();
                        this.furnaceItemStacks[1] = containerItem != null ? new ItemStack(containerItem) : null;
                     }
                  }
               }
            }

            if (this.isBurning() && this.canSmelt()) {
               this.cookTime++;
               if (this.cookTime == this.totalCookTime) {
                  this.cookTime = 0;
                  this.totalCookTime = this.getCookTime(this.furnaceItemStacks[0]);
                  this.smeltItem();
                  flag = true;
               }
            } else {
               this.cookTime = 0;
            }
         } else if (!this.isBurning() && this.cookTime > 0) {
            this.cookTime = MathHelper.clamp_int(this.cookTime - 2, 0, this.totalCookTime);
         }

         if (burning != this.isBurning()) {
            flag = true;
            BlockFurnace.setState(this.isBurning(), this.worldObj, this.pos);
         }
      }

      if (flag) {
         this.markDirty();
      }
   }

   public static int getItemBurnTime(ItemStack itemStack) {
      if (itemStack == null) {
         return 0;
      } else {
         Item item = itemStack.getItem();
         if (item instanceof ItemBlock && Block.getBlockFromItem(item) != Blocks.air) {
            Block block = Block.getBlockFromItem(item);
            if (block == Blocks.wooden_slab) {
               return 150;
            }

            if (block.getMaterial() == Material.wood) {
               return 300;
            }

            if (block == Blocks.coal_block) {
               return 16000;
            }
         }

         return item instanceof ItemTool && ((ItemTool)item).getToolMaterialName().equals("WOOD")
            ? 200
            : (
               item instanceof ItemSword && ((ItemSword)item).getToolMaterialName().equals("WOOD")
                  ? 200
                  : (
                     item instanceof ItemHoe && ((ItemHoe)item).getMaterialName().equals("WOOD")
                        ? 200
                        : (
                           item == Items.stick
                              ? 100
                              : (
                                 item == Items.coal
                                    ? 1600
                                    : (
                                       item == Items.lava_bucket
                                          ? 20000
                                          : (item == Item.getItemFromBlock(Blocks.sapling) ? 100 : (item == Items.blaze_rod ? 2400 : 0))
                                    )
                              )
                        )
                  )
            );
      }
   }

   public static boolean isBurning(IInventory iInventory) {
      return iInventory.getField(0) > 0;
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      return this.furnaceItemStacks[n];
   }

   @Override
   public int getField(int n) {
      switch (n) {
         case 0:
            return this.furnaceBurnTime;
         case 1:
            return this.currentItemBurnTime;
         case 2:
            return this.cookTime;
         case 3:
            return this.totalCookTime;
         default:
            return 0;
      }
   }

   public boolean isBurning() {
      return this.furnaceBurnTime > 0;
   }

   @Override
   public int getFieldCount() {
      return 4;
   }

   @Override
   public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
      return new ContainerFurnace(inventoryPlayer, this);
   }

   public static boolean isItemFuel(ItemStack itemStack) {
      return getItemBurnTime(itemStack) > 0;
   }

   @Override
   public String getName() {
      return this.hasCustomName() ? this.furnaceCustomName : "container.furnace";
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return this.worldObj.getTileEntity(this.pos) == this && entityPlayer.getDistanceSq(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
   }

   @Override
   public boolean canExtractItem(int n, ItemStack itemStack, EnumFacing enumFacing) {
      if (enumFacing == EnumFacing.DOWN && n == 1) {
         Item item = itemStack.getItem();
         return item == Items.water_bucket || item == Items.bucket;
      } else {
         return true;
      }
   }

   public int getCookTime(ItemStack itemStack) {
      return 200;
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      boolean flag = itemStack != null && itemStack.isItemEqual(this.furnaceItemStacks[n]) && ItemStack.areItemStackTagsEqual(itemStack, this.furnaceItemStacks[n]);
      this.furnaceItemStacks[n] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }

      if (n == 0 && !flag) {
         this.totalCookTime = this.getCookTime(itemStack);
         this.cookTime = 0;
         this.markDirty();
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Items", 10);
      this.furnaceItemStacks = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         byte b = nbtTagCompound2.getByte("Slot");
         if (b >= 0 && b < this.furnaceItemStacks.length) {
            this.furnaceItemStacks[b] = ItemStack.loadItemStackFromNBT(nbtTagCompound2);
         }
      }

      this.furnaceBurnTime = nbtTagCompound.getShort("BurnTime");
      this.cookTime = nbtTagCompound.getShort("CookTime");
      this.totalCookTime = nbtTagCompound.getShort("CookTimeTotal");
      this.currentItemBurnTime = getItemBurnTime(this.furnaceItemStacks[1]);
      if (nbtTagCompound.hasKey("CustomName", 8)) {
         this.furnaceCustomName = nbtTagCompound.getString("CustomName");
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      nbtTagCompound.setShort("BurnTime", (short)this.furnaceBurnTime);
      nbtTagCompound.setShort("CookTime", (short)this.cookTime);
      nbtTagCompound.setShort("CookTimeTotal", (short)this.totalCookTime);
      NBTTagList nbtTagList = new NBTTagList();

      for (int i = 0; i < this.furnaceItemStacks.length; i++) {
         if (this.furnaceItemStacks[i] != null) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setByte("Slot", (byte)i);
            this.furnaceItemStacks[i].writeToNBT(nbtTagCompound2);
            nbtTagList.appendTag(nbtTagCompound2);
         }
      }

      nbtTagCompound.setTag("Items", nbtTagList);
      if (this.hasCustomName()) {
         nbtTagCompound.setString("CustomName", this.furnaceCustomName);
      }
   }

   private boolean canSmelt() {
      if (this.furnaceItemStacks[0] == null) {
         return false;
      } else {
         ItemStack itemStack = FurnaceRecipes.instance().getSmeltingResult(this.furnaceItemStacks[0]);
         return itemStack != null
            && (
               this.furnaceItemStacks[2] == null
                  || this.furnaceItemStacks[2].isItemEqual(itemStack)
                     && (
                        this.furnaceItemStacks[2].stackSize < this.getInventoryStackLimit()
                              && this.furnaceItemStacks[2].stackSize < this.furnaceItemStacks[2].getMaxStackSize()
                           || this.furnaceItemStacks[2].stackSize < itemStack.getMaxStackSize()
                     )
            );
      }
   }

   @Override
   public boolean hasCustomName() {
      return this.furnaceCustomName != null && !this.furnaceCustomName.isEmpty();
   }

   public void smeltItem() {
      if (this.canSmelt()) {
         ItemStack itemStack = FurnaceRecipes.instance().getSmeltingResult(this.furnaceItemStacks[0]);
         if (this.furnaceItemStacks[2] == null) {
            this.furnaceItemStacks[2] = itemStack.copy();
         } else if (this.furnaceItemStacks[2].getItem() == itemStack.getItem()) {
            this.furnaceItemStacks[2].stackSize++;
         }

         if (this.furnaceItemStacks[0].getItem() == Item.getItemFromBlock(Blocks.sponge)
            && this.furnaceItemStacks[0].getMetadata() == 1
            && this.furnaceItemStacks[1] != null
            && this.furnaceItemStacks[1].getItem() == Items.bucket) {
            this.furnaceItemStacks[1] = new ItemStack(Items.water_bucket);
         }

         this.furnaceItemStacks[0].stackSize--;
         if (this.furnaceItemStacks[0].stackSize <= 0) {
            this.furnaceItemStacks[0] = null;
         }
      }
   }

   @Override
   public ItemStack removeStackFromSlot(int n) {
      if (this.furnaceItemStacks[n] != null) {
         ItemStack itemStack = this.furnaceItemStacks[n];
         this.furnaceItemStacks[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public void clear() {
      for (int i = 0; i < this.furnaceItemStacks.length; i++) {
         this.furnaceItemStacks[i] = null;
      }
   }

   @Override
   public boolean canInsertItem(int n, ItemStack itemStack, EnumFacing enumFacing) {
      return this.isItemValidForSlot(n, itemStack);
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public int[] getSlotsForFace(EnumFacing enumFacing) {
      return enumFacing == EnumFacing.DOWN ? slotsBottom : (enumFacing == EnumFacing.UP ? slotsTop : slotsSides);
   }

   @Override
   public int getSizeInventory() {
      return this.furnaceItemStacks.length;
   }
}
