package net.minecraft.entity.projectile;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntitySmallFireball extends EntityFireball {
   public EntitySmallFireball(World world, double d, double d2, double d3, double d4, double d5, double d6) {
      super(world, d, d2, d3, d4, d5, d6);
      this.setSize(0.3125F, 0.3125F);
   }

   @Override
   public void onImpact(MovingObjectPosition movingObjectPosition) {
      if (!this.worldObj.isRemote) {
         if (movingObjectPosition.entityHit != null) {
            boolean flag3 = movingObjectPosition.entityHit.attackEntityFrom(DamageSource.causeFireballDamage(this, this.shootingEntity), 5.0F);
            if (flag3) {
               this.applyEnchantments(this.shootingEntity, movingObjectPosition.entityHit);
               if (!movingObjectPosition.entityHit.isImmuneToFire()) {
                  movingObjectPosition.entityHit.setFire(5);
               }
            }
         } else {
            boolean flag = true;
            if (this.shootingEntity != null && this.shootingEntity instanceof EntityLiving) {
               flag = this.worldObj.getGameRules().getBoolean("mobGriefing");
            }

            if (flag) {
               BlockPos blockPos = movingObjectPosition.getBlockPos().offset(movingObjectPosition.sideHit);
               if (this.worldObj.isAirBlock(blockPos)) {
                  this.worldObj.setBlockState(blockPos, Blocks.fire.getDefaultState());
               }
            }
         }

         this.setDead();
      }
   }

   @Override
   public boolean canBeCollidedWith() {
      return false;
   }

   public EntitySmallFireball(World world, EntityLivingBase entityLivingBase, double d, double d2, double d3) {
      super(world, entityLivingBase, d, d2, d3);
      this.setSize(0.3125F, 0.3125F);
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      return false;
   }

   public EntitySmallFireball(World world) {
      super(world);
      this.setSize(0.3125F, 0.3125F);
   }
}
