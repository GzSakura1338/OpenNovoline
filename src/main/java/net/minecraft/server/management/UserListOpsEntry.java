package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public class UserListOpsEntry extends UserListEntry<GameProfile> {
   private final boolean bypassesPlayerLimit;
   private final int permissionLevel;

   public UserListOpsEntry(JsonObject jsonObject) {
      super(constructProfile(jsonObject), jsonObject);
      this.permissionLevel = jsonObject.has("level") ? jsonObject.get("level").getAsInt() : 0;
      this.bypassesPlayerLimit = jsonObject.has("bypassesPlayerLimit") && jsonObject.get("bypassesPlayerLimit").getAsBoolean();
   }

   public UserListOpsEntry(GameProfile t, int permissionLevel, boolean bypassesPlayerLimit) {
      super(t);
      this.permissionLevel = permissionLevel;
      this.bypassesPlayerLimit = bypassesPlayerLimit;
   }

   public boolean bypassesPlayerLimit() {
      return this.bypassesPlayerLimit;
   }

   private static GameProfile constructProfile(JsonObject jsonObject) {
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

   @Override
   public void onSerialization(JsonObject jsonObject) {
      if (this.getValue() != null) {
         jsonObject.addProperty("uuid", this.getValue().getId() == null ? "" : this.getValue().getId().toString());
         jsonObject.addProperty("name", this.getValue().getName());
         super.onSerialization(jsonObject);
         jsonObject.addProperty("level", this.permissionLevel);
         jsonObject.addProperty("bypassesPlayerLimit", this.bypassesPlayerLimit);
      }
   }

   public int getPermissionLevel() {
      return this.permissionLevel;
   }
}
