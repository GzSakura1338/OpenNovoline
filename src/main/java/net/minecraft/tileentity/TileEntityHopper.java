package net.minecraft.tileentity;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockHopper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerHopper;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntityHopper extends TileEntityLockable implements IHopper, ITickable {
   private int transferCooldown;
   private ItemStack[] inventory = new ItemStack[5];
   private String customName;

   @Override
   public ItemStack removeStackFromSlot(int n) {
      if (this.inventory[n] != null) {
         ItemStack itemStack = this.inventory[n];
         this.inventory[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      if (this.inventory[n] != null) {
         if (this.inventory[n].stackSize <= n2) {
            ItemStack itemStack = this.inventory[n];
            this.inventory[n] = null;
            return itemStack;
         } else {
            ItemStack itemStack2 = this.inventory[n].splitStack(n2);
            if (this.inventory[n].stackSize == 0) {
               this.inventory[n] = null;
            }

            return itemStack2;
         }
      } else {
         return null;
      }
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   @Override
   public void update() {
      if (this.worldObj != null && !this.worldObj.isRemote) {
         this.transferCooldown--;
         if (!this.isOnTransferCooldown()) {
            this.setTransferCooldown(0);
            this.updateHopper();
         }
      }
   }

   @Override
   public double getXPos() {
      return this.pos.getX() + 0.5;
   }

   private boolean isInventoryFull(IInventory iInventory, EnumFacing enumFacing) {
      if (iInventory instanceof ISidedInventory) {
         ISidedInventory iSidedInventory = (ISidedInventory)iInventory;
         int[] nArray = iSidedInventory.getSlotsForFace(enumFacing);

         for (int n : nArray) {
            ItemStack itemStack = iSidedInventory.getStackInSlot(n);
            if (itemStack == null || itemStack.stackSize != itemStack.getMaxStackSize()) {
               return false;
            }
         }
      } else {
         int sizeInventory = iInventory.getSizeInventory();

         for (int i = 0; i < sizeInventory; i++) {
            ItemStack itemStack2 = iInventory.getStackInSlot(i);
            if (itemStack2 == null || itemStack2.stackSize != itemStack2.getMaxStackSize()) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      this.inventory[n] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }
   }

   public static boolean putDropInInventoryAllSlots(IInventory iInventory, EntityItem entityItem) {
      boolean flag = false;
      if (entityItem == null) {
         return false;
      } else {
         ItemStack itemStack = entityItem.getEntityItem().copy();
         ItemStack itemStack2 = putStackInInventoryAllSlots(iInventory, itemStack, (EnumFacing)null);
         if (itemStack2 != null && itemStack2.stackSize != 0) {
            entityItem.setEntityItemStack(itemStack2);
         } else {
            flag = true;
            entityItem.setDead();
         }

         return flag;
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      NBTTagList nbtTagList = new NBTTagList();

      for (int i = 0; i < this.inventory.length; i++) {
         if (this.inventory[i] != null) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setByte("Slot", (byte)i);
            this.inventory[i].writeToNBT(nbtTagCompound2);
            nbtTagList.appendTag(nbtTagCompound2);
         }
      }

      nbtTagCompound.setTag("Items", nbtTagList);
      nbtTagCompound.setInteger("TransferCooldown", this.transferCooldown);
      if (this.hasCustomName()) {
         nbtTagCompound.setString("CustomName", this.customName);
      }
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
   }

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return true;
   }

   @Override
   public String getGuiID() {
      return "minecraft:hopper";
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Items", 10);
      this.inventory = new ItemStack[this.getSizeInventory()];
      if (nbtTagCompound.hasKey("CustomName", 8)) {
         this.customName = nbtTagCompound.getString("CustomName");
      }

      this.transferCooldown = nbtTagCompound.getInteger("TransferCooldown");

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         byte b = nbtTagCompound2.getByte("Slot");
         if (b >= 0 && b < this.inventory.length) {
            this.inventory[b] = ItemStack.loadItemStackFromNBT(nbtTagCompound2);
         }
      }
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean isOnTransferCooldown() {
      return this.transferCooldown > 0;
   }

   @Override
   public double getYPos() {
      return this.pos.getY() + 0.5;
   }

   private boolean isEmpty() {
      for (ItemStack itemStack : this.inventory) {
         if (itemStack != null) {
            return false;
         }
      }

      return true;
   }

   public static IInventory getHopperInventory(IHopper iHopper) {
      return getInventoryAtPosition(iHopper.getWorld(), iHopper.getXPos(), iHopper.getYPos() + 1.0, iHopper.getZPos());
   }

   @Override
   public int getSizeInventory() {
      return this.inventory.length;
   }

   @Override
   public void clear() {
      Arrays.fill(this.inventory, null);
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
   }

   public static List<EntityItem> getCaptureItems(World world, double d, double d2, double d3) {
      return world.getEntitiesWithinAABB(
         EntityItem.class, new AxisAlignedBB(d - 0.5, d2 - 0.5, d3 - 0.5, d + 0.5, d2 + 0.5, d3 + 0.5), EntitySelectors.selectAnything
      );
   }

   @Override
   public int getField(int n) {
      return 0;
   }

   private static ItemStack insertStack(IInventory iInventory, ItemStack itemStack, int n, EnumFacing enumFacing) {
      ItemStack itemStack2 = iInventory.getStackInSlot(n);
      if (canInsertItemInSlot(iInventory, itemStack, n, enumFacing)) {
         boolean flag = false;
         if (itemStack2 == null) {
            iInventory.setInventorySlotContents(n, itemStack);
            itemStack = null;
            flag = true;
         } else if (canCombine(itemStack2, itemStack)) {
            int n2 = itemStack.getMaxStackSize() - itemStack2.stackSize;
            int n3 = Math.min(itemStack.stackSize, n2);
            itemStack.stackSize -= n3;
            itemStack2.stackSize += n3;
            flag = n3 > 0;
         }

         if (flag) {
            if (iInventory instanceof TileEntityHopper) {
               TileEntityHopper tileEntityHopper = (TileEntityHopper)iInventory;
               if (tileEntityHopper.mayTransfer()) {
                  tileEntityHopper.setTransferCooldown(8);
               }

               iInventory.markDirty();
            }

            iInventory.markDirty();
         }
      }

      return itemStack;
   }

   @Override
   public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
      return new ContainerHopper(inventoryPlayer, this, entityPlayer);
   }

   private static boolean canExtractItemFromSlot(IInventory iInventory, ItemStack itemStack, int n, EnumFacing enumFacing) {
      return !(iInventory instanceof ISidedInventory) || ((ISidedInventory)iInventory).canExtractItem(n, itemStack, enumFacing);
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return this.worldObj.getTileEntity(this.pos) == this && entityPlayer.getDistanceSq(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
   }

   @Override
   public void setField(int n, int n2) {
   }

   private boolean isFull() {
      for (ItemStack itemStack : this.inventory) {
         if (itemStack == null || itemStack.stackSize != itemStack.getMaxStackSize()) {
            return false;
         }
      }

      return true;
   }

   public static boolean captureDroppedItems(IHopper iHopper) {
      IInventory iInventory = getHopperInventory(iHopper);
      if (iInventory != null) {
         EnumFacing enumFacing = EnumFacing.DOWN;
         if (isInventoryEmpty(iInventory, enumFacing)) {
            return false;
         }

         if (iInventory instanceof ISidedInventory) {
            ISidedInventory iSidedInventory = (ISidedInventory)iInventory;
            int[] nArray = iSidedInventory.getSlotsForFace(enumFacing);

            for (int n : nArray) {
               if (pullItemFromSlot(iHopper, iInventory, n, enumFacing)) {
                  return true;
               }
            }
         } else {
            int sizeInventory = iInventory.getSizeInventory();

            for (int i = 0; i < sizeInventory; i++) {
               if (pullItemFromSlot(iHopper, iInventory, i, enumFacing)) {
                  return true;
               }
            }
         }
      } else {
         for (EntityItem entityItem : getCaptureItems(iHopper.getWorld(), iHopper.getXPos(), iHopper.getYPos() + 1.0, iHopper.getZPos())) {
            if (putDropInInventoryAllSlots(iHopper, entityItem)) {
               return true;
            }
         }
      }

      return false;
   }

   public static ItemStack putStackInInventoryAllSlots(IInventory iInventory, ItemStack itemStack, EnumFacing enumFacing) {
      if (iInventory instanceof ISidedInventory && enumFacing != null) {
         ISidedInventory iSidedInventory = (ISidedInventory)iInventory;
         int[] nArray = iSidedInventory.getSlotsForFace(enumFacing);

         for (int i = 0; i < nArray.length && itemStack != null && itemStack.stackSize > 0; i++) {
            itemStack = insertStack(iInventory, itemStack, nArray[i], enumFacing);
         }
      } else {
         int sizeInventory = iInventory.getSizeInventory();

         for (int j = 0; j < sizeInventory && itemStack != null && itemStack.stackSize > 0; j++) {
            itemStack = insertStack(iInventory, itemStack, j, enumFacing);
         }
      }

      if (itemStack != null && itemStack.stackSize == 0) {
         itemStack = null;
      }

      return itemStack;
   }

   @Override
   public boolean hasCustomName() {
      return this.customName != null && !this.customName.isEmpty();
   }

   public TileEntityHopper() {
      this.transferCooldown = -1;
   }

   private boolean transferItemsOut() {
      IInventory inventoryForHopperTransfer = this.getInventoryForHopperTransfer();
      if (inventoryForHopperTransfer == null) {
         return false;
      } else {
         EnumFacing opposite = EnumFacing.getFront(this.getBlockMetadata() & 7).getOpposite();
         if (this.isInventoryFull(inventoryForHopperTransfer, opposite)) {
            return false;
         } else {
            for (int i = 0; i < this.getSizeInventory(); i++) {
               if (this.getStackInSlot(i) != null) {
                  ItemStack itemStack = this.getStackInSlot(i).copy();
                  ItemStack itemStack2 = putStackInInventoryAllSlots(inventoryForHopperTransfer, this.decrStackSize(i, 1), opposite);
                  if (itemStack2 == null || itemStack2.stackSize == 0) {
                     inventoryForHopperTransfer.markDirty();
                     return true;
                  }

                  this.setInventorySlotContents(i, itemStack);
               }
            }

            return false;
         }
      }
   }

   private static boolean pullItemFromSlot(IHopper iHopper, IInventory iInventory, int n, EnumFacing enumFacing) {
      ItemStack itemStack = iInventory.getStackInSlot(n);
      if (itemStack != null && canExtractItemFromSlot(iInventory, itemStack, n, enumFacing)) {
         ItemStack itemStack2 = itemStack.copy();
         ItemStack itemStack3 = putStackInInventoryAllSlots(iHopper, iInventory.decrStackSize(n, 1), (EnumFacing)null);
         if (itemStack3 == null || itemStack3.stackSize == 0) {
            iInventory.markDirty();
            return true;
         }

         iInventory.setInventorySlotContents(n, itemStack2);
      }

      return false;
   }

   @Override
   public double getZPos() {
      return this.pos.getZ() + 0.5;
   }

   @Override
   public String getName() {
      return this.hasCustomName() ? this.customName : "container.hopper";
   }

   private static boolean canInsertItemInSlot(IInventory iInventory, ItemStack itemStack, int n, EnumFacing enumFacing) {
      return iInventory.isItemValidForSlot(n, itemStack) && (!(iInventory instanceof ISidedInventory) || ((ISidedInventory)iInventory).canInsertItem(n, itemStack, enumFacing));
   }

   public void setCustomName(String string) {
      this.customName = string;
   }

   private static boolean canCombine(ItemStack itemStack, ItemStack itemStack2) {
      return itemStack.getItem() == itemStack2.getItem()
         && itemStack.getMetadata() == itemStack2.getMetadata()
         && itemStack.stackSize <= itemStack.getMaxStackSize()
         && ItemStack.areItemStackTagsEqual(itemStack, itemStack2);
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      return this.inventory[n];
   }

   private static boolean isInventoryEmpty(IInventory iInventory, EnumFacing enumFacing) {
      if (iInventory instanceof ISidedInventory) {
         ISidedInventory iSidedInventory = (ISidedInventory)iInventory;
         int[] nArray = iSidedInventory.getSlotsForFace(enumFacing);

         for (int n : nArray) {
            if (iSidedInventory.getStackInSlot(n) != null) {
               return false;
            }
         }
      } else {
         int sizeInventory = iInventory.getSizeInventory();

         for (int i = 0; i < sizeInventory; i++) {
            if (iInventory.getStackInSlot(i) != null) {
               return false;
            }
         }
      }

      return true;
   }

   public boolean mayTransfer() {
      return this.transferCooldown <= 1;
   }

   public static IInventory getInventoryAtPosition(World world, double d, double d2, double d3) {
      Object object = null;
      int n = MathHelper.floor_double(d);
      int n2 = MathHelper.floor_double(d2);
      int n3 = MathHelper.floor_double(d3);
      BlockPos blockPos = new BlockPos(n, n2, n3);
      Block block = world.getBlockState(blockPos).getBlock();
      if (block.hasTileEntity()) {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof IInventory) {
            object = (IInventory)tileEntity;
            if (object instanceof TileEntityChest && block instanceof BlockChest) {
               object = ((BlockChest)block).getLockableContainer(world, blockPos);
            }
         }
      }

      if (object == null) {
         List list = world.getEntitiesInAABBexcluding(
            (Entity)null, new AxisAlignedBB(d - 0.5, d2 - 0.5, d3 - 0.5, d + 0.5, d2 + 0.5, d3 + 0.5), EntitySelectors.selectInventories
         );
         if (!list.isEmpty()) {
            object = (IInventory)list.get(world.rand.nextInt(list.size()));
         }
      }

      return (IInventory)object;
   }

   public boolean updateHopper() {
      if (this.worldObj != null && !this.worldObj.isRemote && !this.isOnTransferCooldown() && BlockHopper.isEnabled(this.getBlockMetadata())) {
         boolean flag = false;
         if (!this.isEmpty()) {
            flag = this.transferItemsOut();
         }

         if (!this.isFull()) {
            flag = captureDroppedItems(this) || flag;
         }

         if (flag) {
            this.setTransferCooldown(8);
            this.markDirty();
            return true;
         }
      }

      return false;
   }

   public void setTransferCooldown(int n) {
      this.transferCooldown = n;
   }

   private IInventory getInventoryForHopperTransfer() {
      EnumFacing enumFacing = EnumFacing.getFront(this.getBlockMetadata() & 7);
      return getInventoryAtPosition(
         this.getWorld(), this.pos.getX() + enumFacing.getFrontOffsetX(), this.pos.getY() + enumFacing.getFrontOffsetY(), this.pos.getZ() + enumFacing.getFrontOffsetZ()
      );
   }

   @Override
   public void markDirty() {
      super.markDirty();
   }
}
