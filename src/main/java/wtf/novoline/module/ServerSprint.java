package wtf.novoline.module;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import org.jetbrains.annotations.NotNull;

public class ServerSprint extends Module {
   private boolean flag;
   private int intValue;

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE && this.minecraft.thePlayer.offGroundTicks == 16) {
         motionUpdateEvent.setOnGround(true);
      }
   }

   public ServerSprint(@NotNull ModuleManager moduleManager, @NotNull ModuleCategory moduleCategory, @NotNull String displayName) {
      super(moduleManager, moduleCategory, displayName);
   }

   @Override
   public void onDisable() {
      this.sendPacketSilently(new C0BPacketEntityAction(this.minecraft.thePlayer, C0BPacketEntityAction.Action.STOP_SPRINTING));
   }

   @Override
   public void onEnable() {
      this.intValue = 0;
      this.flag = false;
      this.sendPacketSilently(new C0BPacketEntityAction(this.minecraft.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING && packetEvent.getPacket() instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity s12PacketEntityVelocity = (S12PacketEntityVelocity)packetEvent.getPacket();
         if (s12PacketEntityVelocity.getEntityID() == this.minecraft.thePlayer.getEntityId()) {
            this.minecraft.thePlayer.velocityTicks = 20;
            this.minecraft.thePlayer.setMotionAlongMoveYaw(6.0);
            this.disableConflicting(this.getClass());
         }
      }
   }
}
