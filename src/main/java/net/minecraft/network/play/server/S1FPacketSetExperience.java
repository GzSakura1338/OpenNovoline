package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S1FPacketSetExperience implements Packet<INetHandlerPlayClient> {
   private int level;
   private int totalExperience;
   private float experienceProgress;

   public float getExperienceProgress() {
      return this.experienceProgress;
   }

   public S1FPacketSetExperience(float experienceProgress, int totalExperience, int level) {
      this.experienceProgress = experienceProgress;
      this.totalExperience = totalExperience;
      this.level = level;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.experienceProgress = packetBuffer.readFloat();
      this.level = packetBuffer.readVarIntFromBuffer();
      this.totalExperience = packetBuffer.readVarIntFromBuffer();
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeFloat(this.experienceProgress);
      packetBuffer.computePacketBuffer(this.level);
      packetBuffer.computePacketBuffer(this.totalExperience);
   }

   public S1FPacketSetExperience() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleSetExperience(this);
   }

   public int getTotalExperience() {
      return this.totalExperience;
   }

   public int getLevel() {
      return this.level;
   }
}
