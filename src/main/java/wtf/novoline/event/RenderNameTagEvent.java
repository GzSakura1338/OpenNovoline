package wtf.novoline.event;

import net.minecraft.entity.Entity;

public class RenderNameTagEvent extends CancellableEvent {
   public final Entity entity;

   public Entity getEntity() {
      return this.entity;
   }

   public RenderNameTagEvent(Entity entity) {
      this.entity = entity;
   }
}
