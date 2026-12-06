package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S3APacketTabComplete implements Packet<INetHandlerPlayClient> {
   private String[] matches;

   public String[] getMatches() {
      return this.matches;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleTabComplete(this);
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.matches.length);

      for (String string : this.matches) {
         packetBuffer.writeString(string);
      }
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.matches = new String[packetBuffer.readVarIntFromBuffer()];

      for (int i = 0; i < this.matches.length; i++) {
         this.matches[i] = packetBuffer.readStringFromBuffer(32767);
      }
   }

   public S3APacketTabComplete(String[] matches) {
      this.matches = matches;
   }

   public S3APacketTabComplete() {
   }
}
