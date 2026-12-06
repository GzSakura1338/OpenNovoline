package net.optifine.player;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.src.Config;
import net.optifine.util.Json;

public class PlayerItemParser {
   private static JsonParser jsonParser = new JsonParser();

   private static ModelRenderer createModelRenderer(JsonObject jsonObject, ModelBase modelBase) {
      ModelRenderer modelRenderer = new ModelRenderer(modelBase);
      String string = Json.getString(jsonObject, "invertAxis", "").toLowerCase();
      boolean flag = string.contains("x");
      boolean flag2 = string.contains("y");
      boolean flag3 = string.contains("z");
      float[] fArray = Json.parseFloatArray(jsonObject.get("translate"), 3, new float[3]);
      if (flag) {
         fArray[0] = -fArray[0];
      }

      if (flag2) {
         fArray[1] = -fArray[1];
      }

      if (flag3) {
         fArray[2] = -fArray[2];
      }

      float[] fArray2 = Json.parseFloatArray(jsonObject.get("rotate"), 3, new float[3]);

      for (int i = 0; i < fArray2.length; i++) {
         fArray2[i] = fArray2[i] / 180.0F * (float) Math.PI;
      }

      if (flag) {
         fArray2[0] = -fArray2[0];
      }

      if (flag2) {
         fArray2[1] = -fArray2[1];
      }

      if (flag3) {
         fArray2[2] = -fArray2[2];
      }

      modelRenderer.setRotationPoint(fArray[0], fArray[1], fArray[2]);
      modelRenderer.rotateAngleX = fArray2[0];
      modelRenderer.rotateAngleY = fArray2[1];
      modelRenderer.rotateAngleZ = fArray2[2];
      String string2 = Json.getString(jsonObject, "mirrorTexture", "").toLowerCase();
      boolean flag4 = string2.contains("u");
      boolean flag5 = string2.contains("v");
      if (flag4) {
         modelRenderer.mirror = true;
      }

      if (flag5) {
         modelRenderer.mirrorV = true;
      }

      JsonArray jsonArray = jsonObject.getAsJsonArray("boxes");
      if (jsonArray != null) {
         for (int j = 0; j < jsonArray.size(); j++) {
            JsonObject jsonObject2 = jsonArray.get(j).getAsJsonObject();
            int[] nArray = Json.parseIntArray(jsonObject2.get("textureOffset"), 2, (int[])null);
            if (nArray == null) {
               throw new JsonParseException("Texture offset not specified");
            }

            float[] fArray3 = Json.parseFloatArray(jsonObject2.get("coordinates"), 6, (float[])null);
            if (fArray3 == null) {
               throw new JsonParseException("Coordinates not specified");
            }

            if (flag) {
               fArray3[0] = -fArray3[0] - fArray3[3];
            }

            if (flag2) {
               fArray3[1] = -fArray3[1] - fArray3[4];
            }

            if (flag3) {
               fArray3[2] = -fArray3[2] - fArray3[5];
            }

            float f = Json.getFloat(jsonObject2, "sizeAdd", 0.0F);
            modelRenderer.setTextureOffset(nArray[0], nArray[1]);
            modelRenderer.addBox(fArray3[0], fArray3[1], fArray3[2], (int)fArray3[3], (int)fArray3[4], (int)fArray3[5], f);
         }
      }

      JsonArray jsonArray2 = jsonObject.getAsJsonArray("sprites");
      if (jsonArray2 != null) {
         for (int k = 0; k < jsonArray2.size(); k++) {
            JsonObject asJsonObject = jsonArray2.get(k).getAsJsonObject();
            int[] nArray2 = Json.parseIntArray(asJsonObject.get("textureOffset"), 2, (int[])null);
            if (nArray2 == null) {
               throw new JsonParseException("Texture offset not specified");
            }

            float[] fArray4 = Json.parseFloatArray(asJsonObject.get("coordinates"), 6, (float[])null);
            if (fArray4 == null) {
               throw new JsonParseException("Coordinates not specified");
            }

            if (flag) {
               fArray4[0] = -fArray4[0] - fArray4[3];
            }

            if (flag2) {
               fArray4[1] = -fArray4[1] - fArray4[4];
            }

            if (flag3) {
               fArray4[2] = -fArray4[2] - fArray4[5];
            }

            float f2 = Json.getFloat(asJsonObject, "sizeAdd", 0.0F);
            modelRenderer.setTextureOffset(nArray2[0], nArray2[1]);
            modelRenderer.addSprite(fArray4[0], fArray4[1], fArray4[2], (int)fArray4[3], (int)fArray4[4], (int)fArray4[5], f2);
         }
      }

      JsonObject jsonObject4 = (JsonObject)jsonObject.get("submodel");
      if (jsonObject4 != null) {
         ModelRenderer modelRenderer2 = createModelRenderer(jsonObject4, modelBase);
         modelRenderer.addChild(modelRenderer2);
      }

      JsonArray jsonArray3 = (JsonArray)jsonObject.get("submodels");
      if (jsonArray3 != null) {
         for (int l = 0; l < jsonArray3.size(); l++) {
            JsonObject jsonObject5 = (JsonObject)jsonArray3.get(l);
            ModelRenderer modelRenderer3 = createModelRenderer(jsonObject5, modelBase);
            modelRenderer.addChild(modelRenderer3);
         }
      }

      return modelRenderer;
   }

