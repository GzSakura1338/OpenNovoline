package net.minecraft.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PotionEffect {
   private static final Logger LOGGER = LogManager.getLogger();
   private int duration;
   private final int potionID;
   private boolean showParticles;
   private boolean isAmbient;
   private boolean isPotionDurationMax;
   public double doubleValue;
   private int amplifier;
   public double doubleValue2;
   public double doubleValue3;
   public double doubleValue4;
   private boolean isSplashPotion;

   public boolean getIsPotionDurationMax() {
      return this.isPotionDurationMax;
   }

   public PotionEffect(int potionID, int duration, int amplifier, boolean isAmbient, boolean showParticles) {
      this.potionID = potionID;
      this.duration = duration;
      this.amplifier = amplifier;
      this.isAmbient = isAmbient;
      this.showParticles = showParticles;
   }

   public int getPotionID() {
      return this.potionID;
   }

   public PotionEffect(Potion potion, int duration, int amplifier) {
      this(potion.getId(), duration, amplifier, false, true);
   }

   public void performEffect(EntityLivingBase entityLivingBase) {
      if (this.duration > 0) {
         Potion.potionTypes[this.potionID].performEffect(entityLivingBase, this.amplifier);
      }
   }

   public String toString() {
      String string;
      if (this.getAmplifier() > 0) {
         string = this.getEffectName() + " x " + (this.getAmplifier() + 1) + ", Duration: " + this.getDuration();
      } else {
         string = this.getEffectName() + ", Duration: " + this.getDuration();
      }

      if (this.isSplashPotion) {
         string = string + ", Splash: true";
      }

      if (!this.showParticles) {
         string = string + ", Particles: false";
      }

      return Potion.potionTypes[this.potionID].isUsable() ? "(" + string + ")" : string;
   }

   public boolean equals(Object object) {
      if (!(object instanceof PotionEffect)) {
         return false;
      } else {
         PotionEffect potionEffect = (PotionEffect)object;
         return this.potionID == potionEffect.potionID
            && this.amplifier == potionEffect.amplifier
            && this.duration == potionEffect.duration
            && this.isSplashPotion == potionEffect.isSplashPotion
            && this.isAmbient == potionEffect.isAmbient;
      }
   }

   public int getDuration() {
      return this.duration;
   }

   public void setShowParticles(boolean flag) {
      this.showParticles = flag;
   }

   public PotionEffect(int potionID, int duration) {
      this(potionID, duration, 0);
   }

   public boolean getIsAmbient() {
      return this.isAmbient;
   }

   public NBTTagCompound writeCustomPotionEffectToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setByte("Id", (byte)this.getPotionID());
      nbtTagCompound.setByte("Amplifier", (byte)this.getAmplifier());
      nbtTagCompound.setInteger("Duration", this.getDuration());
      nbtTagCompound.setBoolean("Ambient", this.getIsAmbient());
      nbtTagCompound.setBoolean("ShowParticles", this.getIsShowParticles());
      return nbtTagCompound;
   }

   public boolean getIsShowParticles() {
      return this.showParticles;
   }

   public void setSplashPotion(boolean flag) {
      this.isSplashPotion = flag;
   }

   private void run() {
      this.duration--;
   }

   public String getEffectName() {
      return Potion.potionTypes[this.potionID].getName();
   }

   public boolean onUpdate(EntityLivingBase entityLivingBase) {
      if (this.duration > 0) {
         if (Potion.potionTypes[this.potionID].isReady(this.duration, this.amplifier)) {
            this.performEffect(entityLivingBase);
         }

         this.run();
      }

      return this.duration > 0;
   }

   public void combine(PotionEffect potionEffect) {
      if (this.potionID != potionEffect.potionID) {
         LOGGER.warn("This method should only be called for matching effects!");
      }

      if (potionEffect.amplifier > this.amplifier) {
         this.amplifier = potionEffect.amplifier;
         this.duration = potionEffect.duration;
      } else if (potionEffect.amplifier == this.amplifier && this.duration < potionEffect.duration) {
         this.duration = potionEffect.duration;
      } else if (!potionEffect.isAmbient && this.isAmbient) {
         this.isAmbient = potionEffect.isAmbient;
      }

      this.showParticles = potionEffect.showParticles;
   }

   public PotionEffect(int potionID, int duration, int amplifier) {
      this(potionID, duration, amplifier, false, true);
   }

   public int getAmplifier() {
      return this.amplifier;
   }

   public int hashCode() {
      return this.potionID;
   }

   public static PotionEffect readCustomPotionEffectFromNBT(NBTTagCompound nbtTagCompound) {
      byte b = nbtTagCompound.getByte("Id");
      if (b >= 0 && b < Potion.potionTypes.length && Potion.potionTypes[b] != null) {
         byte b2 = nbtTagCompound.getByte("Amplifier");
         int n = nbtTagCompound.getInteger("Duration");
         boolean flag = nbtTagCompound.getBoolean("Ambient");
         boolean flag2 = true;
         if (nbtTagCompound.hasKey("ShowParticles", 1)) {
            flag2 = nbtTagCompound.getBoolean("ShowParticles");
         }

         return new PotionEffect(b, n, b2, flag, flag2);
      } else {
         return null;
      }
   }

   public PotionEffect(PotionEffect potionEffect) {
      this.potionID = potionEffect.potionID;
      this.duration = potionEffect.duration;
      this.amplifier = potionEffect.amplifier;
      this.isAmbient = potionEffect.isAmbient;
      this.showParticles = potionEffect.showParticles;
   }

   public void setPotionDurationMax(boolean flag) {
      this.isPotionDurationMax = flag;
   }
}
