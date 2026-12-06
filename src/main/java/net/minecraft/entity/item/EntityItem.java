package net.minecraft.entity.item;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityItem extends Entity {
   private static final Logger logger = LogManager.getLogger();
   private String thrower;
   private String owner;
   private int age;
   private int delayBeforeCanPickup;
   public float hoverStart;
   private int health = 5;

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   private boolean combineItems(EntityItem entityItem) {
      if (entityItem == this) {
         return false;
      } else if (entityItem.isEntityAlive() && this.isEntityAlive()) {
         ItemStack itemStack = this.getEntityItem();
         ItemStack itemStack2 = entityItem.getEntityItem();
         if (this.delayBeforeCanPickup == 32767 || entityItem.delayBeforeCanPickup == 32767) {
            return false;
         } else if (this.age != -32768 && entityItem.age != -32768) {
            if (itemStack2.getItem() != itemStack.getItem()) {
               return false;
            } else if (itemStack2.hasTagCompound() ^ itemStack.hasTagCompound()) {
               return false;
            } else if (itemStack2.hasTagCompound() && !itemStack2.getTagCompound().equals(itemStack.getTagCompound())) {
               return false;
            } else if (itemStack2.getItem() == null) {
               return false;
            } else if (itemStack2.getItem().getHasSubtypes() && itemStack2.getMetadata() != itemStack.getMetadata()) {
               return false;
            } else if (itemStack2.stackSize < itemStack.stackSize) {
               return entityItem.combineItems(this);
            } else if (itemStack2.stackSize + itemStack.stackSize > itemStack2.getMaxStackSize()) {
               return false;
            } else {
               itemStack2.stackSize = itemStack2.stackSize + itemStack.stackSize;
               entityItem.delayBeforeCanPickup = Math.max(entityItem.delayBeforeCanPickup, this.delayBeforeCanPickup);
               entityItem.age = Math.min(entityItem.age, this.age);
               entityItem.setEntityItemStack(itemStack2);
               this.setDead();
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void onCollideWithPlayer(EntityPlayer entityPlayer) {
      if (!this.worldObj.isRemote) {
         ItemStack entityItem = this.getEntityItem();
         int n = entityItem.stackSize;
         if (this.delayBeforeCanPickup == 0
            && (this.owner == null || 6000 - this.age <= 200 || this.owner.equals(entityPlayer.getName()))
            && entityPlayer.inventory.addItemStackToInventory(entityItem)) {
            if (entityItem.getItem() == Item.getItemFromBlock(Blocks.log)) {
               entityPlayer.triggerAchievement(AchievementList.mineWood);
            }

            if (entityItem.getItem() == Item.getItemFromBlock(Blocks.log2)) {
               entityPlayer.triggerAchievement(AchievementList.mineWood);
            }

            if (entityItem.getItem() == Items.leather) {
               entityPlayer.triggerAchievement(AchievementList.killCow);
            }

            if (entityItem.getItem() == Items.diamond) {
               entityPlayer.triggerAchievement(AchievementList.diamonds);
            }

            if (entityItem.getItem() == Items.blaze_rod) {
               entityPlayer.triggerAchievement(AchievementList.blazeRod);
            }

            if (entityItem.getItem() == Items.diamond && this.getThrower() != null) {
               EntityPlayer entityPlayer2 = this.worldObj.getPlayerEntityByName(this.getThrower());
               if (entityPlayer2 != null && entityPlayer2 != entityPlayer) {
                  entityPlayer2.triggerAchievement(AchievementList.diamondsToYou);
               }
            }

            if (!this.isSilent()) {
               this.worldObj.playSoundAtEntity(entityPlayer, "random.pop", 0.2F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            }

            entityPlayer.onItemPickup(this, n);
            if (entityItem.stackSize <= 0) {
               this.setDead();
            }
         }
      }
   }

   public int getAge() {
      return this.age;
   }

   public void setPickupDelay(int n) {
      this.delayBeforeCanPickup = n;
   }

   public void setEntityItemStack(ItemStack itemStack) {
      this.getDataWatcher().updateObject(10, itemStack);
      this.getDataWatcher().setObjectWatched(10);
   }

   @Override
   public void onUpdate() {
      if (this.getEntityItem() == null) {
         this.setDead();
      } else {
         super.onUpdate();
         if (this.delayBeforeCanPickup > 0 && this.delayBeforeCanPickup != 32767) {
            this.delayBeforeCanPickup--;
         }

         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.motionY -= 0.04F;
         this.noClip = this.pushOutOfBlocks(this.posX, (this.getEntityBoundingBox().minY + this.getEntityBoundingBox().maxY) / 2.0, this.posZ);
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         boolean flag = (int)this.prevPosX != (int)this.posX || (int)this.prevPosY != (int)this.posY || (int)this.prevPosZ != (int)this.posZ;
         if (flag || this.ticksExisted % 25 == 0) {
            if (this.worldObj.getBlockState(new BlockPos(this)).getBlock().getMaterial() == Material.lava) {
               this.motionY = 0.2F;
               this.motionX = (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F;
               this.motionZ = (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F;
               this.playSound("random.fizz", 0.4F, 2.0F + this.rand.nextFloat() * 0.4F);
            }

            if (!this.worldObj.isRemote) {
               this.searchForOtherItemsNearby();
            }
         }

         float f = 0.98F;
         if (this.onGround) {
            f = this.worldObj
                  .getBlockState(
                     new BlockPos(
                        MathHelper.floor_double(this.posX), MathHelper.floor_double(this.getEntityBoundingBox().minY) - 1, MathHelper.floor_double(this.posZ)
                     )
                  )
                  .getBlock()
                  .slipperiness
               * 0.98F;
         }

         this.motionX *= f;
         this.motionY *= 0.98F;
         this.motionZ *= f;
         if (this.onGround) {
            this.motionY *= -0.5;
         }

         if (this.age != -32768) {
            this.age++;
         }

         this.updateWaterState();
         if (!this.worldObj.isRemote && this.age >= 6000) {
            this.setDead();
         }
      }
   }

   public void setNoPickupDelay() {
      this.delayBeforeCanPickup = 0;
   }

   public ItemStack getEntityItem() {
      ItemStack itemStack = this.getDataWatcher().getWatchableObjectItemStack(10);
      return itemStack == null ? new ItemStack(Blocks.stone) : itemStack;
   }

   public String getThrower() {
      return this.thrower;
   }

   public void setThrower(String string) {
      this.thrower = string;
   }

   public EntityItem(World world, double d, double d2, double d3, ItemStack itemStack) {
      this(world, d, d2, d3);
      this.setEntityItemStack(itemStack);
   }

   @Override
   public void updateWaterState() {
      if (this.worldObj.handleMaterialAcceleration(this.getEntityBoundingBox(), Material.water, this)) {
         if (!this.inWater && !this.firstUpdate) {
            this.resetHeight();
         }

         this.inWater = true;
      } else {
         this.inWater = false;
      }
   }

   @Override
   public void dealFireDamage(int n) {
      this.attackEntityFrom(DamageSource.inFire, n);
   }

   public EntityItem(World world) {
      super(world);
      this.hoverStart = (float)(Math.random() * Math.PI * 2.0);
      this.setSize(0.25F, 0.25F);
      this.setEntityItemStack(new ItemStack(Blocks.air, 0));
   }

   public void setNoDespawn() {
      this.age = -6000;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setShort("Health", (byte)this.health);
      nbtTagCompound.setShort("Age", (short)this.age);
      nbtTagCompound.setShort("PickupDelay", (short)this.delayBeforeCanPickup);
      if (this.getThrower() != null) {
         nbtTagCompound.setString("Thrower", this.thrower);
      }

      if (this.getOwner() != null) {
         nbtTagCompound.setString("Owner", this.owner);
      }

      if (this.getEntityItem() != null) {
         nbtTagCompound.setTag("Item", this.getEntityItem().writeToNBT(new NBTTagCompound()));
      }
   }

   public void makeFakeItem() {
      this.setInfinitePickupDelay();
      this.age = 5999;
   }

   @Override
   public void entityInit() {
      this.getDataWatcher().addObjectByDataType(10, 5);
   }

   @Override
   public void travelToDimension(int n) {
      super.travelToDimension(n);
      if (!this.worldObj.isRemote) {
         this.searchForOtherItemsNearby();
      }
   }

   public void setAgeToCreativeDespawnTime() {
      this.age = 4800;
   }

   public void setDefaultPickupDelay() {
      this.delayBeforeCanPickup = 10;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      this.health = nbtTagCompound.getShort("Health") & 255;
      this.age = nbtTagCompound.getShort("Age");
      if (nbtTagCompound.hasKey("PickupDelay")) {
         this.delayBeforeCanPickup = nbtTagCompound.getShort("PickupDelay");
      }

      if (nbtTagCompound.hasKey("Owner")) {
         this.owner = nbtTagCompound.getString("Owner");
      }

      if (nbtTagCompound.hasKey("Thrower")) {
         this.thrower = nbtTagCompound.getString("Thrower");
      }

      NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Item");
      this.setEntityItemStack(ItemStack.loadItemStackFromNBT(nbtTagCompound2));
      if (this.getEntityItem() == null) {
         this.setDead();
      }
   }

   public void setInfinitePickupDelay() {
      this.delayBeforeCanPickup = 32767;
   }

   public boolean cannotPickup() {
      return this.delayBeforeCanPickup > 0;
   }

   @Override
   public boolean canAttackWithItem() {
      return false;
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else if (this.getEntityItem() != null && this.getEntityItem().getItem() == Items.nether_star && damageSource.isExplosion()) {
         return false;
      } else {
         this.setBeenAttacked();
         this.health = (int)(this.health - f);
         if (this.health <= 0) {
            this.setDead();
         }

         return false;
      }
   }

   public EntityItem(World world, double d, double d2, double d3) {
      super(world);
      this.hoverStart = (float)(Math.random() * Math.PI * 2.0);
      this.setSize(0.25F, 0.25F);
      this.setPosition(d, d2, d3);
      this.rotationYaw = (float)(Math.random() * 360.0);
      this.motionX = (float)(Math.random() * 0.2F - 0.1F);
      this.motionY = 0.2F;
      this.motionZ = (float)(Math.random() * 0.2F - 0.1F);
   }

   private void searchForOtherItemsNearby() {
      for (EntityItem entityItem : this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.getEntityBoundingBox().expand(0.5, 0.0, 0.5))) {
         this.combineItems(entityItem);
      }
   }

   public String getOwner() {
      return this.owner;
   }

   public void setOwner(String string) {
      this.owner = string;
   }

   @Override
   public String getName() {
      return this.hasCustomName() ? this.getCustomNameTag() : StatCollector.translateToLocal("item." + this.getEntityItem().getUnlocalizedName());
   }
}
