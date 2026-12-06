package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C15PacketClientSettings implements Packet<INetHandlerPlayServer> {
   private String lang;
   private int view;
   private int modelPartFlags;
   private boolean enableColors;
   private EntityPlayer.EnumChatVisibility chatVisibility;

   public EntityPlayer.EnumChatVisibility getChatVisibility() {
      return this.chatVisibility;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.lang = packetBuffer.readStringFromBuffer(7);
      this.view = packetBuffer.readByte();
      this.chatVisibility = EntityPlayer.EnumChatVisibility.getEnumChatVisibility(packetBuffer.readByte());
      this.enableColors = packetBuffer.readBoolean();
      this.modelPartFlags = packetBuffer.readUnsignedByte();
   }

   public int getView() {
      return this.view;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.lang);
      packetBuffer.writeByte(this.view);
      packetBuffer.writeByte(this.chatVisibility.getChatVisibility());
      packetBuffer.writeBoolean(this.enableColors);
      packetBuffer.writeByte(this.modelPartFlags);
   }

   public C15PacketClientSettings(String lang, int view, EntityPlayer.EnumChatVisibility chatVisibility, boolean enableColors, int modelPartFlags) {
      this.lang = lang;
      this.view = view;
      this.chatVisibility = chatVisibility;
      this.enableColors = enableColors;
      this.modelPartFlags = modelPartFlags;
   }

   public String getLang() {
      return this.lang;
   }

   public void processPacket(INetHandlerPlayServer iNetHandlerPlayServer) {
      iNetHandlerPlayServer.processClientSettings(this);
   }

   public C15PacketClientSettings() {
   }

   public boolean isColorsEnabled() {
      return this.enableColors;
   }

   public int getModelPartFlags() {
      return this.modelPartFlags;
   }
}
