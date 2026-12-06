package wtf.novoline.script.api;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import wtf.novoline.event.ScriptApi;

public class EntityUtil {
   @ScriptApi
   public double getEyeHeight(Entity entity) {
      return entity.getEyeHeight();
   }

   @ScriptApi
   public double getX(Entity entity) {
      return entity.posX;
   }

   @ScriptApi
   public String getName(Entity entity) {
      return entity.getName();
   }

   @ScriptApi
   public double getPrevPosZ(Entity entity) {
      return entity.prevPosZ;
   }

   @ScriptApi
   public double getHealth(Entity entity) {
      return ((EntityLivingBase)entity).getHealth();
   }

   @ScriptApi
   public double getZ(Entity entity) {
      return entity.posZ;
   }

   @ScriptApi
   public boolean isDead(Entity entity) {
      return entity.isDead;
   }

   @ScriptApi
   public ItemStack getHeldItem(EntityLivingBase entityLivingBase) {
      return entityLivingBase.getHeldItem();
   }

   @ScriptApi
   public double getPrevPosY(Entity entity) {
      return entity.prevPosY;
   }

   @ScriptApi
   public double getY(Entity entity) {
      return entity.posY;
   }

   @ScriptApi
   public double getPrevPosX(Entity entity) {
      return entity.prevPosX;
   }

   @ScriptApi
   public UUID getUUID(Entity entity) {
      return entity.getUUID();
   }
}
