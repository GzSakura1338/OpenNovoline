package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S0BPacketAnimation implements Packet<INetHandlerPlayClient> {
   private int entityId;
   private int type;

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.writeByte(this.type);
   }

   public S0BPacketAnimation(Entity entity, int type) {
      this.entityId = entity.getEntityId();
      this.type = type;
   }

   public int getEntityID() {
      return this.entityId;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.type = packetBuffer.readUnsignedByte();
   }

   public int getAnimationType() {
      return this.type;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleAnimation(this);
   }

   public S0BPacketAnimation() {
   }
}
