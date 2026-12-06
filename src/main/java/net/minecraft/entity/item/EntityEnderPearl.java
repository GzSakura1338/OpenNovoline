package net.minecraft.entity.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityEnderPearl extends EntityThrowable {
   private EntityLivingBase ignoreEntity;

   public EntityEnderPearl(World world, EntityLivingBase entityLivingBase) {
      super(world, entityLivingBase);
      this.ignoreEntity = entityLivingBase;
   }

   @Override
   public void onImpact(MovingObjectPosition movingObjectPosition) {
      EntityLivingBase thrower = this.getThrower();
      if (movingObjectPosition.entityHit != null) {
         if (movingObjectPosition.entityHit == this.ignoreEntity) {
            return;
         }

         movingObjectPosition.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), 0.0F);
      }

      for (int i = 0; i < 32; i++) {
         this.worldObj
            .spawnParticle(
               EnumParticleTypes.PORTAL,
               this.posX,
               this.posY + this.rand.nextDouble() * 2.0,
               this.posZ,
               this.rand.nextGaussian(),
               0.0,
               this.rand.nextGaussian()
            );
      }

      if (!this.worldObj.isRemote) {
         if (thrower instanceof EntityPlayerMP) {
            EntityPlayerMP entityPlayerMP = (EntityPlayerMP)thrower;
            if (entityPlayerMP.playerNetServerHandler.getNetworkManager().isChannelOpen() && entityPlayerMP.worldObj == this.worldObj && !entityPlayerMP.isPlayerSleeping()) {
               if (this.rand.nextFloat() < 0.05F && this.worldObj.getGameRules().getBoolean("doMobSpawning")) {
                  EntityEndermite entityEndermite = new EntityEndermite(this.worldObj);
                  entityEndermite.setSpawnedByPlayer(true);
                  entityEndermite.setLocationAndAngles(thrower.posX, thrower.posY, thrower.posZ, thrower.rotationYaw, thrower.rotationPitch);
                  this.worldObj.spawnEntityInWorld(entityEndermite);
               }

               if (thrower.isRiding()) {
                  thrower.mountEntity(null);
               }

               thrower.setPositionAndUpdate(this.posX, this.posY, this.posZ);
               thrower.fallDistance = 0.0F;
               thrower.attackEntityFrom(DamageSource.fall, 5.0F);
            }
         } else if (thrower != null) {
            thrower.setPositionAndUpdate(this.posX, this.posY, this.posZ);
            thrower.fallDistance = 0.0F;
         }

         this.setDead();
      }
   }

   public EntityEnderPearl(World world, double d, double d2, double d3) {
      super(world, d, d2, d3);
   }

   @Override
   public void onUpdate() {
      EntityLivingBase thrower = this.getThrower();
      if (thrower instanceof EntityPlayer && !thrower.isEntityAlive()) {
         this.setDead();
      } else {
         super.onUpdate();
      }
   }

   public EntityEnderPearl(World world) {
      super(world);
   }
}
