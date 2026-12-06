package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C0FPacketConfirmTransaction implements Packet<INetHandlerPlayServer> {
   private int windowId;
   private boolean accepted;
   private short uid;

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.windowId);
      packetBuffer.writeShort(this.uid);
      packetBuffer.writeByte(this.accepted ? 1 : 0);
   }

   public boolean isAccepted() {
      return this.accepted;
   }

   public C0FPacketConfirmTransaction(int windowId, short uid, boolean accepted) {
      this.windowId = windowId;
      this.uid = uid;
      this.accepted = accepted;
   }

   public short getUid() {
      return this.uid;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processConfirmTransaction(this);
   }

   public C0FPacketConfirmTransaction() {
   }

   public void setAccepted(boolean flag) {
      this.accepted = flag;
   }

   public void setUid(short s) {
      this.uid = s;
   }

   public int getWindowId() {
      return this.windowId;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.windowId = packetBuffer.readByte();
      this.uid = packetBuffer.readShort();
      this.accepted = packetBuffer.readByte() != 0;
   }

   public void setWindowId(int n) {
      this.windowId = n;
   }
}
