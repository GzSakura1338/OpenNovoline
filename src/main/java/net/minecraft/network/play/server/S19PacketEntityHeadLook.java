package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.World;

public class S19PacketEntityHeadLook implements Packet<INetHandlerPlayClient> {
   private int entityId;
   private byte yaw;

   public Entity getEntity(World world) {
      return world.getEntityByID(this.entityId);
   }

   public S19PacketEntityHeadLook(Entity entity, byte yaw) {
      this.entityId = entity.getEntityId();
      this.yaw = yaw;
   }

   public byte getYaw() {
      return this.yaw;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.writeByte(this.yaw);
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityHeadLook(this);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.yaw = packetBuffer.readByte();
   }

   public S19PacketEntityHeadLook() {
   }
}
