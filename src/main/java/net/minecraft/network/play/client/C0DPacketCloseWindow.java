package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C0DPacketCloseWindow implements Packet<INetHandlerPlayServer> {
   private int windowId;

   public C0DPacketCloseWindow(int windowId) {
      this.windowId = windowId;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processCloseWindow(this);
   }

   public int getWindowId() {
      return this.windowId;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.windowId);
   }

   public void setWindowId(int n) {
      this.windowId = n;
   }

   public C0DPacketCloseWindow() {
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.windowId = packetBuffer.readByte();
   }
}