   public static PlayerItemModel parseItemModel(JsonObject jsonObject) {
      String string = Json.getString(jsonObject, "type", (String)null);
      if (!Objects.equals(string, "PlayerItem")) {
         throw new JsonParseException("Unknown model type: " + string);
      } else {
         int[] nArray = Json.parseIntArray(jsonObject.get("textureSize"), 2, (int[])null);
         checkNull(nArray, "Missing texture size");
         Dimension dimension = new Dimension(nArray[0], nArray[1]);
         boolean flag = Json.getBoolean(jsonObject, "usePlayerTexture", false);
         JsonArray jsonArray = (JsonArray)jsonObject.get("models");
         checkNull(jsonArray, "Missing elements");
         HashMap hashMap = new HashMap();
         ArrayList arrayList = new ArrayList();
         new ArrayList();

         for (int i = 0; i < jsonArray.size(); i++) {
            JsonObject jsonObject2 = (JsonObject)jsonArray.get(i);
            String string2 = Json.getString(jsonObject2, "baseId", (String)null);
            if (string2 != null) {
               JsonObject jsonObject3 = (JsonObject)hashMap.get(string2);
               if (jsonObject3 == null) {
                  Config.warn("BaseID not found: " + string2);
                  continue;
               }

               for (Entry entry : jsonObject3.entrySet()) {
                  if (!jsonObject2.has((String)entry.getKey())) {
                     jsonObject2.add((String)entry.getKey(), (JsonElement)entry.getValue());
                  }
               }
            }

            String string3 = Json.getString(jsonObject2, "id", (String)null);
            if (string3 != null) {
               if (!hashMap.containsKey(string3)) {
                  hashMap.put(string3, jsonObject2);
               } else {
                  Config.warn("Duplicate model ID: " + string3);
               }
            }

            PlayerItemRenderer playerItemRenderer = parseItemRenderer(jsonObject2, dimension);
            if (playerItemRenderer != null) {
               arrayList.add(playerItemRenderer);
            }
         }

         PlayerItemRenderer[] playerItemRendererArray = (PlayerItemRenderer[])arrayList.toArray(new PlayerItemRenderer[arrayList.size()]);
         return new PlayerItemModel(dimension, flag, playerItemRendererArray);
      }
   }

   private static void checkNull(Object object, String string) {
      if (object == null) {
         throw new JsonParseException(string);
      }
   }

   private static int parseAttachModel(String string) {
      if (string == null) {
         return 0;
      } else if (string.equals("body")) {
         return 0;
      } else if (string.equals("head")) {
         return 1;
      } else if (string.equals("leftArm")) {
         return 2;
      } else if (string.equals("rightArm")) {
         return 3;
      } else if (string.equals("leftLeg")) {
         return 4;
      } else if (string.equals("rightLeg")) {
         return 5;
      } else if (string.equals("cape")) {
         return 6;
      } else {
         Config.warn("Unknown attachModel: " + string);
         return 0;
      }
   }

   private static PlayerItemRenderer parseItemRenderer(JsonObject jsonObject, Dimension dimension) {
      String string = Json.getString(jsonObject, "type", (String)null);
      if (!Objects.equals(string, "ModelBox")) {
         Config.warn("Unknown model type: " + string);
         return null;
      } else {
         String string2 = Json.getString(jsonObject, "attachTo", (String)null);
         int n = parseAttachModel(string2);
         float f = Json.getFloat(jsonObject, "scale", 1.0F);
         ModelPlayerItem modelPlayerItem = new ModelPlayerItem();
         modelPlayerItem.textureWidth = dimension.width;
         modelPlayerItem.textureHeight = dimension.height;
         ModelRenderer modelRenderer = createModelRenderer(jsonObject, modelPlayerItem);
         return new PlayerItemRenderer(n, f, modelRenderer);
      }
   }
}
