package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S32PacketConfirmTransaction implements Packet<INetHandlerPlayClient> {
   private short actionNumber;
   private int windowId;
   private boolean accepted;

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.windowId);
      packetBuffer.writeShort(this.actionNumber);
      packetBuffer.writeBoolean(this.accepted);
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleConfirmTransaction(this);
   }

   public boolean isAccepted() {
      return this.accepted;
   }

   public short getActionNumber() {
      return this.actionNumber;
   }

   public void setActionNumber(short s) {
      this.actionNumber = s;
   }

   public S32PacketConfirmTransaction(int windowId, short actionNumber, boolean accepted) {
      this.windowId = windowId;
      this.actionNumber = actionNumber;
      this.accepted = accepted;
   }

   public void setAccepted(boolean flag) {
      this.accepted = flag;
   }

   public void setWindowId(int n) {
      this.windowId = n;
   }

   public S32PacketConfirmTransaction() {
   }

   public int getWindowId() {
      return this.windowId;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.windowId = packetBuffer.readUnsignedByte();
      this.actionNumber = packetBuffer.readShort();
      this.accepted = packetBuffer.readBoolean();
   }
}
