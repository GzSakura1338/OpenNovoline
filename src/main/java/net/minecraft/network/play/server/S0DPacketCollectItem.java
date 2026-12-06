package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S0DPacketCollectItem implements Packet<INetHandlerPlayClient> {
   private int entityId;
   private int collectedItemEntityId;

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.collectedItemEntityId = packetBuffer.readVarIntFromBuffer();
      this.entityId = packetBuffer.readVarIntFromBuffer();
   }

   public int getEntityID() {
      return this.entityId;
   }

   public S0DPacketCollectItem(int collectedItemEntityId, int entityId) {
      this.collectedItemEntityId = collectedItemEntityId;
      this.entityId = entityId;
   }

   public int getCollectedItemEntityID() {
      return this.collectedItemEntityId;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.collectedItemEntityId);
      packetBuffer.computePacketBuffer(this.entityId);
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleCollectItem(this);
   }

   public S0DPacketCollectItem() {
   }
}
