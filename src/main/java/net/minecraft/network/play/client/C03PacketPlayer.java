package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C03PacketPlayer implements Packet<INetHandlerPlayServer> {
   public double y;
   public double x;
   public boolean moving;
   public boolean onGround;
   public boolean rotating;
   public float yaw;
   public float pitch;
   public double z;

   public boolean isOnGround() {
      return this.onGround;
   }

   public void handleAmount(float f, float f2) {
      this.yaw = f;
      this.pitch = f2;
   }

   public void setYaw(float f) {
      this.yaw = f;
   }

   public float getYaw() {
      return this.yaw;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.onGround = packetBuffer.readUnsignedByte() != 0;
   }

   public boolean getRotating() {
      return this.rotating;
   }

   public boolean isMoving() {
      return this.moving;
   }

   public double getPositionZ() {
      return this.z;
   }

   public void setPitch(float f) {
      this.pitch = f;
   }

   public void setMoving(boolean flag) {
      this.moving = flag;
   }

   public double getPositionY() {
      return this.y;
   }

   public C03PacketPlayer() {
   }

   public void setOnGround(boolean flag) {
      this.onGround = flag;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processPlayer(this);
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.onGround ? 1 : 0);
   }

   public void setX(double d) {
      this.x = d;
   }

   public void setZ(double d) {
      this.z = d;
   }

   public C03PacketPlayer(boolean onGround) {
      this.onGround = onGround;
   }

   public void setY(double d) {
      this.y = d;
   }

   public double getPositionX() {
      return this.x;
   }

   public float getPitch() {
      return this.pitch;
   }

   public void setAmountArray(float[] fArray) {
      this.yaw = fArray[0];
      this.pitch = fArray[1];
   }

   public void setRotating(boolean flag) {
      this.rotating = flag;
   }

   public static class C04PacketPlayerPosition extends C03PacketPlayer {
      @Override
      public void writePacketData(PacketBuffer packetBuffer) throws IOException {
         packetBuffer.writeDouble(this.x);
         packetBuffer.writeDouble(this.y);
         packetBuffer.writeDouble(this.z);
         super.writePacketData(packetBuffer);
      }

      public C04PacketPlayerPosition(double x, double y, double z, boolean onGround) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.onGround = onGround;
         this.moving = true;
      }

      public C04PacketPlayerPosition() {
         this.moving = true;
      }

      @Override
      public void readPacketData(PacketBuffer packetBuffer) throws IOException {
         this.x = packetBuffer.readDouble();
         this.y = packetBuffer.readDouble();
         this.z = packetBuffer.readDouble();
         super.readPacketData(packetBuffer);
      }
   }

   public static class C05PacketPlayerLook extends C03PacketPlayer {
      @Override
      public void readPacketData(PacketBuffer packetBuffer) throws IOException {
         this.yaw = packetBuffer.readFloat();
         this.pitch = packetBuffer.readFloat();
         super.readPacketData(packetBuffer);
      }

      @Override
      public void writePacketData(PacketBuffer packetBuffer) throws IOException {
         packetBuffer.writeFloat(this.yaw);
         packetBuffer.writeFloat(this.pitch);
         super.writePacketData(packetBuffer);
      }

      public C05PacketPlayerLook(float yaw, float pitch, boolean onGround) {
         this.yaw = yaw;
         this.pitch = pitch;
         this.onGround = onGround;
         this.rotating = true;
      }

      public C05PacketPlayerLook() {
         this.rotating = true;
      }
   }

   public static class C06PacketPlayerPosLook extends C03PacketPlayer {
      public C06PacketPlayerPosLook(double x, double y, double z, float yaw, float pitch, boolean onGround) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.yaw = yaw;
         this.pitch = pitch;
         this.onGround = onGround;
         this.rotating = true;
         this.moving = true;
      }

      @Override
      public void writePacketData(PacketBuffer packetBuffer) throws IOException {
         packetBuffer.writeDouble(this.x);
         packetBuffer.writeDouble(this.y);
         packetBuffer.writeDouble(this.z);
         packetBuffer.writeFloat(this.yaw);
         packetBuffer.writeFloat(this.pitch);
         super.writePacketData(packetBuffer);
      }

      public C06PacketPlayerPosLook() {
         this.moving = true;
         this.rotating = true;
      }

      @Override
      public void readPacketData(PacketBuffer packetBuffer) throws IOException {
         this.x = packetBuffer.readDouble();
         this.y = packetBuffer.readDouble();
         this.z = packetBuffer.readDouble();
         this.yaw = packetBuffer.readFloat();
         this.pitch = packetBuffer.readFloat();
         super.readPacketData(packetBuffer);
      }
   }
}
