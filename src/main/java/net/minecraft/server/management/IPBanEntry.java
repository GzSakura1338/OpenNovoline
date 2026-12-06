package net.minecraft.server.management;

import com.google.gson.JsonObject;
import java.util.Date;

public class IPBanEntry extends BanEntry<String> {
   public IPBanEntry(String t, Date date, String string, Date banEndDate, String string3) {
      super(t, date, string, banEndDate, string3);
   }

   public IPBanEntry(String t) {
      this(t, (Date)null, (String)null, (Date)null, (String)null);
   }

   private static String getIPFromJson(JsonObject jsonObject) {
      return jsonObject.has("ip") ? jsonObject.get("ip").getAsString() : null;
   }

   @Override
   public void onSerialization(JsonObject jsonObject) {
      if (this.getValue() != null) {
         jsonObject.addProperty("ip", this.getValue());
         super.onSerialization(jsonObject);
      }
   }

   public IPBanEntry(JsonObject jsonObject) {
      super(getIPFromJson(jsonObject), jsonObject);
   }
}
