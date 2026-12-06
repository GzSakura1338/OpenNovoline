package net.optifine.player;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.http.HttpPipeline;
import net.optifine.util.Json;

public class PlayerConfigurationParser {
   private String player = null;

   public PlayerConfigurationParser(String player) {
      this.player = player;
   }

   private PlayerItemModel downloadModel(String string) {
      String string2 = "http://s.optifine.net/" + string;

      try {
         byte[] bArray = HttpPipeline.get(string2, Minecraft.getMinecraft().getProxy());
         String string3 = new String(bArray, "ASCII");
         JsonParser jsonParser = new JsonParser();
         JsonObject jsonObject = (JsonObject)jsonParser.parse(string3);
         new PlayerItemParser();
         return PlayerItemParser.parseItemModel(jsonObject);
      } catch (Exception exception) {
         Config.warn("Error loading item model " + string + ": " + exception.getClass().getName() + ": " + exception.getMessage());
         return null;
      }
   }

   private BufferedImage downloadTextureImage(String string) {
      String string2 = "http://s.optifine.net/" + string;

      try {
         byte[] bArray = HttpPipeline.get(string2, Minecraft.getMinecraft().getProxy());
         return ImageIO.read(new ByteArrayInputStream(bArray));
      } catch (IOException ioException) {
         Config.warn("Error loading item texture " + string + ": " + ioException.getClass().getName() + ": " + ioException.getMessage());
         return null;
      }
   }

   public PlayerConfiguration parsePlayerConfiguration(JsonElement jsonElement) {
      if (jsonElement == null) {
         throw new JsonParseException("JSON object is null, player: " + this.player);
      } else {
         JsonObject jsonObject = (JsonObject)jsonElement;
         PlayerConfiguration playerConfiguration = new PlayerConfiguration();
         JsonArray jsonArray = (JsonArray)jsonObject.get("items");
         if (jsonArray != null) {
            for (int i = 0; i < jsonArray.size(); i++) {
               JsonObject jsonObject2 = (JsonObject)jsonArray.get(i);
               boolean flag = Json.getBoolean(jsonObject2, "active", true);
               if (flag) {
                  String string = Json.getString(jsonObject2, "type", (String)null);
                  if (string == null) {
                     Config.warn("Item type is null, player: " + this.player);
                  } else {
                     String string2 = Json.getString(jsonObject2, "model", (String)null);
                     if (string2 == null) {
                        string2 = "items/" + string + "/model.cfg";
                     }

                     PlayerItemModel playerItemModel = this.downloadModel(string2);
                     if (playerItemModel != null) {
                        if (!playerItemModel.isUsePlayerTexture()) {
                           String string3 = Json.getString(jsonObject2, "texture", (String)null);
                           if (string3 == null) {
                              string3 = "items/" + string + "/users/" + this.player + ".png";
                           }

                           BufferedImage bufferedImage = this.downloadTextureImage(string3);
                           if (bufferedImage == null) {
                              continue;
                           }

                           playerItemModel.setTextureImage(bufferedImage);
                           ResourceLocation resourceLocation = new ResourceLocation("net.optifine.net", string3);
                           playerItemModel.setTextureLocation(resourceLocation);
                        }

                        playerConfiguration.addPlayerItemModel(playerItemModel);
                     }
                  }
               }
            }
         }

         return playerConfiguration;
      }
   }
}
