package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class S33PacketUpdateSign implements Packet<INetHandlerPlayClient> {
   private World world;
   private IChatComponent[] lines;
   private BlockPos blockPos;

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.blockPos);

      for (int i = 0; i < 4; i++) {
         packetBuffer.computePacketBuffer(this.lines[i]);
      }
   }

   public BlockPos getPos() {
      return this.blockPos;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.blockPos = packetBuffer.readBlockPos();
      this.lines = new IChatComponent[4];

      for (int i = 0; i < 4; i++) {
         this.lines[i] = packetBuffer.readChatComponent();
      }
   }

   public S33PacketUpdateSign() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleUpdateSign(this);
   }

   public S33PacketUpdateSign(World world, BlockPos blockPos, IChatComponent[] iChatComponentArray) {
      this.world = world;
      this.blockPos = blockPos;
      this.lines = new IChatComponent[]{iChatComponentArray[0], iChatComponentArray[1], iChatComponentArray[2], iChatComponentArray[3]};
   }

   public IChatComponent[] getLines() {
      return this.lines;
   }
}
