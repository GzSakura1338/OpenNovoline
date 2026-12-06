package net.minecraft.entity.passive;

import java.util.Calendar;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBat extends EntityAmbientCreature {
   private BlockPos spawnPosition;

   @Override
   public float getEyeHeight() {
      return this.height / 2.0F;
   }

   @Override
   public void updateFallState(double d, boolean flag, Block block, BlockPos blockPos) {
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else {
         if (!this.worldObj.isRemote && this.getIsBatHanging()) {
            this.setIsBatHanging(false);
         }

         return super.attackEntityFrom(damageSource, f);
      }
   }

   @Override
   public boolean getCanSpawnHere() {
      BlockPos blockPos = new BlockPos(this.posX, this.getEntityBoundingBox().minY, this.posZ);
      if (blockPos.getY() >= this.worldObj.getSeaLevel()) {
         return false;
      } else {
         int n = this.worldObj.getLightFromNeighbors(blockPos);
         int n2 = 4;
         if (this.isDateAroundHalloween(this.worldObj.getCurrentDate())) {
            n2 = 7;
         } else if (this.rand.nextBoolean()) {
            return false;
         }

         return n <= this.rand.nextInt(n2) && super.getCanSpawnHere();
      }
   }

   public void setIsBatHanging(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(16);
      if (flag) {
         this.dataWatcher.updateObject(16, (byte)(b | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(b & -2));
      }
   }

   @Override
   public void collideWithNearbyEntities() {
   }

   @Override
   public void fall(float f, float f2) {
   }

   @Override
   public boolean canBePushed() {
      return false;
   }

   @Override
   public String getDeathSound() {
      return "mob.bat.death";
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(6.0);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.dataWatcher.updateObject(16, nbtTagCompound.getByte("BatFlags"));
   }

   @Override
   public float getSoundPitch() {
      return super.getSoundPitch() * 0.95F;
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   private boolean isDateAroundHalloween(Calendar calendar) {
      return calendar.get(2) + 1 == 10 && calendar.get(5) >= 20 || calendar.get(2) + 1 == 11 && calendar.get(5) <= 3;
   }

   public boolean getIsBatHanging() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   @Override
   public void collideWithEntity(Entity entity) {
   }

   @Override
   public void updateAITasks() {
      super.updateAITasks();
      BlockPos blockPos2 = new BlockPos(this);
      BlockPos blockPos = blockPos2.up();
      if (this.getIsBatHanging()) {
         if (!this.worldObj.getBlockState(blockPos).getBlock().isNormalCube()) {
            this.setIsBatHanging(false);
            this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1015, blockPos2, 0);
         } else {
            if (this.rand.nextInt(200) == 0) {
               this.rotationYawHead = this.rand.nextInt(360);
            }

            if (this.worldObj.getClosestPlayerToEntity(this, 4.0) != null) {
               this.setIsBatHanging(false);
               this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1015, blockPos2, 0);
            }
         }
      } else {
         if (this.spawnPosition != null && (!this.worldObj.isAirBlock(this.spawnPosition) || this.spawnPosition.getY() < 1)) {
            this.spawnPosition = null;
         }

         if (this.spawnPosition == null || this.rand.nextInt(30) == 0 || this.spawnPosition.distanceSq((int)this.posX, (int)this.posY, (int)this.posZ) < 4.0) {
            this.spawnPosition = new BlockPos(
               (int)this.posX + this.rand.nextInt(7) - this.rand.nextInt(7),
               (int)this.posY + this.rand.nextInt(6) - 2,
               (int)this.posZ + this.rand.nextInt(7) - this.rand.nextInt(7)
            );
         }

         double d = this.spawnPosition.getX() + 0.5 - this.posX;
         double d2 = this.spawnPosition.getY() + 0.1 - this.posY;
         double d3 = this.spawnPosition.getZ() + 0.5 - this.posZ;
         this.motionX = this.motionX + (Math.signum(d) * 0.5 - this.motionX) * 0.1F;
         this.motionY = this.motionY + (Math.signum(d2) * 0.7F - this.motionY) * 0.1F;
         this.motionZ = this.motionZ + (Math.signum(d3) * 0.5 - this.motionZ) * 0.1F;
         float f = (float)(MathHelper.atan2(this.motionZ, this.motionX) * 180.0 / Math.PI) - 90.0F;
         float f2 = MathHelper.wrapAngleTo180_float(f - this.rotationYaw);
         this.moveForward = 0.5F;
         this.rotationYaw += f2;
         if (this.rand.nextInt(100) == 0 && this.worldObj.getBlockState(blockPos).getBlock().isNormalCube()) {
            this.setIsBatHanging(true);
         }
      }
   }

   public EntityBat(World world) {
      super(world);
      this.setSize(0.5F, 0.9F);
      this.setIsBatHanging(true);
   }

   @Override
   public String getHurtSound() {
      return "mob.bat.hurt";
   }

   @Override
   public String getLivingSound() {
      return this.getIsBatHanging() && this.rand.nextInt(4) != 0 ? null : "mob.bat.idle";
   }

   @Override
   public boolean doesEntityNotTriggerPressurePlate() {
      return true;
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.getIsBatHanging()) {
         this.motionX = this.motionY = this.motionZ = 0.0;
         this.posY = MathHelper.floor_double(this.posY) + 1.0 - this.height;
      } else {
         this.motionY *= 0.6F;
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setByte("BatFlags", this.dataWatcher.getWatchableObjectByte(16));
   }

   @Override
   public float getSoundVolume() {
      return 0.1F;
   }
}
