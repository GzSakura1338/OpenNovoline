package net.minecraft.entity.monster;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

public abstract class EntityMob extends EntityCreature implements IMob {
   @Override
   public String getFallSoundString(int n) {
      return n > 4 ? "game.hostile.hurt.fall.big" : "game.hostile.hurt.fall.small";
   }

   @Override
   public boolean canDropLoot() {
      return true;
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else if (!super.attackEntityFrom(damageSource, f)) {
         return false;
      } else {
         Entity entity = damageSource.getEntity();
         return this.riddenByEntity != entity && this.ridingEntity != entity ? true : true;
      }
   }

   @Override
   public String getDeathSound() {
      return "game.hostile.die";
   }

   @Override
   public String getHurtSound() {
      return "game.hostile.hurt";
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote && this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL) {
         this.setDead();
      }
   }

   @Override
   public String getSplashSound() {
      return "game.hostile.swim.splash";
   }

   public EntityMob(World world) {
      super(world);
      this.experienceValue = 5;
   }

   public boolean isValidLightLevel() {
      BlockPos blockPos = new BlockPos(this.posX, this.getEntityBoundingBox().minY, this.posZ);
      if (this.worldObj.getLightFor(EnumSkyBlock.SKY, blockPos) > this.rand.nextInt(32)) {
         return false;
      } else {
         int n = this.worldObj.getLightFromNeighbors(blockPos);
         if (this.worldObj.isThundering()) {
            int skylightSubtracted = this.worldObj.getSkylightSubtracted();
            this.worldObj.setSkylightSubtracted(10);
            n = this.worldObj.getLightFromNeighbors(blockPos);
            this.worldObj.setSkylightSubtracted(skylightSubtracted);
         }

         return n <= this.rand.nextInt(8);
      }
   }

   @Override
   public boolean getCanSpawnHere() {
      return this.worldObj.getDifficulty() != EnumDifficulty.PEACEFUL && this.isValidLightLevel() && super.getCanSpawnHere();
   }

   @Override
   public String getSwimSound() {
      return "game.hostile.swim";
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
   }

   @Override
   public boolean attackEntityAsMob(Entity entity) {
      float f = (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
      int n = 0;
      if (entity instanceof EntityLivingBase) {
         f += EnchantmentHelper.getModifierForCreature(this.getHeldItem(), ((EntityLivingBase)entity).getCreatureAttribute());
         n += EnchantmentHelper.getKnockbackModifier(this);
      }

      boolean flag = entity.attackEntityFrom(DamageSource.causeMobDamage(this), f);
      if (flag) {
         if (n > 0) {
            entity.addVelocity(
               -MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F) * n * 0.5F,
               0.1,
               MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F) * n * 0.5F
            );
            this.motionX *= 0.6;
            this.motionZ *= 0.6;
         }

         int n2 = EnchantmentHelper.getFireAspectModifier(this);
         if (n2 > 0) {
            entity.setFire(n2 * 4);
         }

         this.applyEnchantments(this, entity);
      }

      return flag;
   }

   @Override
   public void onLivingUpdate() {
      this.updateArmSwingProgress();
      float f = this.getBrightness(1.0F);
      if (f > 0.5F) {
         this.entityAge += 2;
      }

      super.onLivingUpdate();
   }

   @Override
   public float getBlockPathWeight(BlockPos blockPos) {
      return 0.5F - this.worldObj.getLightBrightness(blockPos);
   }
}
