package wtf.novoline.event;

import net.minecraft.entity.Entity;

public class WorldEntityEvent implements Event {
   private final WorldEntityAction action;
   private final Entity entity;

   public WorldEntityAction getAction() {
      return this.action;
   }

   public WorldEntityEvent(Entity entity, WorldEntityAction action) {
      this.entity = entity;
      this.action = action;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
