package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.Date;
import java.util.UUID;

public class UserListBansEntry extends BanEntry<GameProfile> {
   public UserListBansEntry(GameProfile t, Date date, String string, Date banEndDate, String string2) {
      super(t, banEndDate, string, banEndDate, string2);
   }

   @Override
   public void onSerialization(JsonObject jsonObject) {
      if (this.getValue() != null) {
         jsonObject.addProperty("uuid", this.getValue().getId() == null ? "" : this.getValue().getId().toString());
         jsonObject.addProperty("name", this.getValue().getName());
         super.onSerialization(jsonObject);
      }
   }

   private static GameProfile toGameProfile(JsonObject jsonObject) {
      if (jsonObject.has("uuid") && jsonObject.has("name")) {
         String asString = jsonObject.get("uuid").getAsString();

         UUID uuid;
         try {
            uuid = UUID.fromString(asString);
         } catch (Throwable throwable) {
            return null;
         }

         return new GameProfile(uuid, jsonObject.get("name").getAsString());
      } else {
         return null;
      }
   }

   public UserListBansEntry(JsonObject jsonObject) {
      super(toGameProfile(jsonObject), jsonObject);
   }

   public UserListBansEntry(GameProfile t) {
      this(t, (Date)null, (String)null, (Date)null, (String)null);
   }
}
