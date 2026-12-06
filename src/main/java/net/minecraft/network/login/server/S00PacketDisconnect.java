package net.minecraft.network.login.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginClient;
import net.minecraft.util.IChatComponent;

public class S00PacketDisconnect implements Packet<INetHandlerLoginClient> {
   private IChatComponent reason;

   public S00PacketDisconnect() {
   }

   public void processPacket(INetHandlerLoginClient iNetHandlerLoginClient) {
      iNetHandlerLoginClient.handleDisconnect(this);
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.reason);
   }

   public IChatComponent getReason() {
      return this.reason;
   }

   public void setReason(IChatComponent iChatComponent) {
      this.reason = iChatComponent;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.reason = packetBuffer.readChatComponent();
   }

   public S00PacketDisconnect(IChatComponent reason) {
      this.reason = reason;
   }
}
