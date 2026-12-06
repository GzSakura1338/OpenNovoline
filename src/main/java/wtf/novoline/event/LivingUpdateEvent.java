package wtf.novoline.event;

import net.minecraft.entity.Entity;

public class LivingUpdateEvent implements Event {
   private final Entity entity;

   public Entity getEntity() {
      return this.entity;
   }

   public LivingUpdateEvent(Entity entity) {
      this.entity = entity;
   }
}
