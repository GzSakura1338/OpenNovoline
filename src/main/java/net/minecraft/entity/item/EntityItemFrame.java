package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

public class EntityItemFrame extends EntityHanging {
   private float itemDropChance = 1.0F;

   public void dropItemOrSelf(Entity entity, boolean flag) {
      if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
         ItemStack displayedItem = this.getDisplayedItem();
         if (entity instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer)entity;
            if (entityPlayer.capabilities.isCreativeMode()) {
               this.removeFrameFromMap(displayedItem);
               return;
            }
         }

         if (flag) {
            this.entityDropItem(new ItemStack(Items.item_frame), 0.0F);
         }

         if (displayedItem != null && this.rand.nextFloat() < this.itemDropChance) {
            displayedItem = displayedItem.copy();
            this.removeFrameFromMap(displayedItem);
            this.entityDropItem(displayedItem, 0.0F);
         }
      }
   }

   public ItemStack getDisplayedItem() {
      return this.getDataWatcher().getWatchableObjectItemStack(8);
   }

   public EntityItemFrame(World world) {
      super(world);
   }

   @Override
   public boolean interactFirst(EntityPlayer entityPlayer) {
      if (this.getDisplayedItem() == null) {
         ItemStack heldItem = entityPlayer.getHeldItem();
         if (heldItem != null && !this.worldObj.isRemote) {
            this.setDisplayedItem(heldItem);
            if (!entityPlayer.capabilities.isCreativeMode() && --heldItem.stackSize <= 0) {
               entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, null);
            }
         }
      } else if (!this.worldObj.isRemote) {
         this.setItemRotation(this.getRotation() + 1);
      }

      return true;
   }

   public int getRotation() {
      return this.getDataWatcher().getWatchableObjectByte(9);
   }

   public int getAnalogOutput() {
      return this.getDisplayedItem() == null ? 0 : this.getRotation() % 8 + 1;
   }

   @Override
   public void entityInit() {
      this.getDataWatcher().addObjectByDataType(8, 5);
      this.getDataWatcher().addObject(9, (byte)0);
   }

   @Override
   public float getCollisionBorderSize() {
      return 0.0F;
   }

   public void setItemRotation(int n) {
      this.setItemRotation(n, true);
   }

   public void setDisplayedItem(ItemStack itemStack) {
      this.setDisplayedItemWithUpdate(itemStack, true);
   }

   public EntityItemFrame(World world, BlockPos hangingPosition, EnumFacing enumFacing) {
      super(world, hangingPosition);
      this.updateFacingWithBoundingBox(enumFacing);
   }

   private void setDisplayedItemWithUpdate(ItemStack itemStack, boolean flag) {
      if (itemStack != null) {
         itemStack = itemStack.copy();
         itemStack.stackSize = 1;
         itemStack.setItemFrame(this);
      }

      this.getDataWatcher().updateObject(8, itemStack);
      this.getDataWatcher().setObjectWatched(8);
      if (flag && this.hangingPosition != null) {
         this.worldObj.updateComparatorOutputLevel(this.hangingPosition, Blocks.air);
      }
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else if (!damageSource.isExplosion() && this.getDisplayedItem() != null) {
         if (!this.worldObj.isRemote) {
            this.dropItemOrSelf(damageSource.getEntity(), false);
            this.setDisplayedItem(null);
         }

         return true;
      } else {
         return super.attackEntityFrom(damageSource, f);
      }
   }

   @Override
   public boolean isInRangeToRenderDist(double d) {
      double d2 = 16.0;
      d2 = d2 * 64.0 * this.renderDistanceWeight;
      return d < d2 * d2;
   }

   @Override
   public int getWidthPixels() {
      return 12;
   }

   @Override
   public void onBroken(Entity entity) {
      this.dropItemOrSelf(entity, true);
   }

   private void setItemRotation(int n, boolean flag) {
      this.getDataWatcher().updateObject(9, (byte)(n % 8));
      if (flag && this.hangingPosition != null) {
         this.worldObj.updateComparatorOutputLevel(this.hangingPosition, Blocks.air);
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Item");
      if (nbtTagCompound2 != null && !nbtTagCompound2.hasNoTags()) {
         this.setDisplayedItemWithUpdate(ItemStack.loadItemStackFromNBT(nbtTagCompound2), false);
         this.setItemRotation(nbtTagCompound.getByte("ItemRotation"), false);
         if (nbtTagCompound.hasKey("ItemDropChance", 99)) {
            this.itemDropChance = nbtTagCompound.getFloat("ItemDropChance");
         }

         if (nbtTagCompound.hasKey("Direction")) {
            this.setItemRotation(this.getRotation() * 2, false);
         }
      }

      super.readEntityFromNBT(nbtTagCompound);
   }

   @Override
   public int getHeightPixels() {
      return 12;
   }

   private void removeFrameFromMap(ItemStack itemStack) {
      if (itemStack != null) {
         if (itemStack.getItem() == Items.filled_map) {
            MapData mapData = ((ItemMap)itemStack.getItem()).getMapData(itemStack, this.worldObj);
            mapData.mapDecorations.remove("frame-" + this.getEntityId());
         }

         itemStack.setItemFrame(null);
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      if (this.getDisplayedItem() != null) {
         nbtTagCompound.setTag("Item", this.getDisplayedItem().writeToNBT(new NBTTagCompound()));
         nbtTagCompound.setByte("ItemRotation", (byte)this.getRotation());
         nbtTagCompound.setFloat("ItemDropChance", this.itemDropChance);
      }

      super.writeEntityToNBT(nbtTagCompound);
   }
}
