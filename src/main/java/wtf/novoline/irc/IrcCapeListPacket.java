package wtf.novoline.irc;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import wtf.novoline.Novoline;

public class IrcCapeListPacket extends IrcPacket {
   private String text;

   @Override
   public IrcPacket read(JsonObject jsonObject) {
      return new IrcCapeListPacket(jsonObject.get("data").getAsString());
   }

   @Override
   public void handle() {
      ArrayList arrayList = new ArrayList();
      String[] stringArray = this.text.split(":");

      for (String string : stringArray) {
         String[] stringArray2 = string.split("-");
         arrayList.add(CapeUser.create().playerName(stringArray2[0]).computeCapeUser2(stringArray2[1]).capeId(Integer.parseInt(stringArray2[2])));
         System.out.println(stringArray2[0]);
      }

      Novoline.getInstance().getIrcClient().setCapeUsers(arrayList);
   }

   public IrcCapeListPacket() {
   }

   @Override
   public JsonObject write() {
      return null;
   }

   public IrcCapeListPacket(String text) {
      this.text = text;
   }
}
