package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.IChatComponent;

public class S45PacketTitle implements Packet<INetHandlerPlayClient> {
   private IChatComponent message;
   private int fadeOutTime;
   private S45PacketTitle.Type type;
   private int fadeInTime;
   private int displayTime;

   public S45PacketTitle(S45PacketTitle.Type type, IChatComponent message, int fadeInTime, int displayTime, int fadeOutTime) {
      this.type = type;
      this.message = message;
      this.fadeInTime = fadeInTime;
      this.displayTime = displayTime;
      this.fadeOutTime = fadeOutTime;
   }

   public int getDisplayTime() {
      return this.displayTime;
   }

   public IChatComponent getMessage() {
      return this.message;
   }

   public S45PacketTitle(S45PacketTitle.Type type, IChatComponent message) {
      this(type, message, -1, -1, -1);
   }

   public S45PacketTitle(int fadeInTime, int displayTime, int fadeOutTime) {
      this(S45PacketTitle.Type.TIMES, null, fadeInTime, displayTime, fadeOutTime);
   }

   public int getFadeInTime() {
      return this.fadeInTime;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.type);
      if (this.type == S45PacketTitle.Type.TITLE || this.type == S45PacketTitle.Type.SUBTITLE) {
         packetBuffer.computePacketBuffer(this.message);
      }

      if (this.type == S45PacketTitle.Type.TIMES) {
         packetBuffer.writeInt(this.fadeInTime);
         packetBuffer.writeInt(this.displayTime);
         packetBuffer.writeInt(this.fadeOutTime);
      }
   }

   public int getFadeOutTime() {
      return this.fadeOutTime;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.type = packetBuffer.readEnumValue(S45PacketTitle.Type.class);
      if (this.type == S45PacketTitle.Type.TITLE || this.type == S45PacketTitle.Type.SUBTITLE) {
         this.message = packetBuffer.readChatComponent();
      }

      if (this.type == S45PacketTitle.Type.TIMES) {
         this.fadeInTime = packetBuffer.readInt();
         this.displayTime = packetBuffer.readInt();
         this.fadeOutTime = packetBuffer.readInt();
      }
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleTitle(this);
   }

   public S45PacketTitle.Type getType() {
      return this.type;
   }

   public S45PacketTitle() {
   }

   public static enum Type {
      TITLE,
      SUBTITLE,
      TIMES,
      CLEAR,
      RESET;

      public static S45PacketTitle.Type byName(String string) {
         for (S45PacketTitle.Type type : values()) {
            if (type.name().equalsIgnoreCase(string)) {
               return type;
            }
         }

         return TITLE;
      }

      public static String[] getNames() {
         String[] stringArray = new String[values().length];
         int n = 0;

         for (S45PacketTitle.Type type : values()) {
            stringArray[n++] = type.name().toLowerCase();
         }

         return stringArray;
      }
   }
}
