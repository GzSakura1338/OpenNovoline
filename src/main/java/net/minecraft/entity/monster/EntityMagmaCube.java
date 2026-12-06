package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityMagmaCube extends EntitySlime {
   @Override
   public void alterSquishAmount() {
      this.squishAmount *= 0.9F;
   }

   @Override
   public void fall(float f, float f2) {
   }

   @Override
   public boolean canDamagePlayer() {
      return true;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2F);
   }

   @Override
   public EnumParticleTypes getParticleType() {
      return EnumParticleTypes.FLAME;
   }

   @Override
   public int getBrightnessForRender(float f) {
      return 15728880;
   }

   @Override
   public void dropFewItems(boolean flag, int n) {
      Item dropItem = this.getDropItem();
      if (dropItem != null && this.getSlimeSize() > 1) {
         int n2 = this.rand.nextInt(4) - 2;
         if (n > 0) {
            n2 += this.rand.nextInt(n + 1);
         }

         for (int i = 0; i < n2; i++) {
            this.dropItem(dropItem, 1);
         }
      }
   }

   @Override
   public Item getDropItem() {
      return Items.magma_cream;
   }

   @Override
   public String getJumpSound() {
      return this.getSlimeSize() > 1 ? "mob.magmacube.big" : "mob.magmacube.small";
   }

   @Override
   public int getAttackStrength() {
      return super.getAttackStrength() + 2;
   }

   @Override
   public boolean isNotColliding() {
      return this.worldObj.checkNoEntityCollision(this.getEntityBoundingBox(), this)
         && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty()
         && !this.worldObj.isAnyLiquid(this.getEntityBoundingBox());
   }

   @Override
   public EntitySlime createInstance() {
      return new EntityMagmaCube(this.worldObj);
   }

   @Override
   public boolean makesSoundOnLand() {
      return true;
   }

   @Override
   public float getBrightness(float f) {
      return 1.0F;
   }

   @Override
   public void handleJumpLava() {
      this.motionY = 0.22F + this.getSlimeSize() * 0.05F;
      this.isAirBorne = true;
   }

   @Override
   public boolean isBurning() {
      return false;
   }

   public EntityMagmaCube(World world) {
      super(world);
      this.isImmuneToFire = true;
   }

   @Override
   public int getJumpDelay() {
      return super.getJumpDelay() * 4;
   }

   @Override
   public boolean getCanSpawnHere() {
      return this.worldObj.getDifficulty() != EnumDifficulty.PEACEFUL;
   }

   @Override
   public void jump() {
      this.motionY = 0.42F + this.getSlimeSize() * 0.1F;
      this.isAirBorne = true;
   }

   @Override
   public int getTotalArmorValue() {
      return this.getSlimeSize() * 3;
   }
}
