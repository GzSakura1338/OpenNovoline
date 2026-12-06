package net.minecraft.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.EnumDifficulty;

public class FoodStats {
   private int prevFoodLevel;
   private int foodLevel = 20;
   private int foodTimer;
   private float foodExhaustionLevel;
   private float foodSaturationLevel = 5.0F;

   public boolean needFood() {
      return this.foodLevel < 20;
   }

   public void onUpdate(EntityPlayer entityPlayer) {
      EnumDifficulty difficulty = entityPlayer.worldObj.getDifficulty();
      this.prevFoodLevel = this.foodLevel;
      if (this.foodExhaustionLevel > 4.0F) {
         this.foodExhaustionLevel -= 4.0F;
         if (this.foodSaturationLevel > 0.0F) {
            this.foodSaturationLevel = Math.max(this.foodSaturationLevel - 1.0F, 0.0F);
         } else if (difficulty != EnumDifficulty.PEACEFUL) {
            this.foodLevel = Math.max(this.foodLevel - 1, 0);
         }
      }

      if (entityPlayer.worldObj.getGameRules().getBoolean("naturalRegeneration") && this.foodLevel >= 18 && entityPlayer.shouldHeal()) {
         this.foodTimer++;
         if (this.foodTimer >= 80) {
            entityPlayer.heal(1.0F);
            this.addExhaustion(3.0F);
            this.foodTimer = 0;
         }
      } else if (this.foodLevel <= 0) {
         this.foodTimer++;
         if (this.foodTimer >= 80) {
            if (entityPlayer.getHealth() > 10.0F || difficulty == EnumDifficulty.HARD || entityPlayer.getHealth() > 1.0F && difficulty == EnumDifficulty.NORMAL) {
               entityPlayer.attackEntityFrom(DamageSource.starve, 1.0F);
            }

            this.foodTimer = 0;
         }
      } else {
         this.foodTimer = 0;
      }
   }

   public void setFoodLevel(int n) {
      this.foodLevel = n;
   }

   public void addExhaustion(float f) {
      this.foodExhaustionLevel = Math.min(this.foodExhaustionLevel + f, 40.0F);
   }

   public void addStats(ItemFood itemFood, ItemStack itemStack) {
      this.addStats(itemFood.getHealAmount(itemStack), itemFood.getSaturationModifier(itemStack));
   }

   public int getFoodLevel() {
      return this.foodLevel;
   }

   public void writeNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setInteger("foodLevel", this.foodLevel);
      nbtTagCompound.setInteger("foodTickTimer", this.foodTimer);
      nbtTagCompound.setFloat("foodSaturationLevel", this.foodSaturationLevel);
      nbtTagCompound.setFloat("foodExhaustionLevel", this.foodExhaustionLevel);
   }

   public void addStats(int n, float f) {
      this.foodLevel = Math.min(n + this.foodLevel, 20);
      this.foodSaturationLevel = Math.min(this.foodSaturationLevel + n * f * 2.0F, this.foodLevel);
   }

   public void readNBT(NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound.hasKey("foodLevel", 99)) {
         this.foodLevel = nbtTagCompound.getInteger("foodLevel");
         this.foodTimer = nbtTagCompound.getInteger("foodTickTimer");
         this.foodSaturationLevel = nbtTagCompound.getFloat("foodSaturationLevel");
         this.foodExhaustionLevel = nbtTagCompound.getFloat("foodExhaustionLevel");
      }
   }

   public float getSaturationLevel() {
      return this.foodSaturationLevel;
   }

   public void setFoodSaturationLevel(float f) {
      this.foodSaturationLevel = f;
   }

   public int getPrevFoodLevel() {
      return this.prevFoodLevel;
   }

   public FoodStats() {
      this.prevFoodLevel = 20;
   }
}
