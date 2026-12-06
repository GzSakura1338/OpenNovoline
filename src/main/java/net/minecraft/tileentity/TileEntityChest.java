package net.minecraft.tileentity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileEntityChest extends TileEntityLockable implements ITickable, IInventory {
   private int ticksSinceSync;
   private ItemStack[] chestContents = new ItemStack[27];
   public boolean adjacentChestChecked;
   private int cachedChestType;
   public float lidAngle;
   public TileEntityChest adjacentChestXNeg;
   private boolean flag;
   public TileEntityChest adjacentChestZNeg;
   public TileEntityChest adjacentChestXPos;
   public TileEntityChest adjacentChestZPos;
   public int numPlayersUsing;
   public float prevLidAngle;
   private String customName;

   @Override
   public boolean receiveClientEvent(int n, int n2) {
      if (n == 1) {
         this.numPlayersUsing = n2;
         return true;
      } else {
         return super.receiveClientEvent(n, n2);
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      this.updateContainingBlockInfo();
      this.checkForAdjacentChests();
   }

   private void checkNeighborForInvalidation(TileEntityChest tileEntityChest, EnumFacing enumFacing) {
      if (tileEntityChest.isInvalid()) {
         this.adjacentChestChecked = false;
      } else if (this.adjacentChestChecked) {
         switch (enumFacing) {
            case NORTH:
               if (this.adjacentChestZNeg != tileEntityChest) {
                  this.adjacentChestChecked = false;
               }
               break;
            case SOUTH:
               if (this.adjacentChestZPos != tileEntityChest) {
                  this.adjacentChestChecked = false;
               }
               break;
            case EAST:
               if (this.adjacentChestXPos != tileEntityChest) {
                  this.adjacentChestChecked = false;
               }
               break;
            case WEST:
               if (this.adjacentChestXNeg != tileEntityChest) {
                  this.adjacentChestChecked = false;
               }
         }
      }
   }

   public TileEntityChest getAdjacentChest(EnumFacing enumFacing) {
      BlockPos blockPos = this.pos.offset(enumFacing);
      if (this.isChestAt(blockPos)) {
         TileEntity tileEntity = this.worldObj.getTileEntity(blockPos);
         if (tileEntity instanceof TileEntityChest) {
            TileEntityChest tileEntityChest = (TileEntityChest)tileEntity;
            tileEntityChest.checkNeighborForInvalidation(this, enumFacing.getOpposite());
            return tileEntityChest;
         }
      }

      return null;
   }

   @Override
   public ItemStack getStackInSlot(int n) {
      return this.chestContents[n];
   }

   @Override
   public ItemStack removeStackFromSlot(int n) {
      if (this.chestContents[n] != null) {
         ItemStack itemStack = this.chestContents[n];
         this.chestContents[n] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   @Override
   public void clear() {
      for (int i = 0; i < this.chestContents.length; i++) {
         this.chestContents[i] = null;
      }
   }

   @Override
   public int getSizeInventory() {
      return 27;
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   public int getChestType() {
      if (this.cachedChestType == -1) {
         if (this.worldObj == null || !(this.getBlockType() instanceof BlockChest)) {
            return 0;
         }

         this.cachedChestType = ((BlockChest)this.getBlockType()).chestType;
      }

      return this.cachedChestType;
   }

   @Override
   public void updateContainingBlockInfo() {
      super.updateContainingBlockInfo();
      this.adjacentChestChecked = false;
   }

   @Override
   public int getField(int n) {
      return 0;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      NBTTagList nbtTagList = nbtTagCompound.getTagList("Items", 10);
      this.chestContents = new ItemStack[this.getSizeInventory()];
      if (nbtTagCompound.hasKey("CustomName", 8)) {
         this.customName = nbtTagCompound.getString("CustomName");
      }

      for (int i = 0; i < nbtTagList.tagCount(); i++) {
         NBTTagCompound nbtTagCompound2 = nbtTagList.getCompoundTagAt(i);
         int n = nbtTagCompound2.getByte("Slot") & 255;
         if (n >= 0 && n < this.chestContents.length) {
            this.chestContents[n] = ItemStack.loadItemStackFromNBT(nbtTagCompound2);
         }
      }
   }

   @Override
   public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
      return new ContainerChest(inventoryPlayer, this, entityPlayer);
   }

   @Override
   public boolean hasCustomName() {
      return this.customName != null && !this.customName.isEmpty();
   }

   @Override
   public ItemStack decrStackSize(int n, int n2) {
      if (this.chestContents[n] != null) {
         if (this.chestContents[n].stackSize <= n2) {
            ItemStack itemStack = this.chestContents[n];
            this.chestContents[n] = null;
            this.markDirty();
            return itemStack;
         } else {
            ItemStack itemStack2 = this.chestContents[n].splitStack(n2);
            if (this.chestContents[n].stackSize == 0) {
               this.chestContents[n] = null;
            }

            this.markDirty();
            return itemStack2;
         }
      } else {
         return null;
      }
   }

   @Override
   public String getName() {
      return this.hasCustomName() ? this.customName : "container.chest";
   }

   @Override
   public String getGuiID() {
      return "minecraft:chest";
   }

   @Override
   public void setInventorySlotContents(int n, ItemStack itemStack) {
      this.chestContents[n] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
      return this.worldObj.getTileEntity(this.pos) == this && entityPlayer.getDistanceSq(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
   }

   @Override
   public void openInventory(EntityPlayer entityPlayer) {
      if (!entityPlayer.isSpectator()) {
         if (this.numPlayersUsing < 0) {
            this.numPlayersUsing = 0;
         }

         this.numPlayersUsing++;
         this.worldObj.addBlockEvent(this.pos, this.getBlockType(), 1, this.numPlayersUsing);
         this.worldObj.notifyNeighborsOfStateChange(this.pos, this.getBlockType());
         this.worldObj.notifyNeighborsOfStateChange(this.pos.down(), this.getBlockType());
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      NBTTagList nbtTagList = new NBTTagList();

      for (int i = 0; i < this.chestContents.length; i++) {
         if (this.chestContents[i] != null) {
            NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
            nbtTagCompound2.setByte("Slot", (byte)i);
            this.chestContents[i].writeToNBT(nbtTagCompound2);
            nbtTagList.appendTag(nbtTagCompound2);
         }
      }

      nbtTagCompound.setTag("Items", nbtTagList);
      if (this.hasCustomName()) {
         nbtTagCompound.setString("CustomName", this.customName);
      }
   }

   @Override
   public boolean isItemValidForSlot(int n, ItemStack itemStack) {
      return true;
   }

   private boolean isChestAt(BlockPos blockPos) {
      if (this.worldObj == null) {
         return false;
      } else {
         Block block = this.worldObj.getBlockState(blockPos).getBlock();
         return block instanceof BlockChest && ((BlockChest)block).chestType == this.getChestType();
      }
   }

   public void checkForAdjacentChests() {
      if (!this.adjacentChestChecked) {
         this.adjacentChestChecked = true;
         this.adjacentChestXNeg = this.getAdjacentChest(EnumFacing.WEST);
         this.adjacentChestXPos = this.getAdjacentChest(EnumFacing.EAST);
         this.adjacentChestZNeg = this.getAdjacentChest(EnumFacing.NORTH);
         this.adjacentChestZPos = this.getAdjacentChest(EnumFacing.SOUTH);
      }
   }

   public void setState(boolean flag) {
      this.flag = flag;
   }

   public TileEntityChest() {
      this.cachedChestType = -1;
   }

   @Override
   public void update() {
      this.checkForAdjacentChests();
      int n = this.pos.getX();
      int n2 = this.pos.getY();
      int n3 = this.pos.getZ();
      this.ticksSinceSync++;
      if (!this.worldObj.isRemote && this.numPlayersUsing != 0 && (this.ticksSinceSync + n + n2 + n3) % 200 == 0) {
         this.numPlayersUsing = 0;
         float f = 5.0F;

         for (EntityPlayer entityPlayer : this.worldObj
            .getEntitiesWithinAABB(
               EntityPlayer.class, new AxisAlignedBB(n - f, n2 - f, n3 - f, n + 1 + f, n2 + 1 + f, n3 + 1 + f)
            )) {
            if (entityPlayer.openContainer instanceof ContainerChest) {
               IInventory lowerChestInventory = ((ContainerChest)entityPlayer.openContainer).getLowerChestInventory();
               if (lowerChestInventory == this || lowerChestInventory instanceof InventoryLargeChest && ((InventoryLargeChest)lowerChestInventory).isPartOfLargeChest(this)) {
                  this.numPlayersUsing++;
               }
            }
         }
      }

      this.prevLidAngle = this.lidAngle;
      float f2 = 0.1F;
      if (this.numPlayersUsing > 0 && this.lidAngle == 0.0F && this.adjacentChestZNeg == null && this.adjacentChestXNeg == null) {
         double d = n + 0.5;
         double d2 = n3 + 0.5;
         if (this.adjacentChestZPos != null) {
            d2 += 0.5;
         }

         if (this.adjacentChestXPos != null) {
            d += 0.5;
         }

         this.worldObj.playSoundEffect(d, n2 + 0.5, d2, "random.chestopen", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
      }

      if (this.numPlayersUsing == 0 && this.lidAngle > 0.0F || this.numPlayersUsing > 0 && this.lidAngle < 1.0F) {
         float f3 = this.lidAngle;
         if (this.numPlayersUsing > 0) {
            this.lidAngle += f2;
         } else {
            this.lidAngle -= f2;
         }

         if (this.lidAngle > 1.0F) {
            this.lidAngle = 1.0F;
         }

         float f4 = 0.5F;
         if (this.lidAngle < f4 && f3 >= f4 && this.adjacentChestZNeg == null && this.adjacentChestXNeg == null) {
            double d3 = n + 0.5;
            double d4 = n3 + 0.5;
            if (this.adjacentChestZPos != null) {
               d4 += 0.5;
            }

            if (this.adjacentChestXPos != null) {
               d3 += 0.5;
            }

            this.worldObj.playSoundEffect(d3, n2 + 0.5, d4, "random.chestclosed", 0.5F, this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
         }

         if (this.lidAngle < 0.0F) {
            this.lidAngle = 0.0F;
         }
      }
   }

   public TileEntityChest(int cachedChestType) {
      this.cachedChestType = cachedChestType;
   }

   @Override
   public void setField(int n, int n2) {
   }

   public void setCustomName(String string) {
      this.customName = string;
   }

   @Override
   public int getFieldCount() {
      return 0;
   }

   @Override
   public void closeInventory(EntityPlayer entityPlayer) {
      if (!entityPlayer.isSpectator() && this.getBlockType() instanceof BlockChest) {
         this.numPlayersUsing--;
         this.worldObj.addBlockEvent(this.pos, this.getBlockType(), 1, this.numPlayersUsing);
         this.worldObj.notifyNeighborsOfStateChange(this.pos, this.getBlockType());
         this.worldObj.notifyNeighborsOfStateChange(this.pos.down(), this.getBlockType());
      }
   }

   public boolean isEnabled() {
      return this.flag;
   }
}
