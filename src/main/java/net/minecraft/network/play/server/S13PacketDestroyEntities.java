package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S13PacketDestroyEntities implements Packet<INetHandlerPlayClient> {
   private int[] entityIDs;

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityIDs = new int[packetBuffer.readVarIntFromBuffer()];

      for (int i = 0; i < this.entityIDs.length; i++) {
         this.entityIDs[i] = packetBuffer.readVarIntFromBuffer();
      }
   }

   public int[] getEntityIDs() {
      return this.entityIDs;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityIDs.length);

      for (int n : this.entityIDs) {
         packetBuffer.computePacketBuffer(n);
      }
   }

   public S13PacketDestroyEntities() {
   }

   public S13PacketDestroyEntities(int... entityIDs) {
      this.entityIDs = entityIDs;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleDestroyEntities(this);
   }
}
