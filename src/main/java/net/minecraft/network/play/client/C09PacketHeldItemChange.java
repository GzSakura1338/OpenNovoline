package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C09PacketHeldItemChange implements Packet<INetHandlerPlayServer> {
   private int slotId;

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeShort(this.slotId);
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processHeldItemChange(this);
   }

   public void setSlotId(int n) {
      this.slotId = n;
   }

   public int getSlotId() {
      return this.slotId;
   }

   public C09PacketHeldItemChange() {
   }

   public C09PacketHeldItemChange(int slotId) {
      this.slotId = slotId;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.slotId = packetBuffer.readShort();
   }
}
