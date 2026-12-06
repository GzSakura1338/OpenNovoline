package net.minecraft.network.play.client;

import wtf.novoline.utils.Vec3d;
import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.world.World;

public class C02PacketUseEntity implements Packet<INetHandlerPlayServer> {
   private int entityId;
   private Vec3d hitVec;
   private C02PacketUseEntity.Action action;

   public Entity getEntityFromWorld(World world) {
      return world.getEntityByID(this.entityId);
   }

   public C02PacketUseEntity() {
   }

   public C02PacketUseEntity(Entity entity, Vec3d hitVec) {
      this(entity, C02PacketUseEntity.Action.INTERACT_AT);
      this.hitVec = hitVec;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readVarIntFromBuffer();
      this.action = packetBuffer.readEnumValue(C02PacketUseEntity.Action.class);
      if (this.action == C02PacketUseEntity.Action.INTERACT_AT) {
         this.hitVec = new Vec3d(packetBuffer.readFloat(), packetBuffer.readFloat(), packetBuffer.readFloat());
      }
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityId);
      packetBuffer.computePacketBuffer(this.action);
      if (this.action == C02PacketUseEntity.Action.INTERACT_AT) {
         packetBuffer.writeFloat((float)this.hitVec.doubleValue);
         packetBuffer.writeFloat((float)this.hitVec.doubleValue3);
         packetBuffer.writeFloat((float)this.hitVec.doubleValue2);
      }
   }

   public C02PacketUseEntity.Action getAction() {
      return this.action;
   }

   public Vec3d getHitVec() {
      return this.hitVec;
   }

   public void setEntityId(int n) {
      this.entityId = n;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processUseEntity(this);
   }

   public C02PacketUseEntity(Entity entity, C02PacketUseEntity.Action action) {
      this.entityId = entity.getEntityId();
      this.action = action;
   }

   public static enum Action {
      INTERACT,
      ATTACK,
      INTERACT_AT;
   }
}
