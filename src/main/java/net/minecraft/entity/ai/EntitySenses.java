package net.minecraft.entity.ai;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

public class EntitySenses {
   public List<Entity> unseenEntities;
   public List<Entity> seenEntities = Lists.<Entity>newArrayList();
   public EntityLiving entityObj;

   public EntitySenses(EntityLiving entityObj) {
      this.unseenEntities = Lists.<Entity>newArrayList();
      this.entityObj = entityObj;
   }

   public void clearSensingCache() {
      this.seenEntities.clear();
      this.unseenEntities.clear();
   }

   public boolean canSee(Entity entity) {
      if (this.seenEntities.contains(entity)) {
         return true;
      } else if (this.unseenEntities.contains(entity)) {
         return false;
      } else {
         this.entityObj.worldObj.theProfiler.startSection("canSee");
         boolean flag = this.entityObj.canEntityBeSeen(entity);
         this.entityObj.worldObj.theProfiler.endSection();
         if (flag) {
            this.seenEntities.add(entity);
         } else {
            this.unseenEntities.add(entity);
         }

         return flag;
      }
   }
}
