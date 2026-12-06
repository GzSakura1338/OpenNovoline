package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.pathfinder.WalkNodeProcessor;

public class EntityAIControlledByPlayer extends EntityAIBase {
   private float currentSpeed;
   private boolean speedBoosted;
   private final float maxSpeed;
   private int speedBoostTime;
   private final EntityLiving thisEntity;
   private int maxSpeedBoostTime;

   private boolean isStairOrSlab(Block block) {
      return block instanceof BlockStairs || block instanceof BlockSlab;
   }

   public EntityAIControlledByPlayer(EntityLiving thisEntity, float maxSpeed) {
      this.thisEntity = thisEntity;
      this.maxSpeed = maxSpeed;
      this.setMutexBits(7);
   }

   @Override
   public boolean shouldExecute() {
      return this.thisEntity.isEntityAlive()
         && this.thisEntity.riddenByEntity != null
         && this.thisEntity.riddenByEntity instanceof EntityPlayer
         && (this.speedBoosted || this.thisEntity.canBeSteered());
   }

   @Override
   public void updateTask() {
      EntityPlayer entityPlayer = (EntityPlayer)this.thisEntity.riddenByEntity;
      EntityCreature entityCreature = (EntityCreature)this.thisEntity;
      float f = MathHelper.wrapAngleTo180_float(entityPlayer.rotationYaw - this.thisEntity.rotationYaw) * 0.5F;
      if (f > 5.0F) {
         f = 5.0F;
      }

      if (f < -5.0F) {
         f = -5.0F;
      }

      this.thisEntity.rotationYaw = MathHelper.wrapAngleTo180_float(this.thisEntity.rotationYaw + f);
      if (this.currentSpeed < this.maxSpeed) {
         this.currentSpeed = this.currentSpeed + (this.maxSpeed - this.currentSpeed) * 0.01F;
      }

      if (this.currentSpeed > this.maxSpeed) {
         this.currentSpeed = this.maxSpeed;
      }

      int n = MathHelper.floor_double(this.thisEntity.posX);
      int n2 = MathHelper.floor_double(this.thisEntity.posY);
      int n3 = MathHelper.floor_double(this.thisEntity.posZ);
      float f2 = this.currentSpeed;
      if (this.speedBoosted) {
         if (this.speedBoostTime++ > this.maxSpeedBoostTime) {
            this.speedBoosted = false;
         }

         f2 += f2 * 1.15F * MathHelper.sin((float)this.speedBoostTime / this.maxSpeedBoostTime * (float) Math.PI);
      }

      float f3 = 0.91F;
      if (this.thisEntity.onGround) {
         f3 = this.thisEntity
               .worldObj
               .getBlockState(new BlockPos(MathHelper.floor_float(n), MathHelper.floor_float(n2) - 1, MathHelper.floor_float(n3)))
               .getBlock()
               .slipperiness
            * 0.91F;
      }

      float f4 = 0.16277136F / (f3 * f3 * f3);
      float f5 = MathHelper.sin(entityCreature.rotationYaw * (float) Math.PI / 180.0F);
      float f6 = MathHelper.cos(entityCreature.rotationYaw * (float) Math.PI / 180.0F);
      float f7 = entityCreature.getAIMoveSpeed() * f4;
      float f8 = Math.max(f2, 1.0F);
      f8 = f7 / f8;
      float f9 = f2 * f8;
      float f10 = -(f9 * f5);
      float f11 = f9 * f6;
      if (MathHelper.abs(f10) > MathHelper.abs(f11)) {
         if (f10 < 0.0F) {
            f10 -= this.thisEntity.width / 2.0F;
         }

         if (f10 > 0.0F) {
            f10 += this.thisEntity.width / 2.0F;
         }

         f11 = 0.0F;
      } else {
         f10 = 0.0F;
         if (f11 < 0.0F) {
            f11 -= this.thisEntity.width / 2.0F;
         }

         if (f11 > 0.0F) {
            f11 += this.thisEntity.width / 2.0F;
         }
      }

      int n4 = MathHelper.floor_double(this.thisEntity.posX + f10);
      int n5 = MathHelper.floor_double(this.thisEntity.posZ + f11);
      int n6 = MathHelper.floor_float(this.thisEntity.width + 1.0F);
      int n7 = MathHelper.floor_float(this.thisEntity.height + entityPlayer.height + 1.0F);
      int n8 = MathHelper.floor_float(this.thisEntity.width + 1.0F);
      if (n != n4 || n3 != n5) {
         Block block = this.thisEntity.worldObj.getBlockState(new BlockPos(n, n2, n3)).getBlock();
         boolean flag = !this.isStairOrSlab(block)
            && (
               block.getMaterial() != Material.air
                  || !this.isStairOrSlab(this.thisEntity.worldObj.getBlockState(new BlockPos(n, n2 - 1, n3)).getBlock())
            );
         if (flag
            && 0 == WalkNodeProcessor.getPathableStatus(this.thisEntity.worldObj, this.thisEntity, n4, n2, n5, n6, n7, n8, false, false, true)
            && 1
               == WalkNodeProcessor.getPathableStatus(this.thisEntity.worldObj, this.thisEntity, n, n2 + 1, n3, n6, n7, n8, false, false, true)
            && 1
               == WalkNodeProcessor.getPathableStatus(
                  this.thisEntity.worldObj, this.thisEntity, n4, n2 + 1, n5, n6, n7, n8, false, false, true
               )) {
            entityCreature.getJumpHelper().setJumping();
         }
      }

      if (!entityPlayer.capabilities.isCreativeMode() && this.currentSpeed >= this.maxSpeed * 0.5F && this.thisEntity.getRNG().nextFloat() < 0.006F && !this.speedBoosted) {
         ItemStack heldItem = entityPlayer.getHeldItem();
         if (heldItem != null && heldItem.getItem() == Items.carrot_on_a_stick) {
            heldItem.damageItem(1, entityPlayer);
            if (heldItem.stackSize == 0) {
               ItemStack itemStack = new ItemStack(Items.fishing_rod);
               itemStack.setTagCompound(heldItem.getTagCompound());
               entityPlayer.inventory.mainInventory[entityPlayer.inventory.currentItem] = itemStack;
            }
         }
      }

      this.thisEntity.moveEntityWithHeading(0.0F, f2);
   }

   @Override
   public void resetTask() {
      this.speedBoosted = false;
      this.currentSpeed = 0.0F;
   }

   @Override
   public void startExecuting() {
      this.currentSpeed = 0.0F;
   }

   public boolean isControlledByPlayer() {
      return !this.isSpeedBoosted() && this.currentSpeed > this.maxSpeed * 0.3F;
   }

   public boolean isSpeedBoosted() {
      return this.speedBoosted;
   }

   public void boostSpeed() {
      this.speedBoosted = true;
      this.speedBoostTime = 0;
      this.maxSpeedBoostTime = this.thisEntity.getRNG().nextInt(841) + 140;
   }
}
