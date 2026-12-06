package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;

public class BlockFaceUV {
   public float[] uvs;
   public final int rotation;

   public float getV(int n) {
      if (this.uvs == null) {
         throw new NullPointerException("uvs");
      } else {
         int n2 = this.getVertexRotated(n);
         return n2 != 0 && n2 != 3 ? this.uvs[3] : this.uvs[1];
      }
   }

   public void setUvs(float[] fArray) {
      if (this.uvs == null) {
         this.uvs = fArray;
      }
   }

   public int getVertexRotatedReverse(int n) {
      return (n + 4 - this.rotation / 90) % 4;
   }

   public float getU(int n) {
      if (this.uvs == null) {
         throw new NullPointerException("uvs");
      } else {
         int n2 = this.getVertexRotated(n);
         return n2 != 0 && n2 != 1 ? this.uvs[2] : this.uvs[0];
      }
   }

   public BlockFaceUV(float[] uvs, int rotation) {
      this.uvs = uvs;
      this.rotation = rotation;
   }

   private int getVertexRotated(int n) {
      return (n + this.rotation / 90) % 4;
   }

   public static class Deserializer implements JsonDeserializer<BlockFaceUV> {
      private float[] parseUV(JsonObject jsonObject) {
         if (!jsonObject.has("uv")) {
            return null;
         } else {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "uv");
            if (jsonArray.size() != 4) {
               throw new JsonParseException("Expected 4 uv values, found: " + jsonArray.size());
            } else {
               float[] fArray = new float[4];

               for (int i = 0; i < fArray.length; i++) {
                  fArray[i] = JsonUtils.getFloat(jsonArray.get(i), "uv[" + i + "]");
               }

               return fArray;
            }
         }
      }

      public int parseRotation(JsonObject jsonObject) {
         int n = JsonUtils.getInt(jsonObject, "rotation", 0);
         if (n >= 0 && n % 90 == 0 && n / 90 <= 3) {
            return n;
         } else {
            throw new JsonParseException("Invalid rotation " + n + " found, only 0/90/180/270 allowed");
         }
      }

      public BlockFaceUV deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         JsonObject asJsonObject = jsonElement.getAsJsonObject();
         float[] fArray = this.parseUV(asJsonObject);
         int n = this.parseRotation(asJsonObject);
         return new BlockFaceUV(fArray, n);
      }
   }
}
