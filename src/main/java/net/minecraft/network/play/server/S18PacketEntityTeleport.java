package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S18PacketEntityTeleport implements Packet<INetHandlerPlayClient> {
   private byte yaw;
   private int entityId;
   private int posZ;
   private byte pitch;
   private int posX;
   private int posY;
   private boolean onGround;

   public int getX() {
      return this.posX;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.posX = packetBuffer.readInt();
      this.posY = packetBuffer.readInt();
      this.posZ = packetBuffer.readInt();
      this.yaw = packetBuffer.readByte();
      this.pitch = packetBuffer.readByte();
      this.onGround = packetBuffer.readBoolean();
   }

   public int getZ() {
      return this.posZ;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public byte getYaw() {
      return this.yaw;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.writeInt(this.posX);
      packetBuffer.writeInt(this.posY);
      packetBuffer.writeInt(this.posZ);
      packetBuffer.writeByte(this.yaw);
      packetBuffer.writeByte(this.pitch);
      packetBuffer.writeBoolean(this.onGround);
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityTeleport(this);
   }

   public S18PacketEntityTeleport(Entity entity) {
      this.entityId = entity.getEntityId();
      this.posX = MathHelper.floor_double(entity.posX * 32.0);
      this.posY = MathHelper.floor_double(entity.posY * 32.0);
      this.posZ = MathHelper.floor_double(entity.posZ * 32.0);
      this.yaw = (byte)(entity.rotationYaw * 256.0F / 360.0F);
      this.pitch = (byte)(entity.rotationPitch * 256.0F / 360.0F);
      this.onGround = entity.onGround;
   }

   public boolean getOnGround() {
      return this.onGround;
   }

   public S18PacketEntityTeleport(int entityId, int posX, int posY, int posZ, byte yaw, byte pitch, boolean onGround) {
      this.entityId = entityId;
      this.posX = posX;
      this.posY = posY;
      this.posZ = posZ;
      this.yaw = yaw;
      this.pitch = pitch;
      this.onGround = onGround;
   }

   public S18PacketEntityTeleport() {
   }

   public int getY() {
      return this.posY;
   }

   public byte getPitch() {
      return this.pitch;
   }
}
