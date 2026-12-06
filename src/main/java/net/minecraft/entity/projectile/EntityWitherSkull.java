package net.minecraft.entity.projectile;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public class EntityWitherSkull extends EntityFireball {
   public EntityWitherSkull(World world) {
      super(world);
      this.setSize(0.3125F, 0.3125F);
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObject(10, (byte)0);
   }

   @Override
   public float getExplosionResistance(Explosion explosion, World world, BlockPos blockPos, IBlockState iBlockState) {
      float f = super.getExplosionResistance(explosion, world, blockPos, iBlockState);
      Block block = iBlockState.getBlock();
      if (this.isInvulnerable() && EntityWither.canDestroyBlock(block)) {
         f = Math.min(0.8F, f);
      }

      return f;
   }

   public void setInvulnerable(boolean flag) {
      this.dataWatcher.updateObject(10, (byte)(flag ? 1 : 0));
   }

   public EntityWitherSkull(World world, double d, double d2, double d3, double d4, double d5, double d6) {
      super(world, d, d2, d3, d4, d5, d6);
      this.setSize(0.3125F, 0.3125F);
   }

   public boolean isInvulnerable() {
      return this.dataWatcher.getWatchableObjectByte(10) == 1;
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      return false;
   }

   @Override
   public float getMotionFactor() {
      return this.isInvulnerable() ? 0.73F : super.getMotionFactor();
   }

   @Override
   public boolean canBeCollidedWith() {
      return false;
   }

   @Override
   public boolean isBurning() {
      return false;
   }

   public EntityWitherSkull(World world, EntityLivingBase entityLivingBase, double d, double d2, double d3) {
      super(world, entityLivingBase, d, d2, d3);
      this.setSize(0.3125F, 0.3125F);
   }

   @Override
   public void onImpact(MovingObjectPosition movingObjectPosition) {
      if (!this.worldObj.isRemote) {
         if (movingObjectPosition.entityHit != null) {
            if (this.shootingEntity != null) {
               if (movingObjectPosition.entityHit.attackEntityFrom(DamageSource.causeMobDamage(this.shootingEntity), 8.0F)) {
                  if (!movingObjectPosition.entityHit.isEntityAlive()) {
                     this.shootingEntity.heal(5.0F);
                  } else {
                     this.applyEnchantments(this.shootingEntity, movingObjectPosition.entityHit);
                  }
               }
            } else {
               movingObjectPosition.entityHit.attackEntityFrom(DamageSource.magic, 5.0F);
            }

            if (movingObjectPosition.entityHit instanceof EntityLivingBase) {
               int n = 0;
               if (this.worldObj.getDifficulty() == EnumDifficulty.NORMAL) {
                  n = 10;
               } else if (this.worldObj.getDifficulty() == EnumDifficulty.HARD) {
                  n = 40;
               }

               if (n > 0) {
                  ((EntityLivingBase)movingObjectPosition.entityHit).addPotionEffect(new PotionEffect(Potion.wither.getId(), 20 * n, 1));
               }
            }
         }

         this.worldObj.handleEntity(this, this.posX, this.posY, this.posZ, 1.0F, false, this.worldObj.getGameRules().getBoolean("mobGriefing"));
         this.setDead();
      }
   }
}
