package net.minecraft.server.management;

import com.google.gson.JsonObject;
import java.io.File;
import java.net.SocketAddress;

public class BanList extends UserList<String, IPBanEntry> {
   public boolean isBanned(SocketAddress socketAddress) {
      String string = this.addressToString(socketAddress);
      return this.hasEntry(string);
   }

   public IPBanEntry getBanEntry(SocketAddress socketAddress) {
      String string = this.addressToString(socketAddress);
      return this.getEntry(string);
   }

   public BanList(File saveFile) {
      super(saveFile);
   }

   private String addressToString(SocketAddress socketAddress) {
      String string = socketAddress.toString();
      if (string.contains("/")) {
         string = string.substring(string.indexOf(47) + 1);
      }

      if (string.contains(":")) {
         string = string.substring(0, string.indexOf(58));
      }

      return string;
   }

   @Override
   public UserListEntry<String> createEntry(JsonObject jsonObject) {
      return new IPBanEntry(jsonObject);
   }
}
