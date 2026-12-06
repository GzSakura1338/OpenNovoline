package net.minecraft.entity.passive;

import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.ai.EntityAISit;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public abstract class EntityTameable extends EntityAnimal implements IEntityOwnable {
   public EntityAISit aiSit = new EntityAISit(this);

   public boolean isTamed() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 4) != 0;
   }

   public void setupTamedAI() {
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      if (this.getOwnerId() == null) {
         nbtTagCompound.setString("OwnerUUID", "");
      } else {
         nbtTagCompound.setString("OwnerUUID", this.getOwnerId());
      }

      nbtTagCompound.setBoolean("Sitting", this.isSitting());
   }

   @Override
   public void onDeath(DamageSource damageSource) {
      if (!this.worldObj.isRemote
         && this.worldObj.getGameRules().getBoolean("showDeathMessages")
         && this.hasCustomName()
         && this.getOwner() instanceof EntityPlayerMP) {
         ((EntityPlayerMP)this.getOwner()).addChatMessage(this.getCombatTracker().getDeathMessage());
      }

      super.onDeath(damageSource);
   }

   public EntityTameable(World world) {
      super(world);
      this.setupTamedAI();
   }

   public EntityAISit getAISit() {
      return this.aiSit;
   }

   public void setOwnerId(String string) {
      this.dataWatcher.updateObject(17, string);
   }

   public boolean isOwner(EntityLivingBase entityLivingBase) {
      return entityLivingBase == this.getOwner();
   }

   @Override
   public boolean isOnSameTeam(EntityLivingBase entityLivingBase) {
      if (this.isTamed()) {
         EntityLivingBase owner = this.getOwner();
         if (entityLivingBase == owner) {
            return true;
         }

         if (owner != null) {
            return owner.isOnSameTeam(entityLivingBase);
         }
      }

      return super.isOnSameTeam(entityLivingBase);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
      this.dataWatcher.addObject(17, "");
   }

   public boolean shouldAttackEntity(EntityLivingBase entityLivingBase, EntityLivingBase entityLivingBase2) {
      return true;
   }

   @Override
   public Team getTeam() {
      if (this.isTamed()) {
         EntityLivingBase owner = this.getOwner();
         if (owner != null) {
            return owner.getTeam();
         }
      }

      return super.getTeam();
   }

   public void setTamed(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(16);
      if (flag) {
         this.dataWatcher.updateObject(16, (byte)(b | 4));
      } else {
         this.dataWatcher.updateObject(16, (byte)(b & -5));
      }

      this.setupTamedAI();
   }

   public void setSitting(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(16);
      if (flag) {
         this.dataWatcher.updateObject(16, (byte)(b | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(b & -2));
      }
   }

   public void playTameEffect(boolean flag) {
      EnumParticleTypes enumParticleTypes = EnumParticleTypes.HEART;
      if (!flag) {
         enumParticleTypes = EnumParticleTypes.SMOKE_NORMAL;
      }

      for (int i = 0; i < 7; i++) {
         double d = this.rand.nextGaussian() * 0.02;
         double d2 = this.rand.nextGaussian() * 0.02;
         double d3 = this.rand.nextGaussian() * 0.02;
         this.worldObj
            .spawnParticle(
               enumParticleTypes,
               this.posX + this.rand.nextFloat() * this.width * 2.0F - this.width,
               this.posY + 0.5 + this.rand.nextFloat() * this.height,
               this.posZ + this.rand.nextFloat() * this.width * 2.0F - this.width,
               d,
               d2,
               d3
            );
      }
   }

   @Override
   public String getOwnerId() {
      return this.dataWatcher.getWatchableObjectString(17);
   }

   public EntityLivingBase getOwner() {
      try {
         UUID uuid = UUID.fromString(this.getOwnerId());
         return uuid == null ? null : this.worldObj.getPlayerEntityByUUID(uuid);
      } catch (IllegalArgumentException illegalArgumentException) {
         return null;
      }
   }

   @Override
   public void handleStatusUpdate(byte b) {
      if (b == 7) {
         this.playTameEffect(true);
      } else if (b == 6) {
         this.playTameEffect(false);
      } else {
         super.handleStatusUpdate(b);
      }
   }

   public boolean isSitting() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      String string;
      if (nbtTagCompound.hasKey("OwnerUUID", 8)) {
         string = nbtTagCompound.getString("OwnerUUID");
      } else {
         String string2 = nbtTagCompound.getString("Owner");
         string = PreYggdrasilConverter.getStringUUIDFromName(string2);
      }

      if (!string.isEmpty()) {
         this.setOwnerId(string);
         this.setTamed(true);
      }

      this.aiSit.setSitting(nbtTagCompound.getBoolean("Sitting"));
      this.setSitting(nbtTagCompound.getBoolean("Sitting"));
   }
}
