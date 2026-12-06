package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S31PacketWindowProperty implements Packet<INetHandlerPlayClient> {
   private int varValue;
   private int windowId;
   private int varIndex;

   public S31PacketWindowProperty(int windowId, int varIndex, int varValue) {
      this.windowId = windowId;
      this.varIndex = varIndex;
      this.varValue = varValue;
   }

   public int getVarValue() {
      return this.varValue;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.windowId);
      packetBuffer.writeShort(this.varIndex);
      packetBuffer.writeShort(this.varValue);
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleWindowProperty(this);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.windowId = packetBuffer.readUnsignedByte();
      this.varIndex = packetBuffer.readShort();
      this.varValue = packetBuffer.readShort();
   }

   public S31PacketWindowProperty() {
   }

   public int getVarIndex() {
      return this.varIndex;
   }

   public int getWindowId() {
      return this.windowId;
   }
}
