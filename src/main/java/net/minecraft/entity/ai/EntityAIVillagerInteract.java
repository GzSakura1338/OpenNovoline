package net.minecraft.entity.ai;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

public class EntityAIVillagerInteract extends EntityAIWatchClosest2 {
   private int interactionDelay;
   private EntityVillager villager;

   public EntityAIVillagerInteract(EntityVillager theWatcher) {
      super(theWatcher, EntityVillager.class, 3.0F, 0.02F);
      this.villager = theWatcher;
   }

   @Override
   public void updateTask() {
      super.updateTask();
      if (this.interactionDelay > 0) {
         this.interactionDelay--;
         if (this.interactionDelay == 0) {
            InventoryBasic villagerInventory = this.villager.getVillagerInventory();

            for (int i = 0; i < villagerInventory.getSizeInventory(); i++) {
               ItemStack itemStack = villagerInventory.getStackInSlot(i);
               ItemStack itemStack2 = null;
               if (itemStack != null) {
                  Item item = itemStack.getItem();
                  if ((item == Items.bread || item == Items.potato || item == Items.carrot) && itemStack.stackSize > 3) {
                     int n = itemStack.stackSize / 2;
                     itemStack.stackSize -= n;
                     itemStack2 = new ItemStack(item, n, itemStack.getMetadata());
                  } else if (item == Items.wheat && itemStack.stackSize > 5) {
                     int n2 = itemStack.stackSize / 2 / 3 * 3;
                     int n3 = n2 / 3;
                     itemStack.stackSize -= n2;
                     itemStack2 = new ItemStack(Items.bread, n3, 0);
                  }

                  if (itemStack.stackSize <= 0) {
                     villagerInventory.setInventorySlotContents(i, (ItemStack)null);
                  }
               }

               if (itemStack2 != null) {
                  double d = this.villager.posY - 0.3F + this.villager.getEyeHeight();
                  EntityItem entityItem = new EntityItem(this.villager.worldObj, this.villager.posX, d, this.villager.posZ, itemStack2);
                  float f = 0.3F;
                  float f2 = this.villager.rotationYawHead;
                  float f3 = this.villager.rotationPitch;
                  entityItem.motionX = -MathHelper.sin(f2 / 180.0F * (float) Math.PI) * MathHelper.cos(f3 / 180.0F * (float) Math.PI) * f;
                  entityItem.motionZ = MathHelper.cos(f2 / 180.0F * (float) Math.PI) * MathHelper.cos(f3 / 180.0F * (float) Math.PI) * f;
                  entityItem.motionY = -MathHelper.sin(f3 / 180.0F * (float) Math.PI) * f + 0.1F;
                  entityItem.setDefaultPickupDelay();
                  this.villager.worldObj.spawnEntityInWorld(entityItem);
                  break;
               }
            }
         }
      }
   }

   @Override
   public void startExecuting() {
      super.startExecuting();
      if (this.villager.canAbandonItems() && this.closestEntity instanceof EntityVillager && ((EntityVillager)this.closestEntity).needsFood()) {
         this.interactionDelay = 10;
      } else {
         this.interactionDelay = 0;
      }
   }
}
