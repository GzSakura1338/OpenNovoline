package net.minecraft.entity.player;

import net.minecraft.nbt.NBTTagCompound;

public class PlayerCapabilities {
   private boolean disableDamage;
   private float walkSpeed;
   private boolean isCreativeMode;
   private boolean allowFlying;
   private boolean allowEdit = true;
   private float flySpeed = 0.05F;
   private boolean isFlying;

   public boolean isDisableDamage() {
      return this.disableDamage;
   }

   public boolean isCreativeMode() {
      return this.isCreativeMode;
   }

   public void setFlySpeed(float f) {
      this.flySpeed = f;
   }

   public float getFlySpeed() {
      return this.flySpeed;
   }

   public boolean isAllowEdit() {
      return this.allowEdit;
   }

   public float getWalkSpeed() {
      return this.walkSpeed;
   }

   public void setIsFlying(boolean flag) {
      this.isFlying = flag;
   }

   public boolean isFlying() {
      return this.isFlying;
   }

   public void setDisableDamage(boolean flag) {
      this.disableDamage = flag;
   }

   public void setAllowEdit(boolean flag) {
      this.allowEdit = flag;
   }

   public void setIsCreativeMode(boolean flag) {
      this.isCreativeMode = flag;
   }

   public void writeCapabilitiesToNBT(NBTTagCompound nbtTagCompound) {
      NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
      nbtTagCompound2.setBoolean("invulnerable", this.disableDamage);
      nbtTagCompound2.setBoolean("flying", this.isFlying);
      nbtTagCompound2.setBoolean("mayfly", this.allowFlying);
      nbtTagCompound2.setBoolean("instabuild", this.isCreativeMode);
      nbtTagCompound2.setBoolean("mayBuild", this.allowEdit);
      nbtTagCompound2.setFloat("flySpeed", this.flySpeed);
      nbtTagCompound2.setFloat("walkSpeed", this.walkSpeed);
      nbtTagCompound.setTag("abilities", nbtTagCompound2);
   }

   public void setPlayerWalkSpeed(float f) {
      this.walkSpeed = f;
   }

   public boolean isAllowFlying() {
      return this.allowFlying;
   }

   public PlayerCapabilities() {
      this.walkSpeed = 0.1F;
   }

   public void readCapabilitiesFromNBT(NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound.hasKey("abilities", 10)) {
         NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("abilities");
         this.disableDamage = nbtTagCompound2.getBoolean("invulnerable");
         this.isFlying = nbtTagCompound2.getBoolean("flying");
         this.allowFlying = nbtTagCompound2.getBoolean("mayfly");
         this.isCreativeMode = nbtTagCompound2.getBoolean("instabuild");
         if (nbtTagCompound2.hasKey("flySpeed", 99)) {
            this.flySpeed = nbtTagCompound2.getFloat("flySpeed");
            this.walkSpeed = nbtTagCompound2.getFloat("walkSpeed");
         }

         if (nbtTagCompound2.hasKey("mayBuild", 1)) {
            this.allowEdit = nbtTagCompound2.getBoolean("mayBuild");
         }
      }
   }

   public void setAllowFlying(boolean flag) {
      this.allowFlying = flag;
   }
}
