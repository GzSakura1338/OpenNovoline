package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityAnimal extends EntityAgeable implements IAnimals {
   private EntityPlayer playerInLove;
   private int inLove;
   public Block spawnableBlock = Blocks.grass;

   public boolean canMateWith(EntityAnimal entityAnimal) {
      return entityAnimal != this && entityAnimal.getClass() == this.getClass() && this.isInLove() && entityAnimal.isInLove();
   }

   @Override
   public void updateAITasks() {
      if (this.getGrowingAge() != 0) {
         this.inLove = 0;
      }

      super.updateAITasks();
   }

   public EntityAnimal(World world) {
      super(world);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      this.inLove = nbtTagCompound.getInteger("InLove");
   }

   @Override
   public float getBlockPathWeight(BlockPos blockPos) {
      return this.worldObj.getBlockState(blockPos.down()).getBlock() == Blocks.grass ? 10.0F : this.worldObj.getLightBrightness(blockPos) - 0.5F;
   }

   @Override
   public boolean interact(EntityPlayer entityPlayer) {
      ItemStack currentItem = entityPlayer.inventory.getCurrentItem();
      if (currentItem != null) {
         if (this.isBreedingItem(currentItem) && this.getGrowingAge() == 0 && this.inLove <= 0) {
            this.consumeItemFromStack(entityPlayer, currentItem);
            this.setInLove(entityPlayer);
            return true;
         }

         if (this.isChild() && this.isBreedingItem(currentItem)) {
            this.consumeItemFromStack(entityPlayer, currentItem);
            this.addGrowth((int)(-this.getGrowingAge() / 20 * 0.1F), true);
            return true;
         }
      }

      return super.interact(entityPlayer);
   }

   public void consumeItemFromStack(EntityPlayer entityPlayer, ItemStack itemStack) {
      if (!entityPlayer.capabilities.isCreativeMode()) {
         itemStack.stackSize--;
         if (itemStack.stackSize <= 0) {
            entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, null);
         }
      }
   }

   @Override
   public void handleStatusUpdate(byte b) {
      if (b == 18) {
         for (int i = 0; i < 7; i++) {
            double d = this.rand.nextGaussian() * 0.02;
            double d2 = this.rand.nextGaussian() * 0.02;
            double d3 = this.rand.nextGaussian() * 0.02;
            this.worldObj
               .spawnParticle(
                  EnumParticleTypes.HEART,
                  this.posX + this.rand.nextFloat() * this.width * 2.0F - this.width,
                  this.posY + 0.5 + this.rand.nextFloat() * this.height,
                  this.posZ + this.rand.nextFloat() * this.width * 2.0F - this.width,
                  d,
                  d2,
                  d3
               );
         }
      } else {
         super.handleStatusUpdate(b);
      }
   }

   @Override
   public boolean getCanSpawnHere() {
      int n = MathHelper.floor_double(this.posX);
      int n2 = MathHelper.floor_double(this.getEntityBoundingBox().minY);
      int n3 = MathHelper.floor_double(this.posZ);
      BlockPos blockPos = new BlockPos(n, n2, n3);
      return this.worldObj.getBlockState(blockPos.down()).getBlock() == this.spawnableBlock && this.worldObj.getLight(blockPos) > 8 && super.getCanSpawnHere();
   }

   @Override
   public int getTalkInterval() {
      return 120;
   }

   public EntityPlayer getPlayerInLove() {
      return this.playerInLove;
   }

   @Override
   public int getExperiencePoints(EntityPlayer entityPlayer) {
      return 1 + this.worldObj.rand.nextInt(3);
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else {
         this.inLove = 0;
         return super.attackEntityFrom(damageSource, f);
      }
   }

   public void setInLove(EntityPlayer entityPlayer) {
      this.inLove = 600;
      this.playerInLove = entityPlayer;
      this.worldObj.setEntityState(this, (byte)18);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("InLove", this.inLove);
   }

   public boolean isBreedingItem(ItemStack itemStack) {
      return itemStack != null && itemStack.getItem() == Items.wheat;
   }

   @Override
   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (this.getGrowingAge() != 0) {
         this.inLove = 0;
      }

      if (this.inLove > 0) {
         this.inLove--;
         if (this.inLove % 10 == 0) {
            double d = this.rand.nextGaussian() * 0.02;
            double d2 = this.rand.nextGaussian() * 0.02;
            double d3 = this.rand.nextGaussian() * 0.02;
            this.worldObj
               .spawnParticle(
                  EnumParticleTypes.HEART,
                  this.posX + this.rand.nextFloat() * this.width * 2.0F - this.width,
                  this.posY + 0.5 + this.rand.nextFloat() * this.height,
                  this.posZ + this.rand.nextFloat() * this.width * 2.0F - this.width,
                  d,
                  d2,
                  d3
               );
         }
      }
   }

   public void resetInLove() {
      this.inLove = 0;
   }

   @Override
   public boolean canDespawn() {
      return false;
   }

   public boolean isInLove() {
      return this.inLove > 0;
   }
}
