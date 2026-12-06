package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.IChatComponent;

public class S02PacketChat implements Packet<INetHandlerPlayClient> {
   private byte type;
   private IChatComponent chatComponent;

   public void setChatComponent(IChatComponent iChatComponent) {
      this.chatComponent = iChatComponent;
   }

   public S02PacketChat() {
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.chatComponent);
      packetBuffer.writeByte(this.type);
   }

   public IChatComponent getChatComponent() {
      return this.chatComponent;
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleChat(this);
   }

   public S02PacketChat(IChatComponent chatComponent, byte type) {
      this.chatComponent = chatComponent;
      this.type = type;
   }

   public S02PacketChat(IChatComponent chatComponent) {
      this(chatComponent, (byte)1);
   }

   public boolean isChat() {
      return this.type == 1 || this.type == 2;
   }

   public byte getType() {
      return this.type;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.chatComponent = packetBuffer.readChatComponent();
      this.type = packetBuffer.readByte();
   }
}
