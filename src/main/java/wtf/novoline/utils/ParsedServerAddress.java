package wtf.novoline.utils;

import net.minecraft.client.multiplayer.ServerAddress;

public class ParsedServerAddress {
   private final int intValue;
   private final String text;

   public static ParsedServerAddress parse(String string) {
      ServerAddress serverAddress = ServerAddress.fromString(string);
      return new ParsedServerAddress(serverAddress.getIP(), serverAddress.getPort());
   }

   public String getHost() {
      return this.text;
   }

   public ParsedServerAddress(String text, int intValue) {
      this.text = text;
      this.intValue = intValue;
   }

   public int getPort() {
      return this.intValue;
   }
}
