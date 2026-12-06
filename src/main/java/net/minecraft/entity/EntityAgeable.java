package net.minecraft.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityAgeable extends EntityCreature {
   private float ageHeight;
   private float ageWidth = -1.0F;
   public int forcedAgeTimer;
   public int forcedAge;
   public int growingAge;

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (this.worldObj.isRemote) {
         if (this.forcedAgeTimer > 0) {
            if (this.forcedAgeTimer % 4 == 0) {
               this.worldObj
                  .spawnParticle(
                     EnumParticleTypes.VILLAGER_HAPPY,
                     this.posX + this.rand.nextFloat() * this.width * 2.0F - this.width,
                     this.posY + 0.5 + this.rand.nextFloat() * this.height,
                     this.posZ + this.rand.nextFloat() * this.width * 2.0F - this.width,
                     0.0,
                     0.0,
                     0.0
                  );
            }

            this.forcedAgeTimer--;
         }

         this.setScaleForAge(this.isChild());
      } else {
         int growingAge = this.getGrowingAge();
         if (growingAge < 0) {
            this.setGrowingAge(++growingAge);
            if (growingAge == 0) {
               this.onGrowingAdult();
            }
         } else if (growingAge > 0) {
            this.setGrowingAge(--growingAge);
         }
      }
   }

   public abstract EntityAgeable createChild(EntityAgeable entityAgeable);

   public EntityAgeable(World world) {
      super(world);
   }

   public int getGrowingAge() {
      return this.worldObj.isRemote ? this.dataWatcher.getWatchableObjectByte(12) : this.growingAge;
   }

   public void onGrowingAdult() {
   }

   public void setScaleForAge(boolean flag) {
      this.setScale(flag ? 0.5F : 1.0F);
   }

   public void addGrowth(int n, boolean flag) {
      int growingAge = this.getGrowingAge();
      growingAge += n * 20;
      if (growingAge > 0) {
         growingAge = 0;
         if (growingAge < 0) {
            this.onGrowingAdult();
         }
      }

      int n3 = growingAge - growingAge;
      this.setGrowingAge(growingAge);
      if (flag) {
         this.forcedAge += n3;
         if (this.forcedAgeTimer == 0) {
            this.forcedAgeTimer = 40;
         }
      }

      if (this.getGrowingAge() == 0) {
         this.setGrowingAge(this.forcedAge);
      }
   }

   @Override
   public final void setSize(float f, float f2) {
      boolean flag = this.ageWidth > 0.0F;
      this.ageWidth = f;
      this.ageHeight = f2;
      if (!flag) {
         this.setScale(1.0F);
      }
   }

   @Override
   public boolean isChild() {
      return this.getGrowingAge() < 0;
   }

   public void setGrowingAge(int n) {
      this.dataWatcher.updateObject(12, (byte)MathHelper.clamp_int(n, -1, 1));
      this.growingAge = n;
      this.setScaleForAge(this.isChild());
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("Age", this.getGrowingAge());
      nbtTagCompound.setInteger("ForcedAge", this.forcedAge);
   }

   public void addGrowth(int n) {
      this.addGrowth(n, false);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.setGrowingAge(nbtTagCompound.getInteger("Age"));
      this.forcedAge = nbtTagCompound.getInteger("ForcedAge");
   }

   public final void setScale(float f) {
      super.setSize(this.ageWidth * f, this.ageHeight * f);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(12, (byte)0);
   }

   @Override
   public boolean interact(EntityPlayer entityPlayer) {
      ItemStack currentItem = entityPlayer.inventory.getCurrentItem();
      if (currentItem != null && currentItem.getItem() == Items.spawn_egg) {
         if (!this.worldObj.isRemote) {
            Class clazz = EntityList.getClassFromID(currentItem.getMetadata());
            if (clazz != null && this.getClass() == clazz) {
               EntityAgeable entityAgeable = this.createChild(this);
               if (entityAgeable != null) {
                  entityAgeable.setGrowingAge(-24000);
                  entityAgeable.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0F, 0.0F);
                  this.worldObj.spawnEntityInWorld(entityAgeable);
                  if (currentItem.hasDisplayName()) {
                     entityAgeable.setCustomNameTag(currentItem.getDisplayName());
                  }

                  if (!entityPlayer.capabilities.isCreativeMode()) {
                     currentItem.stackSize--;
                     if (currentItem.stackSize <= 0) {
                        entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, null);
                     }
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }
}
