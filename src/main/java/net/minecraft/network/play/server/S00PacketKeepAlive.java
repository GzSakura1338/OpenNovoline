package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S00PacketKeepAlive implements Packet<INetHandlerPlayClient> {
   private int id;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleKeepAlive(this);
   }

   public S00PacketKeepAlive() {
   }

   public void setId(int n) {
      this.id = n;
   }

   public int getId() {
      return this.id;
   }

   public S00PacketKeepAlive(int id) {
      this.id = id;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.id);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.id = packetBuffer.readVarIntFromBuffer();
   }
}
