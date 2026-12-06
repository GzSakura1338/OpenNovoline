package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserListWhitelist extends UserList<GameProfile, UserListWhitelistEntry> {
   @Override
   public UserListEntry<GameProfile> createEntry(JsonObject jsonObject) {
      return new UserListWhitelistEntry(jsonObject);
   }

   public UserListWhitelist(File saveFile) {
      super(saveFile);
   }

   public GameProfile getBannedProfile(String string) {
      for (UserListWhitelistEntry userListWhitelistEntry : this.getValues().values()) {
         if (string.equalsIgnoreCase(userListWhitelistEntry.getValue().getName())) {
            return userListWhitelistEntry.getValue();
         }
      }

      return null;
   }

   @Override
   public String[] getKeys() {
      String[] stringArray = new String[this.getValues().size()];
      int n = 0;

      for (UserListWhitelistEntry userListWhitelistEntry : this.getValues().values()) {
         stringArray[n++] = userListWhitelistEntry.getValue().getName();
      }

      return stringArray;
   }

   public String getObjectKey(GameProfile gameProfile) {
      return gameProfile.getId().toString();
   }
}
