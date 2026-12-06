package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;

public class C12PacketUpdateSign implements Packet<INetHandlerPlayServer> {
   private BlockPos pos;
   private IChatComponent[] lines;

   public BlockPos getPosition() {
      return this.pos;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.pos = packetBuffer.readBlockPos();
      this.lines = new IChatComponent[4];

      for (int i = 0; i < 4; i++) {
         String string = packetBuffer.readStringFromBuffer(384);
         IChatComponent iChatComponent = IChatComponent.Serializer.jsonToComponent(string);
         this.lines[i] = iChatComponent;
      }
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.pos);

      for (int i = 0; i < 4; i++) {
         IChatComponent iChatComponent = this.lines[i];
         String string = IChatComponent.Serializer.componentToJson(iChatComponent);
         packetBuffer.writeString(string);
      }
   }

   public C12PacketUpdateSign(BlockPos pos, IChatComponent[] iChatComponentArray) {
      this.pos = pos;
      this.lines = new IChatComponent[]{iChatComponentArray[0], iChatComponentArray[1], iChatComponentArray[2], iChatComponentArray[3]};
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processUpdateSign(this);
   }

   public IChatComponent[] getLines() {
      return this.lines;
   }

   public C12PacketUpdateSign() {
   }
}
