package net.minecraft.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class EntityDamageSource extends DamageSource {
   private boolean isThornsDamage = false;
   public Entity damageSourceEntity;

   public boolean getIsThornsDamage() {
      return this.isThornsDamage;
   }

   @Override
   public boolean isDifficultyScaled() {
      return this.damageSourceEntity != null && this.damageSourceEntity instanceof EntityLivingBase && !(this.damageSourceEntity instanceof EntityPlayer);
   }

   public EntityDamageSource(String damageType, Entity damageSourceEntity) {
      super(damageType);
      this.damageSourceEntity = damageSourceEntity;
   }

   @Override
   public Entity getEntity() {
      return this.damageSourceEntity;
   }

   public EntityDamageSource setIsThornsDamage() {
      this.isThornsDamage = true;
      return this;
   }

   @Override
   public IChatComponent getDeathMessage(EntityLivingBase entityLivingBase) {
      ItemStack itemStack = this.damageSourceEntity instanceof EntityLivingBase ? ((EntityLivingBase)this.damageSourceEntity).getHeldItem() : null;
      String string = "death.attack." + this.damageType;
      String string2 = string + ".item";
      return itemStack != null && itemStack.hasDisplayName() && StatCollector.canTranslate(string2)
         ? new ChatComponentTranslation(string2, entityLivingBase.getDisplayName(), this.damageSourceEntity.getDisplayName(), itemStack.getChatComponent())
         : new ChatComponentTranslation(string, entityLivingBase.getDisplayName(), this.damageSourceEntity.getDisplayName());
   }
}
