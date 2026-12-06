package wtf.novoline.module.movement;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.EventState;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;

public class AutoJump extends Module {
   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE && this.minecraft.thePlayer.onGround) {
         this.minecraft.thePlayer.jump();
      }
   }

   public AutoJump(@NotNull ModuleManager moduleManager, @NotNull ModuleCategory moduleCategory, @NotNull String name, @NotNull String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
   }
}
