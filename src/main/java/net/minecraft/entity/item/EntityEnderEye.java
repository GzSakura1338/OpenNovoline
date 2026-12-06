package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityEnderEye extends Entity {
   private double targetZ;
   private double targetY;
   private boolean shatterOrDrop;
   private double targetX;
   private int despawnTimer;

   @Override
   public void onUpdate() {
      this.lastTickPosX = this.posX;
      this.lastTickPosY = this.posY;
      this.lastTickPosZ = this.posZ;
      super.onUpdate();
      this.posX = this.posX + this.motionX;
      this.posY = this.posY + this.motionY;
      this.posZ = this.posZ + this.motionZ;
      float f = (float)Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
      this.rotationPitch = (float)(MathHelper.atan2(this.motionY, f) * 180.0 / Math.PI);

      while (this.rotationPitch - this.prevRotationPitch < -180.0F) {
         this.prevRotationPitch -= 360.0F;
      }

      while (this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2F;
      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;
      if (!this.worldObj.isRemote) {
         double d = this.targetX - this.posX;
         double d2 = this.targetZ - this.posZ;
         float f2 = (float)Math.sqrt(d * d + d2 * d2);
         float f3 = (float)MathHelper.atan2(d2, d);
         double d3 = f + (f2 - f) * 0.0025;
         if (f2 < 1.0F) {
            d3 *= 0.8;
            this.motionY *= 0.8;
         }

         this.motionX = MathHelper.calculateAmount2(f3) * d3;
         this.motionZ = MathHelper.calculateAmount(f3) * d3;
         if (this.posY < this.targetY) {
            this.motionY = this.motionY + (1.0 - this.motionY) * 0.015F;
         } else {
            this.motionY = this.motionY + (-1.0 - this.motionY) * 0.015F;
         }
      }

      float f4 = 0.25F;
      if (this.isInWater()) {
         for (int i = 0; i < 4; i++) {
            this.worldObj
               .spawnParticle(
                  EnumParticleTypes.WATER_BUBBLE,
                  this.posX - this.motionX * f4,
                  this.posY - this.motionY * f4,
                  this.posZ - this.motionZ * f4,
                  this.motionX,
                  this.motionY,
                  this.motionZ
               );
         }
      } else {
         this.worldObj
            .spawnParticle(
               EnumParticleTypes.PORTAL,
               this.posX - this.motionX * f4 + this.rand.nextDouble() * 0.6 - 0.3,
               this.posY - this.motionY * f4 - 0.5,
               this.posZ - this.motionZ * f4 + this.rand.nextDouble() * 0.6 - 0.3,
               this.motionX,
               this.motionY,
               this.motionZ
            );
      }

      if (!this.worldObj.isRemote) {
         this.setPosition(this.posX, this.posY, this.posZ);
         this.despawnTimer++;
         if (this.despawnTimer > 80 && !this.worldObj.isRemote) {
            this.setDead();
            if (this.shatterOrDrop) {
               this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.posX, this.posY, this.posZ, new ItemStack(Items.ender_eye)));
            } else {
               this.worldObj.playAuxSFX(2003, new BlockPos(this), 0);
            }
         }
      }
   }

   public void moveTowards(BlockPos blockPos) {
      double d = blockPos.getX();
      int n = blockPos.getY();
      double d2 = blockPos.getZ();
      double d3 = d - this.posX;
      double d4 = d2 - this.posZ;
      float f = (float)Math.sqrt(d3 * d3 + d4 * d4);
      if (f > 12.0F) {
         this.targetX = this.posX + d3 / f * 12.0;
         this.targetZ = this.posZ + d4 / f * 12.0;
         this.targetY = this.posY + 8.0;
      } else {
         this.targetX = d;
         this.targetY = n;
         this.targetZ = d2;
      }

      this.despawnTimer = 0;
      this.shatterOrDrop = this.rand.nextInt(5) > 0;
   }

   @Override
   public void setVelocity(double d, double d2, double d3) {
      this.motionX = d;
      this.motionY = d2;
      this.motionZ = d3;
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float f = (float)Math.sqrt(d * d + d3 * d3);
         this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(d, d3) * 180.0 / Math.PI);
         this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(d2, f) * 180.0 / Math.PI);
      }
   }

   @Override
   public int getBrightnessForRender(float f) {
      return 15728880;
   }

   public EntityEnderEye(World world, double d, double d2, double d3) {
      super(world);
      this.despawnTimer = 0;
      this.setSize(0.25F, 0.25F);
      this.setPosition(d, d2, d3);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
   }

   @Override
   public float getBrightness(float f) {
      return 1.0F;
   }

   @Override
   public void entityInit() {
   }

   @Override
   public boolean isInRangeToRenderDist(double d) {
      double d2 = this.getEntityBoundingBox().getAverageEdgeLength() * 4.0;
      if (Double.isNaN(d2)) {
         d2 = 4.0;
      }

      d2 *= 64.0;
      return d < d2 * d2;
   }

   @Override
   public boolean canAttackWithItem() {
      return false;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
   }

   public EntityEnderEye(World world) {
      super(world);
      this.setSize(0.25F, 0.25F);
   }
}
