package cc.novoline.misc;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class PacketImpl2 implements Packet<INetHandlerPlayClient> {
   private double doubleValue;
   private double doubleValue2;
   private float floatValue;
   private float floatValue2;
   private double doubleValue3;

   public float getAmount3() {
      return this.floatValue2;
   }

   public double getAmount4() {
      return this.doubleValue3;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.doubleValue2 = packetBuffer.readDouble();
      this.doubleValue = packetBuffer.readDouble();
      this.doubleValue3 = packetBuffer.readDouble();
      this.floatValue2 = packetBuffer.readFloat();
      this.floatValue = packetBuffer.readFloat();
   }

   public double getAmount() {
      return this.doubleValue2;
   }

   public PacketImpl2() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.setPacketImpl2(this);
   }

   public double getAmount5() {
      return this.doubleValue;
   }

   public float getAmount2() {
      return this.floatValue;
   }

   public PacketImpl2(Entity entity) {
      this.doubleValue2 = entity.posX;
      this.doubleValue = entity.posY;
      this.doubleValue3 = entity.posZ;
      this.floatValue2 = entity.rotationYaw;
      this.floatValue = entity.rotationPitch;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeDouble(this.doubleValue2);
      packetBuffer.writeDouble(this.doubleValue);
      packetBuffer.writeDouble(this.doubleValue3);
      packetBuffer.writeFloat(this.floatValue2);
      packetBuffer.writeFloat(this.floatValue);
   }
}
