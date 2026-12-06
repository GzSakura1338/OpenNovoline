package wtf.novoline.event;

import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;

public class PacketEvent extends CancellableEvent {
   private Packet<?> packet;
   private final PacketDirection packetDirection;

   public void setPacket(Packet<?> packet) {
      this.packet = packet;
   }

   public void sendInsteadSilently(Packet packet) {
      Minecraft.getMinecraft().getNetHandler().addToSendQueueUnregistered(packet);
      this.setCancelled(true);
   }

   public PacketEvent(Packet<?> packet, PacketDirection packetDirection) {
      ScriptPacketEvent scriptPacketEvent = new ScriptPacketEvent(packet, packetDirection);
      int n = 122;
      EventBus.post(scriptPacketEvent);
      if (scriptPacketEvent.isCancelled()) {
         this.setCancelled(true);
      }

      this.packetDirection = scriptPacketEvent.getPacketDirection();
      this.packet = scriptPacketEvent.getPacketWrapper().getPacket();
   }

   public Packet<?> getPacket() {
      return this.packet;
   }

   public void resendSilently() {
      Minecraft.getMinecraft().getNetHandler().addToSendQueueUnregistered(this.packet);
      this.setCancelled(true);
   }

   public PacketDirection getPacketDirection() {
      return this.packetDirection;
   }
}
