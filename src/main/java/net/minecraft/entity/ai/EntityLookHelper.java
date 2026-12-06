package net.minecraft.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class EntityLookHelper {
   private EntityLiving entity;
   private double posY;
   private boolean isLooking;
   private float deltaLookPitch;
   private double posZ;
   private double posX;
   private float deltaLookYaw;

   public void onUpdateLook() {
      this.entity.rotationPitch = 0.0F;
      if (this.isLooking) {
         this.isLooking = false;
         double d = this.posX - this.entity.posX;
         double d2 = this.posY - (this.entity.posY + this.entity.getEyeHeight());
         double d3 = this.posZ - this.entity.posZ;
         double d4 = (float)Math.sqrt(d * d + d3 * d3);
         float f = (float)(MathHelper.atan2(d3, d) * 180.0 / Math.PI) - 90.0F;
         float f2 = (float)(-(MathHelper.atan2(d2, d4) * 180.0 / Math.PI));
         this.entity.rotationPitch = this.updateRotation(this.entity.rotationPitch, f2, this.deltaLookPitch);
         this.entity.rotationYawHead = this.updateRotation(this.entity.rotationYawHead, f, this.deltaLookYaw);
      } else {
         this.entity.rotationYawHead = this.updateRotation(this.entity.rotationYawHead, this.entity.renderYawOffset, 10.0F);
      }

      float f3 = MathHelper.wrapAngleTo180_float(this.entity.rotationYawHead - this.entity.renderYawOffset);
      if (!this.entity.getNavigator().noPath()) {
         if (f3 < -75.0F) {
            this.entity.rotationYawHead = this.entity.renderYawOffset - 75.0F;
         }

         if (f3 > 75.0F) {
            this.entity.rotationYawHead = this.entity.renderYawOffset + 75.0F;
         }
      }
   }

   public double getLookPosX() {
      return this.posX;
   }

   public double getLookPosY() {
      return this.posY;
   }

   public void setLookPosition(double d, double d2, double d3, float f, float f2) {
      this.posX = d;
      this.posY = d2;
      this.posZ = d3;
      this.deltaLookYaw = f;
      this.deltaLookPitch = f2;
      this.isLooking = true;
   }

   public boolean getIsLooking() {
      return this.isLooking;
   }

   private float updateRotation(float f, float f2, float f3) {
      float f4 = MathHelper.wrapAngleTo180_float(f2 - f);
      if (f4 > f3) {
         f4 = f3;
      }

      if (f4 < -f3) {
         f4 = -f3;
      }

      return f + f4;
   }

   public double getLookPosZ() {
      return this.posZ;
   }

   public void setLookPositionWithEntity(Entity entity, float f, float f2) {
      this.posX = entity.posX;
      if (entity instanceof EntityLivingBase) {
         this.posY = entity.posY + entity.getEyeHeight();
      } else {
         this.posY = (entity.getEntityBoundingBox().minY + entity.getEntityBoundingBox().maxY) / 2.0;
      }

      this.posZ = entity.posZ;
      this.deltaLookYaw = f;
      this.deltaLookPitch = f2;
      this.isLooking = true;
   }

   public EntityLookHelper(EntityLiving entity) {
      this.entity = entity;
   }
}
