package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public class UserListWhitelistEntry extends UserListEntry<GameProfile> {
   @Override
   public void onSerialization(JsonObject jsonObject) {
      if (this.getValue() != null) {
         jsonObject.addProperty("uuid", this.getValue().getId() == null ? "" : this.getValue().getId().toString());
         jsonObject.addProperty("name", this.getValue().getName());
         super.onSerialization(jsonObject);
      }
   }

   public UserListWhitelistEntry(GameProfile t) {
      super(t);
   }

   public UserListWhitelistEntry(JsonObject jsonObject) {
      super(gameProfileFromJsonObject(jsonObject), jsonObject);
   }

   private static GameProfile gameProfileFromJsonObject(JsonObject jsonObject) {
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
}
