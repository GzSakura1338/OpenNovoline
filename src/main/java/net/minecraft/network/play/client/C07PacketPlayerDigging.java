package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class C07PacketPlayerDigging implements Packet<INetHandlerPlayServer> {
   private C07PacketPlayerDigging.Action status;
   private EnumFacing facing;
   private BlockPos position;

   public C07PacketPlayerDigging.Action getStatus() {
      return this.status;
   }

   public BlockPos getPosition() {
      return this.position;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processPlayerDigging(this);
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.status);
      packetBuffer.computePacketBuffer(this.position);
      packetBuffer.writeByte(this.facing.getIndex());
   }

   public EnumFacing getFacing() {
      return this.facing;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.status = packetBuffer.readEnumValue(C07PacketPlayerDigging.Action.class);
      this.position = packetBuffer.readBlockPos();
      this.facing = EnumFacing.getFront(packetBuffer.readUnsignedByte());
   }

   public C07PacketPlayerDigging(C07PacketPlayerDigging.Action status, BlockPos position, EnumFacing facing) {
      this.status = status;
      this.position = position;
      this.facing = facing;
   }

   public C07PacketPlayerDigging(C07PacketPlayerDigging.Action status) {
      this.status = status;
      this.position = BlockPos.ORIGIN;
      this.facing = EnumFacing.DOWN;
   }

   public C07PacketPlayerDigging() {
   }

   public static enum Action {
      START_DESTROY_BLOCK,
      ABORT_DESTROY_BLOCK,
      STOP_DESTROY_BLOCK,
      DROP_ALL_ITEMS,
      DROP_ITEM,
      RELEASE_USE_ITEM;
   }
}
