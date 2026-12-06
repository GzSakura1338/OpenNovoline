package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S2CPacketSpawnGlobalEntity implements Packet<INetHandlerPlayClient> {
   private int z;
   private int entityId;
   private int type;
   private int x;
   private int y;

   public int getEntityId() {
      return this.entityId;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.writeByte(this.type);
      packetBuffer.writeInt(this.x);
      packetBuffer.writeInt(this.y);
      packetBuffer.writeInt(this.z);
   }

   public S2CPacketSpawnGlobalEntity() {
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public int getType() {
      return this.type;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.type = packetBuffer.readByte();
      this.x = packetBuffer.readInt();
      this.y = packetBuffer.readInt();
      this.z = packetBuffer.readInt();
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleSpawnGlobalEntity(this);
   }

   public int getX() {
      return this.x;
   }

   public int getEntityId2() {
      return this.entityId;
   }

   public S2CPacketSpawnGlobalEntity(Entity entity) {
      this.entityId = entity.getEntityId();
      this.x = MathHelper.floor_double(entity.posX * 32.0);
      this.y = MathHelper.floor_double(entity.posY * 32.0);
      this.z = MathHelper.floor_double(entity.posZ * 32.0);
      if (entity instanceof EntityLightningBolt) {
         this.type = 1;
      }
   }
}
