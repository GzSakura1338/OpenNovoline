package net.minecraft.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class EntityDamageSourceIndirect extends EntityDamageSource {
   private Entity indirectEntity;

   @Override
   public IChatComponent getDeathMessage(EntityLivingBase entityLivingBase) {
      IChatComponent iChatComponent = this.indirectEntity == null ? this.damageSourceEntity.getDisplayName() : this.indirectEntity.getDisplayName();
      ItemStack itemStack = this.indirectEntity instanceof EntityLivingBase ? ((EntityLivingBase)this.indirectEntity).getHeldItem() : null;
      String string = "death.attack." + this.damageType;
      String string2 = string + ".item";
      return itemStack != null && itemStack.hasDisplayName() && StatCollector.canTranslate(string2)
         ? new ChatComponentTranslation(string2, entityLivingBase.getDisplayName(), iChatComponent, itemStack.getChatComponent())
         : new ChatComponentTranslation(string, entityLivingBase.getDisplayName(), iChatComponent);
   }

   @Override
   public Entity getSourceOfDamage() {
      return this.damageSourceEntity;
   }

   public EntityDamageSourceIndirect(String damageType, Entity damageSourceEntity, Entity indirectEntity) {
      super(damageType, damageSourceEntity);
      this.indirectEntity = indirectEntity;
   }

   @Override
   public Entity getEntity() {
      return this.indirectEntity;
   }
}
