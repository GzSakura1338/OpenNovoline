package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.potion.PotionEffect;

public class S1DPacketEntityEffect implements Packet<INetHandlerPlayClient> {
   private PotionEffect potionEffect;
   private byte effectId;
   private byte hideParticles;
   private int entityId;
   private byte amplifier;
   private int duration;

   public byte getEffectId() {
      return this.effectId;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public void setAmplifier(byte b) {
      this.amplifier = b;
   }

   public S1DPacketEntityEffect() {
   }

   public byte getAmplifier() {
      return this.amplifier;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.effectId = packetBuffer.readByte();
      this.amplifier = packetBuffer.readByte();
      this.duration = packetBuffer.readVarIntFromBuffer();
      this.hideParticles = packetBuffer.readByte();
   }

   public S1DPacketEntityEffect(int entityId, PotionEffect potionEffect) {
      this.potionEffect = potionEffect;
      this.entityId = entityId;
      this.effectId = (byte)(potionEffect.getPotionID() & 0xFF);
      this.amplifier = (byte)(potionEffect.getAmplifier() & 0xFF);
      this.duration = Math.min(potionEffect.getDuration(), 32767);
      this.hideParticles = (byte)(potionEffect.getIsShowParticles() ? 1 : 0);
   }

   public boolean isBadEffect() {
      return this.duration == 32767;
   }

   public boolean isHideParticles() {
      return this.hideParticles != 0;
   }

   public void setHideParticles(byte b) {
      this.hideParticles = b;
   }

   public int getDuration() {
      return this.duration;
   }

   public PotionEffect getPotionEffect() {
      return this.potionEffect;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleEntityEffect(this);
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.writeByte(this.effectId);
      packetBuffer.writeByte(this.amplifier);
      packetBuffer.computePacketBuffer(this.duration);
      packetBuffer.writeByte(this.hideParticles);
   }

   public void setEntityId(int n) {
      this.entityId = n;
   }

   public void setPotionEffect(PotionEffect potionEffect) {
      this.potionEffect = potionEffect;
   }

   public void setEffectId(byte b) {
      this.effectId = b;
   }

   public void setDuration(int n) {
      this.duration = n;
   }
}
