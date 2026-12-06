package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.World;

public class S14PacketEntity implements Packet<INetHandlerPlayClient> {
   public byte posX;
   public byte yaw;
   public byte posZ;
   public byte posY;
   public int entityId;
   public boolean onGround;
   public boolean isRotating;
   public byte pitch;

   public byte getPosY() {
      return this.posY;
   }

   public byte getPosX() {
      return this.posX;
   }

   public byte getYaw() {
      return this.yaw;
   }

   public byte getPosZ() {
      return this.posZ;
   }

   public byte getPitch() {
      return this.pitch;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
   }

   public boolean getOnGround() {
      return this.onGround;
   }

   public S14PacketEntity(int entityId) {
      this.entityId = entityId;
   }

   public S14PacketEntity() {
   }

   public String toString() {
      return "Entity_" + super.toString();
   }

   public void setOnGround(boolean flag) {
      this.onGround = flag;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityMovement(this);
   }

   public boolean hasRotation() {
      return this.isRotating;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
   }

   public Entity getEntity(World world) {
      return world.getEntityByID(this.entityId);
   }

   public static class S15PacketEntityRelMove extends S14PacketEntity {
      @Override
      public void readPacketData(PacketBuffer packetBuffer) throws IOException {
         super.readPacketData(packetBuffer);
         this.posX = packetBuffer.readByte();
         this.posY = packetBuffer.readByte();
         this.posZ = packetBuffer.readByte();
         this.onGround = packetBuffer.readBoolean();
      }

      public S15PacketEntityRelMove() {
      }

      @Override
      public void writePacketData(PacketBuffer packetBuffer) throws IOException {
         super.writePacketData(packetBuffer);
         packetBuffer.writeByte(this.posX);
         packetBuffer.writeByte(this.posY);
         packetBuffer.writeByte(this.posZ);
         packetBuffer.writeBoolean(this.onGround);
      }

      public S15PacketEntityRelMove(int entityId, byte posX, byte posY, byte posZ, boolean onGround) {
         super(entityId);
         this.posX = posX;
         this.posY = posY;
         this.posZ = posZ;
         this.onGround = onGround;
      }
   }

   public static class S16PacketEntityLook extends S14PacketEntity {
      @Override
      public void readPacketData(PacketBuffer packetBuffer) throws IOException {
         super.readPacketData(packetBuffer);
         this.yaw = packetBuffer.readByte();
         this.pitch = packetBuffer.readByte();
         this.onGround = packetBuffer.readBoolean();
      }

      public S16PacketEntityLook(int entityId, byte yaw, byte pitch, boolean onGround) {
         super(entityId);
         this.yaw = yaw;
         this.pitch = pitch;
         this.isRotating = true;
         this.onGround = onGround;
      }

      @Override
      public void writePacketData(PacketBuffer packetBuffer) throws IOException {
         super.writePacketData(packetBuffer);
         packetBuffer.writeByte(this.yaw);
         packetBuffer.writeByte(this.pitch);
         packetBuffer.writeBoolean(this.onGround);
      }

      public S16PacketEntityLook() {
         this.isRotating = true;
      }
   }

   public static class S17PacketEntityLookMove extends S14PacketEntity {
      public S17PacketEntityLookMove() {
         this.isRotating = true;
      }

      public S17PacketEntityLookMove(int entityId, byte posX, byte posY, byte posZ, byte yaw, byte pitch, boolean onGround) {
         super(entityId);
         this.posX = posX;
         this.posY = posY;
         this.posZ = posZ;
         this.yaw = yaw;
         this.pitch = pitch;
         this.onGround = onGround;
         this.isRotating = true;
      }

      @Override
      public void writePacketData(PacketBuffer packetBuffer) throws IOException {
         super.writePacketData(packetBuffer);
         packetBuffer.writeByte(this.posX);
         packetBuffer.writeByte(this.posY);
         packetBuffer.writeByte(this.posZ);
         packetBuffer.writeByte(this.yaw);
         packetBuffer.writeByte(this.pitch);
         packetBuffer.writeBoolean(this.onGround);
      }

      @Override
      public void readPacketData(PacketBuffer packetBuffer) throws IOException {
         super.readPacketData(packetBuffer);
         this.posX = packetBuffer.readByte();
         this.posY = packetBuffer.readByte();
         this.posZ = packetBuffer.readByte();
         this.yaw = packetBuffer.readByte();
         this.pitch = packetBuffer.readByte();
         this.onGround = packetBuffer.readBoolean();
      }
   }
}
