package net.minecraft.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.world.Explosion;

public class DamageSource {
   public static DamageSource inFire = new DamageSource("inFire").setFireDamage();
   public static DamageSource lightningBolt = new DamageSource("lightningBolt");
   public static DamageSource onFire = new DamageSource("onFire").setDamageBypassesArmor().setFireDamage();
   public static DamageSource lava = new DamageSource("lava").setFireDamage();
   public static DamageSource inWall = new DamageSource("inWall").setDamageBypassesArmor();
   public static DamageSource drown = new DamageSource("drown").setDamageBypassesArmor();
   public static DamageSource starve = new DamageSource("starve").setDamageBypassesArmor().setDamageIsAbsolute();
   public static DamageSource cactus = new DamageSource("cactus");
   public static DamageSource fall = new DamageSource("fall").setDamageBypassesArmor();
   public static DamageSource outOfWorld = new DamageSource("outOfWorld").setDamageBypassesArmor().setDamageAllowedInCreativeMode();
   public static DamageSource generic = new DamageSource("generic").setDamageBypassesArmor();
   public static DamageSource magic = new DamageSource("magic").setDamageBypassesArmor().setMagicDamage();
   public static DamageSource wither = new DamageSource("wither").setDamageBypassesArmor();
   public static DamageSource anvil = new DamageSource("anvil");
   public static DamageSource fallingBlock = new DamageSource("fallingBlock");
   private boolean projectile;
   private boolean fireDamage;
   private boolean explosion;
   private boolean damageIsAbsolute;
   private boolean isDamageAllowedInCreativeMode;
   public String damageType;
   private boolean magicDamage;
   private float hungerDamage = 0.3F;
   private boolean difficultyScaled;
   private boolean isUnblockable;

   public Entity getSourceOfDamage() {
      return this.getEntity();
   }

   public static DamageSource causeThrownDamage(Entity entity, Entity entity2) {
      return new EntityDamageSourceIndirect("thrown", entity, entity2).setProjectile();
   }

   public boolean isDifficultyScaled() {
      return this.difficultyScaled;
   }

   public boolean isProjectile() {
      return this.projectile;
   }

   public boolean isCreativePlayer() {
      Entity entity = this.getEntity();
      return entity instanceof EntityPlayer && ((EntityPlayer)entity).capabilities.isCreativeMode();
   }

   public DamageSource setProjectile() {
      this.projectile = true;
      return this;
   }

   public String getDamageType() {
      return this.damageType;
   }

   public DamageSource setExplosion() {
      this.explosion = true;
      return this;
   }

   public static DamageSource causeArrowDamage(EntityArrow entityArrow, Entity entity) {
      return new EntityDamageSourceIndirect("arrow", entityArrow, entity).setProjectile();
   }

   public boolean isDamageAbsolute() {
      return this.damageIsAbsolute;
   }

   public boolean isExplosion() {
      return this.explosion;
   }

   public DamageSource setDamageBypassesArmor() {
      this.isUnblockable = true;
      this.hungerDamage = 0.0F;
      return this;
   }

   public DamageSource setDifficultyScaled() {
      this.difficultyScaled = true;
      return this;
   }

   public static DamageSource causeMobDamage(EntityLivingBase entityLivingBase) {
      return new EntityDamageSource("mob", entityLivingBase);
   }

   public static DamageSource causeIndirectMagicDamage(Entity entity, Entity entity2) {
      return new EntityDamageSourceIndirect("indirectMagic", entity, entity2).setDamageBypassesArmor().setMagicDamage();
   }

   public DamageSource setDamageAllowedInCreativeMode() {
      this.isDamageAllowedInCreativeMode = true;
      return this;
   }

   public static DamageSource causePlayerDamage(EntityPlayer entityPlayer) {
      return new EntityDamageSource("player", entityPlayer);
   }

   public boolean isUnblockable() {
      return this.isUnblockable;
   }

   public static DamageSource setExplosionSource(Explosion explosion) {
      return explosion != null && explosion.getExplosivePlacedBy() != null
         ? new EntityDamageSource("explosion.player", explosion.getExplosivePlacedBy()).setDifficultyScaled().setExplosion()
         : new DamageSource("explosion").setDifficultyScaled().setExplosion();
   }

   public boolean isFireDamage() {
      return this.fireDamage;
   }

   public static DamageSource causeFireballDamage(EntityFireball entityFireball, Entity entity) {
      return entity == null
         ? new EntityDamageSourceIndirect("onFire", entityFireball, entityFireball).setFireDamage().setProjectile()
         : new EntityDamageSourceIndirect("fireball", entityFireball, entity).setFireDamage().setProjectile();
   }

   public DamageSource setFireDamage() {
      this.fireDamage = true;
      return this;
   }

   public Entity getEntity() {
      return null;
   }

   public DamageSource setDamageIsAbsolute() {
      this.damageIsAbsolute = true;
      this.hungerDamage = 0.0F;
      return this;
   }

   public boolean canHarmInCreative() {
      return this.isDamageAllowedInCreativeMode;
   }

   public boolean isMagicDamage() {
      return this.magicDamage;
   }

   public DamageSource setMagicDamage() {
      this.magicDamage = true;
      return this;
   }

   public float getHungerDamage() {
      return this.hungerDamage;
   }

   public DamageSource(String damageType) {
      this.damageType = damageType;
   }

   public IChatComponent getDeathMessage(EntityLivingBase entityLivingBase) {
      EntityLivingBase attackingEntity = entityLivingBase.getAttackingEntity();
      String string = "death.attack." + this.damageType;
      String string2 = string + ".player";
      return attackingEntity != null && StatCollector.canTranslate(string2)
         ? new ChatComponentTranslation(string2, entityLivingBase.getDisplayName(), attackingEntity.getDisplayName())
         : new ChatComponentTranslation(string, entityLivingBase.getDisplayName());
   }

   public static DamageSource causeThornsDamage(Entity entity) {
      return new EntityDamageSource("thorns", entity).setIsThornsDamage().setMagicDamage();
   }
}
