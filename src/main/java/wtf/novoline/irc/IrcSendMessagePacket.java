package wtf.novoline.irc;

import com.google.gson.JsonObject;

public class IrcSendMessagePacket extends IrcPacket {
   private String text;

   @Override
   public IrcPacket read(JsonObject jsonObject) {
      return null;
   }

   @Override
   public JsonObject write() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("message", this.text);
      return jsonObject;
   }

   public IrcSendMessagePacket(String text) {
      this.text = text;
   }

   @Override
   public void handle() {
   }

   public IrcSendMessagePacket() {
   }
}
