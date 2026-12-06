package wtf.novoline.irc;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

public class IrcMessagePacket extends IrcPacket {
   private String text;

   @Override
   public JsonObject write() {
      return null;
   }

   @Override
   public IrcPacket read(JsonObject jsonObject) {
      return new IrcMessagePacket(jsonObject.get("message").getAsString());
   }

   @Override
   public void handle() {
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(this.text));
   }

   public IrcMessagePacket(String text) {
      this.text = text;
   }

   public IrcMessagePacket() {
   }
}
