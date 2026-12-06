package wtf.novoline.event;

import net.minecraft.client.model.ModelPlayer;
import net.minecraft.entity.Entity;

public class PlayerModelPoseEvent implements Event {
   private ModelPlayer modelPlayer;
   private Entity entity;

   public PlayerModelPoseEvent(Entity entity, ModelPlayer modelPlayer) {
      this.modelPlayer = modelPlayer;
      this.entity = entity;
   }

   public ModelPlayer getModelPlayer() {
      return this.modelPlayer;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
