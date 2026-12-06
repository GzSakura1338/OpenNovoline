package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S06PacketUpdateHealth implements Packet<INetHandlerPlayClient> {
   private int foodLevel;
   private float saturationLevel;
   private float health;

   public float getHealth() {
      return this.health;
   }

   public void setSaturationLevel(float f) {
      this.saturationLevel = f;
   }

   public float getSaturationLevel() {
      return this.saturationLevel;
   }

   public S06PacketUpdateHealth() {
   }

   public void setFoodLevel(int n) {
      this.foodLevel = n;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleUpdateHealth(this);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.health = packetBuffer.readFloat();
      this.foodLevel = packetBuffer.readVarIntFromBuffer();
      this.saturationLevel = packetBuffer.readFloat();
   }

   public S06PacketUpdateHealth(float health, int foodLevel, float saturationLevel) {
      this.health = health;
      this.foodLevel = foodLevel;
      this.saturationLevel = saturationLevel;
   }

   public void setHealth(float f) {
      this.health = f;
   }

   public int getFoodLevel() {
      return this.foodLevel;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeFloat(this.health);
      packetBuffer.computePacketBuffer(this.foodLevel);
      packetBuffer.writeFloat(this.saturationLevel);
   }
}
