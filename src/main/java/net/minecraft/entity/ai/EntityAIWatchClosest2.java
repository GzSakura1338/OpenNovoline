package net.minecraft.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

public class EntityAIWatchClosest2 extends EntityAIWatchClosest {
   public EntityAIWatchClosest2(EntityLiving theWatcher, Class<? extends Entity> watchedClass, float maxDistanceForPlayer, float chance) {
      super(theWatcher, watchedClass, maxDistanceForPlayer, chance);
      this.setMutexBits(3);
   }
}
