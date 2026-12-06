package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S48PacketResourcePackSend implements Packet<INetHandlerPlayClient> {
   private String hash;
   private String url;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleResourcePack(this);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.url = packetBuffer.readStringFromBuffer(32767);
      this.hash = packetBuffer.readStringFromBuffer(40);
   }

   public String getHash() {
      return this.hash;
   }

   public S48PacketResourcePackSend() {
   }

   public String getURL() {
      return this.url;
   }

   public S48PacketResourcePackSend(String url, String string) {
      this.url = url;
      this.hash = string;
      if (string.length() > 40) {
         throw new IllegalArgumentException("Hash is too long (max 40, was " + string.length() + ")");
      }
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.url);
      packetBuffer.writeString(this.hash);
   }
}
