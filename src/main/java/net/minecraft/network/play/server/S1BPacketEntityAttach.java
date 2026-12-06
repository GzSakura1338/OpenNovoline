package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S1BPacketEntityAttach implements Packet<INetHandlerPlayClient> {
   private int leash;
   private int entityId;
   private int vehicleEntityId;

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readInt();
      this.vehicleEntityId = packetBuffer.readInt();
      this.leash = packetBuffer.readUnsignedByte();
   }

   public void setEntityId(int n) {
      this.entityId = n;
   }

   public S1BPacketEntityAttach(int leash, Entity entity, Entity entity2) {
      this.leash = leash;
      this.entityId = entity.getEntityId();
      this.vehicleEntityId = entity2 != null ? entity2.getEntityId() : -1;
   }

   public S1BPacketEntityAttach() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityAttach(this);
   }

   public int getVehicleEntityId() {
      return this.vehicleEntityId;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeInt(this.entityId);
      packetBuffer.writeInt(this.vehicleEntityId);
      packetBuffer.writeByte(this.leash);
   }

   public int getEntityId() {
      return this.entityId;
   }

   public void setLeash(int n) {
      this.leash = n;
   }

   public void setVehicleEntityId(int n) {
      this.vehicleEntityId = n;
   }

   public int getLeash() {
      return this.leash;
   }
}
