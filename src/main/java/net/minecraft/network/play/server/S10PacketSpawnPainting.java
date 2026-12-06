package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class S10PacketSpawnPainting implements Packet<INetHandlerPlayClient> {
   private EnumFacing facing;
   private int entityID;
   private String title;
   private BlockPos position;

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.entityID);
      packetBuffer.writeString(this.title);
      packetBuffer.computePacketBuffer(this.position);
      packetBuffer.writeByte(this.facing.getHorizontalIndex());
   }

   public S10PacketSpawnPainting() {
   }

   public S10PacketSpawnPainting(EntityPainting entityPainting) {
      this.entityID = entityPainting.getEntityId();
      this.position = entityPainting.getHangingPosition();
      this.facing = entityPainting.facingDirection;
      this.title = entityPainting.art.title;
   }

   public int getEntityID() {
      return this.entityID;
   }

   public String getTitle() {
      return this.title;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleSpawnPainting(this);
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public EnumFacing getFacing() {
      return this.facing;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityID = packetBuffer.readVarIntFromBuffer();
      this.title = packetBuffer.readStringFromBuffer(EntityPainting.EnumArt.field_180001_A);
      this.position = packetBuffer.readBlockPos();
      this.facing = EnumFacing.getHorizontal(packetBuffer.readUnsignedByte());
   }
}
