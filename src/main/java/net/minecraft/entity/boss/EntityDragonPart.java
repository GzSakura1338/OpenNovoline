package net.minecraft.entity.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;

public class EntityDragonPart extends Entity {
   public final String partName;
   public final IEntityMultiPart entityDragonObj;

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
   }

   @Override
   public boolean isEntityEqual(Entity entity) {
      return this == entity || this.entityDragonObj == entity;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      return !this.isEntityInvulnerable(damageSource) && this.entityDragonObj.attackEntityFromPart(this, damageSource, f);
   }

   @Override
   public void entityInit() {
   }

   public EntityDragonPart(IEntityMultiPart iEntityMultiPart, String partName, float f, float f2) {
      super(iEntityMultiPart.getWorld());
      this.setSize(f, f2);
      this.entityDragonObj = iEntityMultiPart;
      this.partName = partName;
   }

   @Override
   public boolean canBeCollidedWith() {
      return true;
   }
}
