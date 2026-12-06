package net.optifine.player;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.src.Config;
import net.optifine.http.IFileDownloadListener;

public class PlayerConfigurationReceiver implements IFileDownloadListener {
   private String player = null;

   public PlayerConfigurationReceiver(String player) {
      this.player = player;
   }

   @Override
   public void fileDownloadFinished(String string, byte[] bArray, Throwable throwable) {
      if (bArray != null) {
         try {
            String string2 = new String(bArray, "ASCII");
            JsonParser jsonParser = new JsonParser();
            JsonElement jsonElement = jsonParser.parse(string2);
            PlayerConfigurationParser playerConfigurationParser = new PlayerConfigurationParser(this.player);
            PlayerConfiguration playerConfiguration = playerConfigurationParser.parsePlayerConfiguration(jsonElement);
            if (playerConfiguration != null) {
               playerConfiguration.setInitialized(true);
               PlayerConfigurations.setPlayerConfiguration(this.player, playerConfiguration);
            }
         } catch (Exception exception) {
            Config.handleText("Error parsing configuration: " + string + ", " + exception.getClass().getName() + ": " + exception.getMessage());
         }
      }
   }
}
