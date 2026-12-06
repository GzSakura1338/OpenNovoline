package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.IChatComponent;

public class S40PacketDisconnect implements Packet<INetHandlerPlayClient> {
   private IChatComponent reason;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleDisconnect(this);
   }

   public IChatComponent getReason() {
      return this.reason;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.reason);
   }

   public S40PacketDisconnect(IChatComponent reason) {
      this.reason = reason;
   }

   public S40PacketDisconnect() {
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.reason = packetBuffer.readChatComponent();
   }
}
