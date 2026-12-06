package net.minecraft.entity.projectile;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityLargeFireball extends EntityFireball {
   public int explosionPower = 1;

   public EntityLargeFireball(World world, double d, double d2, double d3, double d4, double d5, double d6) {
      super(world, d, d2, d3, d4, d5, d6);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      if (nbtTagCompound.hasKey("ExplosionPower", 99)) {
         this.explosionPower = nbtTagCompound.getInteger("ExplosionPower");
      }
   }

   @Override
   public void onImpact(MovingObjectPosition movingObjectPosition) {
      if (!this.worldObj.isRemote) {
         if (movingObjectPosition.entityHit != null) {
            movingObjectPosition.entityHit.attackEntityFrom(DamageSource.causeFireballDamage(this, this.shootingEntity), 6.0F);
            this.applyEnchantments(this.shootingEntity, movingObjectPosition.entityHit);
         }

         boolean flag = this.worldObj.getGameRules().getBoolean("mobGriefing");
         this.worldObj.handleEntity((Entity)null, this.posX, this.posY, this.posZ, this.explosionPower, flag, flag);
         this.setDead();
      }
   }

   public EntityLargeFireball(World world, EntityLivingBase entityLivingBase, double d, double d2, double d3) {
      super(world, entityLivingBase, d, d2, d3);
   }

   public EntityLargeFireball(World world) {
      super(world);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("ExplosionPower", this.explosionPower);
   }
}
