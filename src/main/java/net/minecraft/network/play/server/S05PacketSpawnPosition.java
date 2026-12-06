package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;

public class S05PacketSpawnPosition implements Packet<INetHandlerPlayClient> {
   private BlockPos spawnBlockPos;

   public S05PacketSpawnPosition() {
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.spawnBlockPos);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.spawnBlockPos = packetBuffer.readBlockPos();
   }

   public BlockPos getSpawnPos() {
      return this.spawnBlockPos;
   }

   public S05PacketSpawnPosition(BlockPos spawnBlockPos) {
      this.spawnBlockPos = spawnBlockPos;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleSpawnPosition(this);
   }
}
