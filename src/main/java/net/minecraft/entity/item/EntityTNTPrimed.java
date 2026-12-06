package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityTNTPrimed extends Entity {
   public int fuse;
   private EntityLivingBase tntPlacedBy;

   public EntityTNTPrimed(World world) {
      super(world);
      this.preventEntitySpawning = true;
      this.setSize(0.98F, 0.98F);
   }

   @Override
   public float getEyeHeight() {
      return 0.0F;
   }

   @Override
   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY -= 0.04F;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.98F;
      this.motionY *= 0.98F;
      this.motionZ *= 0.98F;
      if (this.onGround) {
         this.motionX *= 0.7F;
         this.motionZ *= 0.7F;
         this.motionY *= -0.5;
      }

      if (this.fuse-- <= 0) {
         this.setDead();
         if (!this.worldObj.isRemote) {
            this.explode();
         }
      } else {
         this.updateWaterState();
         this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, this.posX, this.posY + 0.5, this.posZ, 0.0, 0.0, 0.0);
      }
   }

   public EntityTNTPrimed(World world, double d, double d2, double d3, EntityLivingBase tntPlacedBy) {
      this(world);
      this.setPosition(d, d2, d3);
      float f = (float)(Math.random() * Math.PI * 2.0);
      this.motionX = -MathHelper.calculateAmount(f) * 0.02F;
      this.motionY = 0.2F;
      this.motionZ = -MathHelper.calculateAmount2(f) * 0.02F;
      this.fuse = 80;
      this.prevPosX = d;
      this.prevPosY = d2;
      this.prevPosZ = d3;
      this.tntPlacedBy = tntPlacedBy;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      this.fuse = nbtTagCompound.getByte("Fuse");
   }

   public EntityLivingBase getTntPlacedBy() {
      return this.tntPlacedBy;
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   private void explode() {
      float f = 4.0F;
      this.worldObj.handleEntity(this, this.posX, this.posY + this.height / 16.0F, this.posZ, f, true);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setByte("Fuse", (byte)this.fuse);
   }

   @Override
   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   @Override
   public void entityInit() {
   }
}
