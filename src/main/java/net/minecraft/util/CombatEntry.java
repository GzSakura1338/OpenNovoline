package net.minecraft.util;

import net.minecraft.entity.EntityLivingBase;

public class CombatEntry {
   private final DamageSource damageSrc;
   private final float health;
   private final float fallDistance;
   private final int time;
   private final float damage;
   private final String fallSuffix;

   public boolean isLivingDamageSrc() {
      return this.damageSrc.getEntity() instanceof EntityLivingBase;
   }

   public String getFallSuffix() {
      return this.fallSuffix;
   }

   public IChatComponent getDamageSrcDisplayName() {
      return this.getDamageSrc().getEntity() == null ? null : this.getDamageSrc().getEntity().getDisplayName();
   }

   public DamageSource getDamageSrc() {
      return this.damageSrc;
   }

   public CombatEntry(DamageSource damageSrc, int time, float health, float damage, String fallSuffix, float fallDistance) {
      this.damageSrc = damageSrc;
      this.time = time;
      this.damage = damage;
      this.health = health;
      this.fallSuffix = fallSuffix;
      this.fallDistance = fallDistance;
   }

   public float getDamageAmount() {
      return this.damageSrc == DamageSource.outOfWorld ? Float.MAX_VALUE : this.fallDistance;
   }

   public float getDamage() {
      return this.damage;
   }
}
