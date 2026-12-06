package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.BlockPos;
import org.apache.commons.lang3.StringUtils;

public class C14PacketTabComplete implements Packet<INetHandlerPlayServer> {
   private String message;
   private BlockPos targetBlock;

   public C14PacketTabComplete(String message, BlockPos targetBlock) {
      this.message = message;
      this.targetBlock = targetBlock;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(StringUtils.substring(this.message, 0, 32767));
      boolean flag = this.targetBlock != null;
      packetBuffer.writeBoolean(flag);
      if (flag) {
         packetBuffer.computePacketBuffer(this.targetBlock);
      }
   }

   public C14PacketTabComplete() {
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.message = packetBuffer.readStringFromBuffer(32767);
      boolean flag = packetBuffer.readBoolean();
      if (flag) {
         this.targetBlock = packetBuffer.readBlockPos();
      }
   }

   public String getMessage() {
      return this.message;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processTabComplete(this);
   }

   public C14PacketTabComplete(String message) {
      this(message, null);
   }

   public BlockPos getTargetBlock() {
      return this.targetBlock;
   }
}
