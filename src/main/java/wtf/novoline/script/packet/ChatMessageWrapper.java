package wtf.novoline.script.packet;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C01PacketChatMessage;
import wtf.novoline.event.ScriptApi;

public class ChatMessageWrapper implements ScriptPacket {
   private C01PacketChatMessage c01PacketChatMessage;

   @ScriptApi
   @Override
   public Packet getPacket() {
      return this.c01PacketChatMessage;
   }

   public ChatMessageWrapper(C01PacketChatMessage c01PacketChatMessage) {
      this.c01PacketChatMessage = c01PacketChatMessage;
   }

   @ScriptApi
   public String getMessage() {
      return this.c01PacketChatMessage.getMessage();
   }

   @ScriptApi
   @Override
   public String getName() {
      return "0x01";
   }
}
