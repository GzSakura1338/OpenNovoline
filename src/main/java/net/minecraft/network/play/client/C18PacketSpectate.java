package net.minecraft.network.play.client;

import java.io.IOException;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.world.WorldServer;

public class C18PacketSpectate implements Packet<INetHandlerPlayServer> {
   private UUID id;

   public C18PacketSpectate(UUID id) {
      this.id = id;
   }

   public Entity getEntity(WorldServer worldServer) {
      return worldServer.getEntityFromUuid(this.id);
   }

   public UUID getId() {
      return this.id;
   }

   public void setId(UUID uuid) {
      this.id = uuid;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.id = packetBuffer.readUuid();
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.id);
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.handleSpectate(this);
   }

   public C18PacketSpectate() {
   }
}
