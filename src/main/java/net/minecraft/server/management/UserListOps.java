package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserListOps extends UserList<GameProfile, UserListOpsEntry> {
   public String getObjectKey(GameProfile gameProfile) {
      return gameProfile.getId().toString();
   }

   @Override
   public String[] getKeys() {
      String[] stringArray = new String[this.getValues().size()];
      int n = 0;

      for (UserListOpsEntry userListOpsEntry : this.getValues().values()) {
         stringArray[n++] = userListOpsEntry.getValue().getName();
      }

      return stringArray;
   }

   @Override
   public UserListEntry<GameProfile> createEntry(JsonObject jsonObject) {
      return new UserListOpsEntry(jsonObject);
   }

   public UserListOps(File saveFile) {
      super(saveFile);
   }

   public GameProfile getGameProfileFromName(String string) {
      for (UserListOpsEntry userListOpsEntry : this.getValues().values()) {
         if (string.equalsIgnoreCase(userListOpsEntry.getValue().getName())) {
            return userListOpsEntry.getValue();
         }
      }

      return null;
   }

   public boolean bypassesPlayerLimit(GameProfile gameProfile) {
      UserListOpsEntry userListOpsEntry = this.getEntry(gameProfile);
      return userListOpsEntry != null && userListOpsEntry.bypassesPlayerLimit();
   }
}
