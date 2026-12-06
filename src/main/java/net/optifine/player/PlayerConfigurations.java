package net.optifine.player;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.optifine.http.FileDownloadThread;

public class PlayerConfigurations {
   private static Map mapConfigurations = null;

   public static synchronized PlayerConfiguration getPlayerConfiguration(AbstractClientPlayer abstractClientPlayer) {
      String nameClear = abstractClientPlayer.getNameClear();
      if (nameClear == null) {
         return null;
      } else {
         PlayerConfiguration playerConfiguration = (PlayerConfiguration)getMapConfigurations().get(nameClear);
         if (playerConfiguration == null) {
            playerConfiguration = new PlayerConfiguration();
            getMapConfigurations().put(nameClear, playerConfiguration);
            PlayerConfigurationReceiver playerConfigurationReceiver = new PlayerConfigurationReceiver(nameClear);
            String string = "http://s.optifine.net/users/" + nameClear + ".cfg";
            FileDownloadThread fileDownloadThread = new FileDownloadThread(string, playerConfigurationReceiver);
            fileDownloadThread.start();
         }

         return playerConfiguration;
      }
   }

   public static void renderPlayerItems(ModelBiped modelBiped, AbstractClientPlayer abstractClientPlayer, float f, float f2) {
      PlayerConfiguration playerConfiguration = getPlayerConfiguration(abstractClientPlayer);
      if (playerConfiguration != null) {
         playerConfiguration.renderPlayerItems(modelBiped, abstractClientPlayer, f, f2);
      }
   }

   public static synchronized void setPlayerConfiguration(String string, PlayerConfiguration playerConfiguration) {
      getMapConfigurations().put(string, playerConfiguration);
   }

   private static Map getMapConfigurations() {
      if (mapConfigurations == null) {
         mapConfigurations = new HashMap();
      }

      return mapConfigurations;
   }
}
