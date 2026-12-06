package wtf.novoline.irc;

import com.google.gson.JsonObject;
import wtf.novoline.Novoline;

public class IrcRefreshTokenPacket extends IrcPacket {
   private String text;

   @Override
   public void handle() {
      Novoline.getInstance().getIrcClient().setRefreshToken(this.text);
      boolean flag = false;
      System.out.println("Connected to Novoline IRC");
   }

   public IrcRefreshTokenPacket() {
   }

   public IrcRefreshTokenPacket(String text) {
      this.text = text;
   }

   @Override
   public JsonObject write() {
      return null;
   }

   @Override
   public IrcPacket read(JsonObject jsonObject) {
      return new IrcRefreshTokenPacket(jsonObject.get("refreshToken").getAsString());
   }
}
