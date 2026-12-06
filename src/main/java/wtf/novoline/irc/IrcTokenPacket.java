package wtf.novoline.irc;

import com.google.gson.JsonObject;

public class IrcTokenPacket extends IrcPacket {
   private String text;

   public IrcTokenPacket() {
   }

   @Override
   public JsonObject write() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("token", this.text);
      return jsonObject;
   }

   @Override
   public IrcPacket read(JsonObject jsonObject) {
      return null;
   }

   @Override
   public void handle() {
   }

   public IrcTokenPacket(String text) {
      this.text = text;
   }
}
