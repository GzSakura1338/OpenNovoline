package cc.novoline.misc;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class PacketImpl implements Packet<INetHandlerPlayServer> {
   private float floatValue;
   private float floatValue2;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;

   public PacketImpl(double doubleValue, double doubleValue2, double doubleValue3, float floatValue, float floatValue2) {
      this.doubleValue = doubleValue;
      this.doubleValue2 = doubleValue2;
      this.doubleValue3 = doubleValue3;
      this.floatValue = floatValue;
      this.floatValue2 = floatValue2;
   }

   public double getAmount3() {
      return this.doubleValue3;
   }

   public float getAmount2() {
      return this.floatValue2;
   }

   public PacketImpl() {
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.doubleValue = packetBuffer.readDouble();
      this.doubleValue2 = packetBuffer.readDouble();
      this.doubleValue3 = packetBuffer.readDouble();
      this.floatValue = packetBuffer.readFloat();
      this.floatValue2 = packetBuffer.readFloat();
   }

   public PacketImpl(Entity entity, double doubleValue, double doubleValue2, double doubleValue3) {
      this.doubleValue = doubleValue;
      this.doubleValue2 = doubleValue2;
      this.doubleValue3 = doubleValue3;
      this.floatValue = entity.rotationYaw;
      this.floatValue2 = entity.rotationPitch;
   }

   public PacketImpl(Entity entity, float floatValue, float floatValue2) {
      this.doubleValue = entity.posX;
      this.doubleValue2 = entity.posY;
      this.doubleValue3 = entity.posZ;
      this.floatValue = floatValue;
      this.floatValue2 = floatValue2;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeDouble(this.doubleValue);
      packetBuffer.writeDouble(this.doubleValue2);
      packetBuffer.writeDouble(this.doubleValue3);
      packetBuffer.writeFloat(this.floatValue);
      packetBuffer.writeFloat(this.floatValue2);
   }

   public PacketImpl(Entity entity) {
      this.doubleValue = entity.posX;
      this.doubleValue2 = entity.posY;
      this.doubleValue3 = entity.posZ;
      this.floatValue = entity.rotationYaw;
      this.floatValue2 = entity.rotationPitch;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.handleAnimation(this);
   }

   public double getAmount5() {
      return this.doubleValue;
   }

   public float getAmount() {
      return this.floatValue;
   }

   public double getAmount4() {
      return this.doubleValue2;
   }
}
