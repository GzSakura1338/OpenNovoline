package net.minecraft.entity.projectile;

import net.minecraft.entity.IProjectile;
import wtf.novoline.utils.Vec3d;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityArrow extends Entity implements IProjectile {
   public Entity shootingEntity;
   public int arrowShake;
   private int xTile = -1;
   private int ticksInAir;
   private int yTile = -1;
   private int inData;
   private int knockbackStrength;
   private int ticksInGround;
   private int zTile = -1;
   public int canBePickedUp;
   private double damage = 2.0;
   private Block inTile;
   private boolean inGround;

   @Override
   public void setPositionAndRotation2(double d, double d2, double d3, float f, float f2, int n, boolean flag) {
      this.setPosition(d, d2, d3);
      this.setRotation(f, f2);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float f = (float)Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
         this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(this.motionY, f) * 180.0 / Math.PI);
      }

      BlockPos blockPos = new BlockPos(this.xTile, this.yTile, this.zTile);
      IBlockState iBlockState = this.worldObj.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      if (block.getMaterial() != Material.air) {
         block.setBlockBoundsBasedOnState(this.worldObj, blockPos);
         AxisAlignedBB axisAlignedBB = block.getCollisionBoundingBox(this.worldObj, blockPos, iBlockState);
         if (axisAlignedBB != null && axisAlignedBB.isVecInside(new Vec3d(this.posX, this.posY, this.posZ))) {
            this.inGround = true;
         }
      }

      if (this.arrowShake > 0) {
         this.arrowShake--;
      }

      if (this.inGround) {
         int n = block.getMetaFromState(iBlockState);
         if (block == this.inTile && n == this.inData) {
            this.ticksInGround++;
            if (this.ticksInGround >= 1200) {
               this.setDead();
            }
         } else {
            this.inGround = false;
            this.motionX = this.motionX * (this.rand.nextFloat() * 0.2F);
            this.motionY = this.motionY * (this.rand.nextFloat() * 0.2F);
            this.motionZ = this.motionZ * (this.rand.nextFloat() * 0.2F);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         }
      } else {
         this.ticksInAir++;
         Vec3d vec3d = new Vec3d(this.posX, this.posY, this.posZ);
         Vec3d vec3d2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         MovingObjectPosition movingObjectPosition = this.worldObj.rayTraceBlocks(vec3d, vec3d2, false, true, false);
         vec3d = new Vec3d(this.posX, this.posY, this.posZ);
         vec3d2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (movingObjectPosition != null) {
            vec3d2 = new Vec3d(movingObjectPosition.hitVec.doubleValue, movingObjectPosition.hitVec.doubleValue3, movingObjectPosition.hitVec.doubleValue2);
         }

         Entity entity = null;
         List list = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
         double d = 0.0;

         for (Entity entity2 : (Iterable<Entity>) (list)) {
            if (entity2.canBeCollidedWith() && (entity2 != this.shootingEntity || this.ticksInAir >= 5)) {
               float f2 = 0.3F;
               AxisAlignedBB axisAlignedBB2 = entity2.getEntityBoundingBox().expand(f2, f2, f2);
               MovingObjectPosition movingObjectPosition2 = axisAlignedBB2.calculateIntercept(vec3d, vec3d2);
               if (movingObjectPosition2 != null) {
                  double d2 = vec3d.calculateAmount2(movingObjectPosition2.hitVec);
                  if (d2 < d || d == 0.0) {
                     entity = entity2;
                     d = d2;
                  }
               }
            }
         }

         if (entity != null) {
            movingObjectPosition = new MovingObjectPosition(entity);
         }

         if (movingObjectPosition != null && movingObjectPosition.entityHit instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer)movingObjectPosition.entityHit;
            if (entityPlayer.capabilities.isDisableDamage() || this.shootingEntity instanceof EntityPlayer && !((EntityPlayer)this.shootingEntity).canAttackPlayer(entityPlayer)) {
               movingObjectPosition = null;
            }
         }

         if (movingObjectPosition != null) {
            if (movingObjectPosition.entityHit != null) {
               float f3 = (float)Math.sqrt(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
               int n2 = MathHelper.ceiling_double_int(f3 * this.damage);
               if (this.getIsCritical()) {
                  n2 += this.rand.nextInt(n2 / 2 + 2);
               }

               DamageSource damageSource;
               if (this.shootingEntity == null) {
                  damageSource = DamageSource.causeArrowDamage(this, this);
               } else {
                  damageSource = DamageSource.causeArrowDamage(this, this.shootingEntity);
               }

               if (this.isBurning() && !(movingObjectPosition.entityHit instanceof EntityEnderman)) {
                  movingObjectPosition.entityHit.setFire(5);
               }

               if (movingObjectPosition.entityHit.attackEntityFrom(damageSource, n2)) {
                  if (movingObjectPosition.entityHit instanceof EntityLivingBase) {
                     EntityLivingBase entityLivingBase = (EntityLivingBase)movingObjectPosition.entityHit;
                     if (!this.worldObj.isRemote) {
                        entityLivingBase.setArrowCountInEntity(entityLivingBase.getArrowCountInEntity() + 1);
                     }

                     if (this.knockbackStrength > 0) {
                        float f4 = (float)Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
                        if (f4 > 0.0F) {
                           movingObjectPosition.entityHit
                              .addVelocity(this.motionX * this.knockbackStrength * 0.6F / f4, 0.1, this.motionZ * this.knockbackStrength * 0.6F / f4);
                        }
                     }

                     if (this.shootingEntity instanceof EntityLivingBase) {
                        EnchantmentHelper.applyThornEnchantments(entityLivingBase, this.shootingEntity);
                        EnchantmentHelper.applyArthropodEnchantments((EntityLivingBase)this.shootingEntity, entityLivingBase);
                     }

                     if (this.shootingEntity != null
                        && movingObjectPosition.entityHit != this.shootingEntity
                        && movingObjectPosition.entityHit instanceof EntityPlayer
                        && this.shootingEntity instanceof EntityPlayerMP) {
                        ((EntityPlayerMP)this.shootingEntity).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
                     }
                  }

                  this.playSound("random.bowhit", 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
                  if (!(movingObjectPosition.entityHit instanceof EntityEnderman)) {
                     this.setDead();
                  }
               } else {
                  this.motionX *= -0.1F;
                  this.motionY *= -0.1F;
                  this.motionZ *= -0.1F;
                  this.rotationYaw += 180.0F;
                  this.prevRotationYaw += 180.0F;
                  this.ticksInAir = 0;
               }
            } else {
               BlockPos blockPos2 = movingObjectPosition.getBlockPos();
               this.xTile = blockPos2.getX();
               this.yTile = blockPos2.getY();
               this.zTile = blockPos2.getZ();
               IBlockState iBlockState2 = this.worldObj.getBlockState(blockPos2);
               this.inTile = iBlockState2.getBlock();
               this.inData = this.inTile.getMetaFromState(iBlockState2);
               this.motionX = (float)(movingObjectPosition.hitVec.doubleValue - this.posX);
               this.motionY = (float)(movingObjectPosition.hitVec.doubleValue3 - this.posY);
               this.motionZ = (float)(movingObjectPosition.hitVec.doubleValue2 - this.posZ);
               float f5 = (float)Math.sqrt(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
               this.posX = this.posX - this.motionX / f5 * 0.05F;
               this.posY = this.posY - this.motionY / f5 * 0.05F;
               this.posZ = this.posZ - this.motionZ / f5 * 0.05F;
               this.playSound("random.bowhit", 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
               this.inGround = true;
               this.arrowShake = 7;
               this.setIsCritical(false);
               if (this.inTile.getMaterial() != Material.air) {
                  this.inTile.onEntityCollidedWithBlock(this.worldObj, blockPos2, iBlockState2, this);
               }
            }
         }

         if (this.getIsCritical()) {
            for (int i = 0; i < 4; i++) {
               this.worldObj
                  .spawnParticle(
                     EnumParticleTypes.CRIT,
                     this.posX + this.motionX * i / 4.0,
                     this.posY + this.motionY * i / 4.0,
                     this.posZ + this.motionZ * i / 4.0,
                     -this.motionX,
                     -this.motionY + 0.2,
                     -this.motionZ
                  );
            }
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f6 = (float)Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
         this.rotationPitch = (float)(MathHelper.atan2(this.motionY, f6) * 180.0 / Math.PI);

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
         float f7 = 0.99F;
         float f8 = 0.05F;
         if (this.isInWater()) {
            for (int j = 0; j < 4; j++) {
               float f9 = 0.25F;
               this.worldObj
                  .spawnParticle(
                     EnumParticleTypes.WATER_BUBBLE,
                     this.posX - this.motionX * f9,
                     this.posY - this.motionY * f9,
                     this.posZ - this.motionZ * f9,
                     this.motionX,
                     this.motionY,
                     this.motionZ
                  );
            }

            f7 = 0.6F;
         }

         if (this.isWet()) {
            this.extinguish();
         }

         this.motionX *= f7;
         this.motionY *= f7;
         this.motionZ *= f7;
         this.motionY -= f8;
         this.setPosition(this.posX, this.posY, this.posZ);
         this.doBlockCollisions();
      }
   }

   @Override
   public boolean canAttackWithItem() {
      return false;
   }

   public boolean getIsCritical() {
      byte b = this.dataWatcher.getWatchableObjectByte(16);
      return (b & 1) != 0;
   }

   public EntityArrow(World world, double d, double d2, double d3) {
      super(world);
      this.renderDistanceWeight = 10.0;
      this.setSize(0.5F, 0.5F);
      this.setPosition(d, d2, d3);
   }

   public EntityArrow(World world, EntityLivingBase entityLivingBase, EntityLivingBase entityLivingBase2, float f, float f2) {
      super(world);
      this.renderDistanceWeight = 10.0;
      this.shootingEntity = entityLivingBase;
      if (entityLivingBase instanceof EntityPlayer) {
         this.canBePickedUp = 1;
      }

      this.posY = entityLivingBase.posY + entityLivingBase.getEyeHeight() - 0.1F;
      double d = entityLivingBase2.posX - entityLivingBase.posX;
      double d2 = entityLivingBase2.getEntityBoundingBox().minY + entityLivingBase2.height / 3.0F - this.posY;
      double d3 = entityLivingBase2.posZ - entityLivingBase.posZ;
      double d4 = (float)Math.sqrt(d * d + d3 * d3);
      if (d4 >= 1.0E-7) {
         float f3 = (float)(MathHelper.atan2(d3, d) * 180.0 / Math.PI) - 90.0F;
         float f4 = (float)(-(MathHelper.atan2(d2, d4) * 180.0 / Math.PI));
         double d5 = d / d4;
         double d6 = d3 / d4;
         this.setLocationAndAngles(entityLivingBase.posX + d5, this.posY, entityLivingBase.posZ + d6, f3, f4);
         float f5 = (float)(d4 * 0.2F);
         this.setThrowableHeading(d, d2 + f5, d3, f, f2);
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setShort("xTile", (short)this.xTile);
      nbtTagCompound.setShort("yTile", (short)this.yTile);
      nbtTagCompound.setShort("zTile", (short)this.zTile);
      nbtTagCompound.setShort("life", (short)this.ticksInGround);
      ResourceLocation resourceLocation = Block.blockRegistry.getNameForObject(this.inTile);
      nbtTagCompound.setString("inTile", resourceLocation == null ? "" : resourceLocation.toString());
      nbtTagCompound.setByte("inData", (byte)this.inData);
      nbtTagCompound.setByte("shake", (byte)this.arrowShake);
      nbtTagCompound.setByte("inGround", (byte)(this.inGround ? 1 : 0));
      nbtTagCompound.setByte("pickup", (byte)this.canBePickedUp);
      nbtTagCompound.setDouble("damage", this.damage);
   }

   @Override
   public float getEyeHeight() {
      return 0.0F;
   }

   public EntityArrow(World world, EntityLivingBase entityLivingBase, float f) {
      super(world);
      this.renderDistanceWeight = 10.0;
      this.shootingEntity = entityLivingBase;
      if (entityLivingBase instanceof EntityPlayer) {
         this.canBePickedUp = 1;
      }

      this.setSize(0.5F, 0.5F);
      this.setLocationAndAngles(entityLivingBase.posX, entityLivingBase.posY + entityLivingBase.getEyeHeight(), entityLivingBase.posZ, entityLivingBase.rotationYaw, entityLivingBase.rotationPitch);
      double d = Math.toRadians(this.rotationYaw);
      double d2 = Math.toRadians(this.rotationPitch);
      this.posX = this.posX - MathHelper.calculateAmount2(d) * 0.16F;
      this.posY -= 0.1F;
      this.posZ = this.posZ - MathHelper.calculateAmount(d) * 0.16F;
      this.setPosition(this.posX, this.posY, this.posZ);
      this.motionX = -MathHelper.calculateAmount(d) * MathHelper.calculateAmount2(d2);
      this.motionZ = MathHelper.calculateAmount2(d) * MathHelper.calculateAmount2(d2);
      this.motionY = -MathHelper.calculateAmount(d2);
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, f * 1.5F, 1.0F);
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObject(16, (byte)0);
   }

   @Override
   public void setThrowableHeading(double d, double d2, double d3, float f, float f2) {
      float f3 = (float)Math.sqrt(d * d + d2 * d2 + d3 * d3);
      d /= f3;
      d2 /= f3;
      d3 /= f3;
      d += this.rand.nextGaussian() * (this.rand.nextBoolean() ? -1 : 1) * 0.0075F * f2;
      d2 += this.rand.nextGaussian() * (this.rand.nextBoolean() ? -1 : 1) * 0.0075F * f2;
      d3 += this.rand.nextGaussian() * (this.rand.nextBoolean() ? -1 : 1) * 0.0075F * f2;
      d *= f;
      d2 *= f;
      d3 *= f;
      this.motionX = d;
      this.motionY = d2;
      this.motionZ = d3;
      float f4 = (float)Math.sqrt(d * d + d3 * d3);
      this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(d, d3) * 180.0 / Math.PI);
      this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(d2, f4) * 180.0 / Math.PI);
      this.ticksInGround = 0;
   }

   public EntityArrow(World world) {
      super(world);
      this.renderDistanceWeight = 10.0;
      this.setSize(0.5F, 0.5F);
   }

   public void setDamage(double d) {
      this.damage = d;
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
         this.prevRotationPitch = this.rotationPitch;
         this.prevRotationYaw = this.rotationYaw;
         this.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
         this.ticksInGround = 0;
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      this.xTile = nbtTagCompound.getShort("xTile");
      this.yTile = nbtTagCompound.getShort("yTile");
      this.zTile = nbtTagCompound.getShort("zTile");
      this.ticksInGround = nbtTagCompound.getShort("life");
      if (nbtTagCompound.hasKey("inTile", 8)) {
         this.inTile = Block.getBlockFromName(nbtTagCompound.getString("inTile"));
      } else {
         this.inTile = Block.getBlockById(nbtTagCompound.getByte("inTile") & 255);
      }

      this.inData = nbtTagCompound.getByte("inData") & 255;
      this.arrowShake = nbtTagCompound.getByte("shake") & 255;
      this.inGround = nbtTagCompound.getByte("inGround") == 1;
      if (nbtTagCompound.hasKey("damage", 99)) {
         this.damage = nbtTagCompound.getDouble("damage");
      }

      if (nbtTagCompound.hasKey("pickup", 99)) {
         this.canBePickedUp = nbtTagCompound.getByte("pickup");
      } else if (nbtTagCompound.hasKey("player", 99)) {
         this.canBePickedUp = nbtTagCompound.getBoolean("player") ? 1 : 0;
      }
   }

   @Override
   public void onCollideWithPlayer(EntityPlayer entityPlayer) {
      if (!this.worldObj.isRemote && this.inGround && this.arrowShake <= 0) {
         boolean flag = this.canBePickedUp == 1 || this.canBePickedUp == 2 && entityPlayer.capabilities.isCreativeMode();
         if (this.canBePickedUp == 1 && !entityPlayer.inventory.addItemStackToInventory(new ItemStack(Items.arrow, 1))) {
            flag = false;
         }

         if (flag) {
            this.playSound("random.pop", 0.2F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            entityPlayer.onItemPickup(this, 1);
            this.setDead();
         }
      }
   }

   public void setKnockbackStrength(int n) {
      this.knockbackStrength = n;
   }

   public double getDamage() {
      return this.damage;
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   public void setIsCritical(boolean flag) {
      byte b = this.dataWatcher.getWatchableObjectByte(16);
      if (flag) {
         this.dataWatcher.updateObject(16, (byte)(b | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(b & -2));
      }
   }
}
