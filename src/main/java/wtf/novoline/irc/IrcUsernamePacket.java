package wtf.novoline.irc;

import com.google.gson.JsonObject;

public class IrcUsernamePacket extends IrcPacket {
   private String text;

   public IrcUsernamePacket(String text) {
      this.text = text;
   }

   @Override
   public void handle() {
   }

   public IrcUsernamePacket() {
   }

   @Override
   public JsonObject write() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("username", this.text);
      return jsonObject;
   }

   @Override
   public IrcPacket read(JsonObject jsonObject) {
      return null;
   }
}
