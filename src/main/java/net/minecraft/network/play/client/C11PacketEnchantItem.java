package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C11PacketEnchantItem implements Packet<INetHandlerPlayServer> {
   private int button;
   private int windowId;

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.windowId = packetBuffer.readByte();
      this.button = packetBuffer.readByte();
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processEnchantItem(this);
   }

   public C11PacketEnchantItem(int windowId, int button) {
      this.windowId = windowId;
      this.button = button;
   }

   public int getWindowId() {
      return this.windowId;
   }

   public int getButton() {
      return this.button;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.windowId);
      packetBuffer.writeByte(this.button);
   }

   public C11PacketEnchantItem() {
   }
}
