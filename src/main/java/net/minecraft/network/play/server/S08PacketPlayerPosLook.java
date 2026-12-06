package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S08PacketPlayerPosLook implements Packet<INetHandlerPlayClient> {
   private double z;
   private double x;
   private float pitch;
   private float yaw;
   private double y;
   public Set<S08PacketPlayerPosLook.EnumFlags> flags;

   public float getPitch() {
      return this.pitch;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handlePlayerPosLook(this);
   }

   public void setYaw(float f) {
      this.yaw = f;
   }

   public Set<S08PacketPlayerPosLook.EnumFlags> getFlags() {
      return this.flags;
   }

   public void setZ(double d) {
      this.z = d;
   }

   public void setX(double d) {
      this.x = d;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.x = packetBuffer.readDouble();
      this.y = packetBuffer.readDouble();
      this.z = packetBuffer.readDouble();
      this.yaw = packetBuffer.readFloat();
      this.pitch = packetBuffer.readFloat();
      this.flags = S08PacketPlayerPosLook.EnumFlags.fromByte(packetBuffer.readUnsignedByte());
   }

   public S08PacketPlayerPosLook() {
   }

   public double getY() {
      return this.y;
   }

   public void setY(double d) {
      this.y = d;
   }

   public double getZ() {
      return this.z;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeDouble(this.x);
      packetBuffer.writeDouble(this.y);
      packetBuffer.writeDouble(this.z);
      packetBuffer.writeFloat(this.yaw);
      packetBuffer.writeFloat(this.pitch);
      packetBuffer.writeByte(S08PacketPlayerPosLook.EnumFlags.toByte(this.flags));
   }

   public float getYaw() {
      return this.yaw;
   }

   public S08PacketPlayerPosLook(double x, double y, double z, float yaw, float pitch, Set<S08PacketPlayerPosLook.EnumFlags> flags) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.yaw = yaw;
      this.pitch = pitch;
      this.flags = flags;
   }

   public void setPitch(float f) {
      this.pitch = f;
   }

   public double getX() {
      return this.x;
   }

   public static enum EnumFlags {
      X(0),
      Y(1),
      Z(2),
      Y_ROT(3),
      X_ROT(4);

      private int bit;

      private int getBit() {
         return 1 << this.bit;
      }

      public static int toByte(Set<S08PacketPlayerPosLook.EnumFlags> set) {
         int n = 0;

         for (S08PacketPlayerPosLook.EnumFlags enumFlags : set) {
            n |= enumFlags.getBit();
         }

         return n;
      }

      private boolean isSet(int n) {
         return (n & this.getBit()) == this.getBit();
      }

      private EnumFlags(int bit) {
         this.bit = bit;
      }

      public static Set<S08PacketPlayerPosLook.EnumFlags> fromByte(int n) {
         EnumSet enumSet = EnumSet.noneOf(S08PacketPlayerPosLook.EnumFlags.class);

         for (S08PacketPlayerPosLook.EnumFlags enumFlags : values()) {
            if (enumFlags.isSet(n)) {
               enumSet.add(enumFlags);
            }
         }

         return enumSet;
      }
   }
}
