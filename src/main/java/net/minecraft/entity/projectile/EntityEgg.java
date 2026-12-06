package net.minecraft.entity.projectile;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityEgg extends EntityThrowable {
   public EntityEgg(World world) {
      super(world);
   }

   public EntityEgg(World world, double d, double d2, double d3) {
      super(world, d, d2, d3);
   }

   public EntityEgg(World world, EntityLivingBase entityLivingBase) {
      super(world, entityLivingBase);
   }

   @Override
   public void onImpact(MovingObjectPosition movingObjectPosition) {
      if (movingObjectPosition.entityHit != null) {
         movingObjectPosition.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 0.0F);
      }

      if (!this.worldObj.isRemote && this.rand.nextInt(8) == 0) {
         int n = 1;
         if (this.rand.nextInt(32) == 0) {
            n = 4;
         }

         for (int i = 0; i < n; i++) {
            EntityChicken entityChicken = new EntityChicken(this.worldObj);
            entityChicken.setGrowingAge(-24000);
            entityChicken.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
            this.worldObj.spawnEntityInWorld(entityChicken);
         }
      }

      for (int j = 0; j < 8; j++) {
         this.worldObj
            .spawnParticle(
               EnumParticleTypes.ITEM_CRACK,
               this.posX,
               this.posY,
               this.posZ,
               (this.rand.nextFloat() - 0.5) * 0.08,
               (this.rand.nextFloat() - 0.5) * 0.08,
               (this.rand.nextFloat() - 0.5) * 0.08,
               Item.getIdFromItem(Items.egg)
            );
      }

      if (!this.worldObj.isRemote) {
         this.setDead();
      }
   }
}
