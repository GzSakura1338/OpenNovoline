package wtf.novoline.module.misc;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.EventState;
import net.minecraft.client.gui.GuiGameOver;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;

public final class Respawn extends Module {
   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState().equals(EventState.PRE) && this.minecraft.currentScreen instanceof GuiGameOver) {
         this.minecraft.thePlayer.respawnPlayer();
      }
   }

   public Respawn(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
   }
}
