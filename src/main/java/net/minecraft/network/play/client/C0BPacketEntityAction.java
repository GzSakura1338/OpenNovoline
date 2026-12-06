package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C0BPacketEntityAction implements Packet<INetHandlerPlayServer> {
   private C0BPacketEntityAction.Action action;
   private int auxData;
   private int entityID;

   public C0BPacketEntityAction(Entity entity, C0BPacketEntityAction.Action action, int auxData) {
      this.entityID = entity.getEntityId();
      this.action = action;
      this.auxData = auxData;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processEntityAction(this);
   }

   public C0BPacketEntityAction(Entity entity, C0BPacketEntityAction.Action action) {
      this(entity, action, 0);
   }

   public C0BPacketEntityAction() {
   }

   public int getAuxData() {
      return this.auxData;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityID = packetBuffer.readVarIntFromBuffer();
      this.action = packetBuffer.readEnumValue(C0BPacketEntityAction.Action.class);
      this.auxData = packetBuffer.readVarIntFromBuffer();
   }

   public C0BPacketEntityAction.Action getAction() {
      return this.action;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityID);
      packetBuffer.computePacketBuffer(this.action);
      packetBuffer.computePacketBuffer(this.auxData);
   }

   public static enum Action {
      START_SNEAKING,
      STOP_SNEAKING,
      STOP_SLEEPING,
      START_SPRINTING,
      STOP_SPRINTING,
      RIDING_JUMP,
      OPEN_INVENTORY;
   }
}
