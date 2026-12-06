package net.minecraft.entity.item;

import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerHopper;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.IHopper;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntitySelectors;
import net.minecraft.world.World;

public class EntityMinecartHopper extends EntityMinecartContainer implements IHopper {
   private BlockPos originPosition;
   private int transferTicker;
   private boolean isBlocked = true;

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("TransferCooldown", this.transferTicker);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote && this.isEntityAlive() && this.getBlocked()) {
         BlockPos blockPos = new BlockPos(this);
         if (blockPos.equals(this.originPosition)) {
            this.transferTicker--;
         } else {
            this.setTransferTicker(0);
         }

         if (!this.canTransfer()) {
            this.setTransferTicker(0);
            if (this.captureDroppedItems()) {
               this.setTransferTicker(4);
               this.markDirty();
            }
         }
      }
   }

   @Override
   public double getZPos() {
      return this.posZ;
   }

   @Override
   public String getGuiID() {
      return "minecraft:hopper";
   }

   public boolean getBlocked() {
      return this.isBlocked;
   }

   @Override
   public World getWorld() {
      return this.worldObj;
   }

   @Override
   public void onActivatorRailPass(int n, int n2, int n3, boolean flag3) {
      boolean flag = !flag3;
      if (flag != this.getBlocked()) {
         this.setBlocked(flag);
      }
   }

   @Override
   public void killMinecart(DamageSource damageSource) {
      super.killMinecart(damageSource);
      if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
         this.dropItemWithOffset(Item.getItemFromBlock(Blocks.hopper), 1, 0.0F);
      }
   }

   @Override
   public IBlockState getDefaultDisplayTile() {
      return Blocks.hopper.getDefaultState();
   }

   @Override
   public EntityMinecart.EnumMinecartType getMinecartType() {
      return EntityMinecart.EnumMinecartType.HOPPER;
   }

   @Override
   public double getYPos() {
      return this.posY + 0.5;
   }

   public EntityMinecartHopper(World world) {
      super(world);
      this.transferTicker = -1;
      this.originPosition = BlockPos.ORIGIN;
   }

   public boolean captureDroppedItems() {
      if (TileEntityHopper.captureDroppedItems(this)) {
         return true;
      } else {
         List list = this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.getEntityBoundingBox().expand(0.25, 0.0, 0.25), EntitySelectors.selectAnything);
         if (!list.isEmpty()) {
            TileEntityHopper.putDropInInventoryAllSlots(this, (EntityItem)list.get(0));
         }

         return false;
      }
   }

   public boolean canTransfer() {
      return this.transferTicker > 0;
   }

   @Override
   public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
      return new ContainerHopper(inventoryPlayer, this, entityPlayer);
   }

   @Override
   public boolean interactFirst(EntityPlayer entityPlayer) {
      if (!this.worldObj.isRemote) {
         entityPlayer.displayGUIChest(this);
      }

      return true;
   }

   public EntityMinecartHopper(World world, double d, double d2, double d3) {
      super(world, d, d2, d3);
      this.transferTicker = -1;
      this.originPosition = BlockPos.ORIGIN;
   }

   @Override
   public int getSizeInventory() {
      return 5;
   }

   @Override
   public double getXPos() {
      return this.posX;
   }

   @Override
   public int getDefaultDisplayTileOffset() {
      return 1;
   }

   public void setTransferTicker(int n) {
      this.transferTicker = n;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.transferTicker = nbtTagCompound.getInteger("TransferCooldown");
   }

   public void setBlocked(boolean flag) {
      this.isBlocked = flag;
   }
}
