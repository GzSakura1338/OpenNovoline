package net.minecraft.network.play.server;

import net.minecraft.client.entity.EntityPlayerSP;
import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S12PacketEntityVelocity implements Packet<INetHandlerPlayClient> {
   private int entityID;
   private int motionX;
   private int motionY;
   private int originX;

   public int getMotionY() {
      return this.originX;
   }

   public S12PacketEntityVelocity(Entity entity) {
      this(entity.getEntityId(), entity.motionX, entity.motionY, entity.motionZ);
   }

   public double getAmount3() {
      return this.originX / 8000.0;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityID = packetBuffer.readVarIntFromBuffer();
      this.motionX = packetBuffer.readShort();
      this.originX = packetBuffer.readShort();
      this.motionY = packetBuffer.readShort();
   }

   public int getMotionX() {
      return this.motionX;
   }

   public S12PacketEntityVelocity(int entityID, double d, double d2, double d3) {
      this.entityID = entityID;
      double d4 = 3.9;
      if (d < -d4) {
         d = -d4;
      }

      if (d2 < -d4) {
         d2 = -d4;
      }

      if (d3 < -d4) {
         d3 = -d4;
      }

      if (d > d4) {
         d = d4;
      }

      if (d2 > d4) {
         d2 = d4;
      }

      if (d3 > d4) {
         d3 = d4;
      }

      this.motionX = (int)(d * 8000.0);
      this.originX = (int)(d2 * 8000.0);
      this.motionY = (int)(d3 * 8000.0);
   }

   public void setMotionX(int n) {
      this.motionX = n;
   }

   public double getAmount2() {
      return this.motionY / 8000.0;
   }

   public int getEntityID() {
      return this.entityID;
   }

   public S12PacketEntityVelocity() {
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityID);
      packetBuffer.writeShort(this.motionX);
      packetBuffer.writeShort(this.originX);
      packetBuffer.writeShort(this.motionY);
   }

   public void setMotionY(int n) {
      this.motionY = n;
   }

   public int getMotionZ() {
      return this.motionY;
   }

   public void handleEntityPlayerSP(EntityPlayerSP entityPlayerSP, double d, double d2, double d3) {
      entityPlayerSP.motionX = d == 0.0 ? entityPlayerSP.motionX : d;
      entityPlayerSP.motionY = d2 == 0.0 ? entityPlayerSP.motionY : d2;
      entityPlayerSP.motionZ = d3 == 0.0 ? entityPlayerSP.motionZ : d3;
   }

   public double getAmount() {
      return this.motionX / 8000.0;
   }

   public void setOriginX(int n) {
      this.originX = n;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityVelocity(this);
   }
}
