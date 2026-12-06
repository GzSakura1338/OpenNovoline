package net.minecraft.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import org.apache.commons.lang3.Validate;

public abstract class EntityHanging extends Entity {
   public BlockPos hangingPosition;
   public EnumFacing facingDirection;
   private int tickCounter1;

   @Override
   public void moveEntity(double d, double d2, double d3) {
      if (!this.worldObj.isRemote && !this.isDead && d * d + d2 * d2 + d3 * d3 > 0.0) {
         this.setDead();
         this.onBroken((Entity)null);
      }
   }

   @Override
   public boolean shouldSetPosAfterLoading() {
      return false;
   }

   @Override
   public EnumFacing getHorizontalFacing() {
      return this.facingDirection;
   }

   public boolean onValidSurface() {
      if (!this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty()) {
         return false;
      } else {
         int n = Math.max(1, this.getWidthPixels() / 16);
         int n2 = Math.max(1, this.getHeightPixels() / 16);
         BlockPos blockPos = this.hangingPosition.offset(this.facingDirection.getOpposite());
         EnumFacing enumFacing = this.facingDirection.rotateYCCW();

         for (int i = 0; i < n; i++) {
            for (int j = 0; j < n2; j++) {
               BlockPos blockPos2 = blockPos.offset(enumFacing, i).up(j);
               Block block = this.worldObj.getBlockState(blockPos2).getBlock();
               if (!block.getMaterial().isSolid() && !BlockRedstoneDiode.isRedstoneRepeaterBlockID(block)) {
                  return false;
               }
            }
         }

         for (Entity entity : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox())) {
            if (entity instanceof EntityHanging) {
               return false;
            }
         }

         return true;
      }
   }

   public BlockPos getHangingPosition() {
      return this.hangingPosition;
   }

   @Override
   public void entityInit() {
   }

   public EntityHanging(World world) {
      super(world);
      this.setSize(0.5F, 0.5F);
   }

   private double getOffsetForSize(int n) {
      return n % 32 == 0 ? 0.5 : 0.0;
   }

   @Override
   public void addVelocity(double d, double d2, double d3) {
      if (!this.worldObj.isRemote && !this.isDead && d * d + d2 * d2 + d3 * d3 > 0.0) {
         this.setDead();
         this.onBroken((Entity)null);
      }
   }

   @Override
   public void setPosition(double d, double d2, double d3) {
      this.posX = d;
      this.posY = d2;
      this.posZ = d3;
      BlockPos blockPos = this.hangingPosition;
      this.hangingPosition = new BlockPos(d, d2, d3);
      if (!this.hangingPosition.equals(blockPos)) {
         this.updateBoundingBox();
         this.isAirBorne = true;
      }
   }

   public abstract void onBroken(Entity entity);

   @Override
   public boolean hitByEntity(Entity entity) {
      return entity instanceof EntityPlayer && this.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)entity), 0.0F);
   }

   public abstract int getHeightPixels();

   public abstract int getWidthPixels();

   @Override
   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.tickCounter1++ == 100 && !this.worldObj.isRemote) {
         this.tickCounter1 = 0;
         if (!this.isDead && !this.onValidSurface()) {
            this.setDead();
            this.onBroken((Entity)null);
         }
      }
   }

   public void updateFacingWithBoundingBox(EnumFacing enumFacing) {
      Validate.notNull(enumFacing);
      Validate.isTrue(enumFacing.getAxis().isHorizontal());
      this.facingDirection = enumFacing;
      this.prevRotationYaw = this.rotationYaw = this.facingDirection.getHorizontalIndex() * 90;
      this.updateBoundingBox();
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else {
         if (!this.isDead && !this.worldObj.isRemote) {
            this.setDead();
            this.setBeenAttacked();
            this.onBroken(damageSource.getEntity());
         }

         return true;
      }
   }

   @Override
   public boolean canBeCollidedWith() {
      return true;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      this.hangingPosition = new BlockPos(nbtTagCompound.getInteger("TileX"), nbtTagCompound.getInteger("TileY"), nbtTagCompound.getInteger("TileZ"));
      EnumFacing enumFacing;
      if (nbtTagCompound.hasKey("Direction", 99)) {
         enumFacing = EnumFacing.getHorizontal(nbtTagCompound.getByte("Direction"));
         this.hangingPosition = this.hangingPosition.offset(enumFacing);
      } else if (nbtTagCompound.hasKey("Facing", 99)) {
         enumFacing = EnumFacing.getHorizontal(nbtTagCompound.getByte("Facing"));
      } else {
         enumFacing = EnumFacing.getHorizontal(nbtTagCompound.getByte("Dir"));
      }

      this.updateFacingWithBoundingBox(enumFacing);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setByte("Facing", (byte)this.facingDirection.getHorizontalIndex());
      nbtTagCompound.setInteger("TileX", this.getHangingPosition().getX());
      nbtTagCompound.setInteger("TileY", this.getHangingPosition().getY());
      nbtTagCompound.setInteger("TileZ", this.getHangingPosition().getZ());
   }

   public EntityHanging(World world, BlockPos hangingPosition) {
      this(world);
      this.hangingPosition = hangingPosition;
   }

   private void updateBoundingBox() {
      if (this.facingDirection != null) {
         double d = this.hangingPosition.getX() + 0.5;
         double d2 = this.hangingPosition.getY() + 0.5;
         double d3 = this.hangingPosition.getZ() + 0.5;
         double d4 = this.getOffsetForSize(this.getWidthPixels());
         double d5 = this.getOffsetForSize(this.getHeightPixels());
         d -= this.facingDirection.getFrontOffsetX() * 0.46875;
         d3 -= this.facingDirection.getFrontOffsetZ() * 0.46875;
         d2 += d5;
         EnumFacing enumFacing = this.facingDirection.rotateYCCW();
         d += d4 * enumFacing.getFrontOffsetX();
         d3 += d4 * enumFacing.getFrontOffsetZ();
         this.posX = d;
         this.posY = d2;
         this.posZ = d3;
         double widthPixels = this.getWidthPixels();
         double heightPixels = this.getHeightPixels();
         double d8 = this.getWidthPixels();
         if (this.facingDirection.getAxis() == EnumFacing.Axis.Z) {
            d8 = 1.0;
         } else {
            widthPixels = 1.0;
         }

         widthPixels /= 32.0;
         heightPixels /= 32.0;
         d8 /= 32.0;
         this.setEntityBoundingBox(new AxisAlignedBB(d - widthPixels, d2 - heightPixels, d3 - d8, d + widthPixels, d2 + heightPixels, d3 + d8));
      }
   }
}
