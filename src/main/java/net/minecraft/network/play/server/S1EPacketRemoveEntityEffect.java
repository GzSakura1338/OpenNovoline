package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.potion.PotionEffect;

public class S1EPacketRemoveEntityEffect implements Packet<INetHandlerPlayClient> {
   private int entityId;
   private int effectId;

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.effectId = packetBuffer.readUnsignedByte();
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleRemoveEntityEffect(this);
   }

   public int getEffectId() {
      return this.effectId;
   }

   public int getEntityId() {
      return this.entityId;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.writeByte(this.effectId);
   }

   public S1EPacketRemoveEntityEffect(int entityId, PotionEffect potionEffect) {
      this.entityId = entityId;
      this.effectId = potionEffect.getPotionID();
   }

   public S1EPacketRemoveEntityEffect() {
   }
}
