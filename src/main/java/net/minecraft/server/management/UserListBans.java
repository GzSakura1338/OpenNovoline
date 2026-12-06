package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserListBans extends UserList<GameProfile, UserListBansEntry> {
   public GameProfile isUsernameBanned(String string) {
      for (UserListBansEntry userListBansEntry : this.getValues().values()) {
         if (string.equalsIgnoreCase(userListBansEntry.getValue().getName())) {
            return userListBansEntry.getValue();
         }
      }

      return null;
   }

   @Override
   public UserListEntry<GameProfile> createEntry(JsonObject jsonObject) {
      return new UserListBansEntry(jsonObject);
   }

   public boolean isBanned(GameProfile gameProfile) {
      return this.hasEntry(gameProfile);
   }

   public UserListBans(File saveFile) {
      super(saveFile);
   }

   @Override
   public String[] getKeys() {
      String[] stringArray = new String[this.getValues().size()];
      int n = 0;

      for (UserListBansEntry userListBansEntry : this.getValues().values()) {
         stringArray[n++] = userListBansEntry.getValue().getName();
      }

      return stringArray;
   }

   public String getObjectKey(GameProfile gameProfile) {
      return gameProfile.getId().toString();
   }
}
