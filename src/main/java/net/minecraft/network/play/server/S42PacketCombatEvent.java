package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.CombatTracker;

public class S42PacketCombatEvent implements Packet<INetHandlerPlayClient> {
   public int killerId;
   public S42PacketCombatEvent.Event eventType;
   public String deathMessage;
   public int duration;
   public int entityId;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleCombatEvent(this);
   }

   public int getEntityId() {
      return this.entityId;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.eventType = packetBuffer.readEnumValue(S42PacketCombatEvent.Event.class);
      if (this.eventType == S42PacketCombatEvent.Event.END_COMBAT) {
         this.duration = packetBuffer.readVarIntFromBuffer();
         this.killerId = packetBuffer.readInt();
      } else if (this.eventType == S42PacketCombatEvent.Event.ENTITY_DIED) {
         this.entityId = packetBuffer.readVarIntFromBuffer();
         this.killerId = packetBuffer.readInt();
         this.deathMessage = packetBuffer.readStringFromBuffer(32767);
      }
   }

   public int getKillerId() {
      return this.killerId;
   }

   public S42PacketCombatEvent(CombatTracker combatTracker, S42PacketCombatEvent.Event event) {
      this.eventType = event;
      EntityLivingBase attacker = combatTracker.getAttacker();
      switch (event) {
         case END_COMBAT:
            this.duration = combatTracker.getCombatDuration();
            this.killerId = attacker == null ? -1 : attacker.getEntityId();
            break;
         case ENTITY_DIED:
            this.entityId = combatTracker.getFighter().getEntityId();
            this.killerId = attacker == null ? -1 : attacker.getEntityId();
            this.deathMessage = combatTracker.getDeathMessage().getUnformattedText();
      }
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.eventType);
      if (this.eventType == S42PacketCombatEvent.Event.END_COMBAT) {
         packetBuffer.computePacketBuffer(this.duration);
         packetBuffer.writeInt(this.killerId);
      } else if (this.eventType == S42PacketCombatEvent.Event.ENTITY_DIED) {
         packetBuffer.computePacketBuffer(this.entityId);
         packetBuffer.writeInt(this.killerId);
         packetBuffer.writeString(this.deathMessage);
      }
   }

   public S42PacketCombatEvent() {
   }

   public static enum Event {
      ENTER_COMBAT,
      END_COMBAT,
      ENTITY_DIED;
   }
}
