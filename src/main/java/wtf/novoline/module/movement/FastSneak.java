package wtf.novoline.module.movement;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.EventState;
import wtf.novoline.module.Modules;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.player.Scaffold;

public class FastSneak extends Module {
   public FastSneak(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      Scaffold module = Modules.SCAFFOLD.getModule();
      if (this.minecraft.thePlayer.getMovementInput().isEnabled2() && this.minecraft.thePlayer.isMoving() && !module.isEnabled()) {
         if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
            this.sendPacketSilently(new C0BPacketEntityAction(this.minecraft.thePlayer, C0BPacketEntityAction.Action.STOP_SNEAKING));
         } else {
            this.sendPacketSilently(new C0BPacketEntityAction(this.minecraft.thePlayer, C0BPacketEntityAction.Action.START_SNEAKING));
         }
      }
   }
}
