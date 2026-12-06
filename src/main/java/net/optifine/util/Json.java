package net.optifine.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class Json {
   public static boolean getBoolean(JsonObject jsonObject, String string, boolean flag) {
      JsonElement jsonElement = jsonObject.get(string);
      return jsonElement == null ? flag : jsonElement.getAsBoolean();
   }

   public static float[] parseFloatArray(JsonElement jsonElement, int n, float[] fArray) {
      if (jsonElement == null) {
         return fArray;
      } else {
         JsonArray asJsonArray = jsonElement.getAsJsonArray();
         if (asJsonArray.size() != n) {
            throw new JsonParseException("Wrong array length: " + asJsonArray.size() + ", should be: " + n + ", array: " + asJsonArray);
         } else {
            float[] fArray2 = new float[asJsonArray.size()];

            for (int i = 0; i < fArray2.length; i++) {
               fArray2[i] = asJsonArray.get(i).getAsFloat();
            }

            return fArray2;
         }
      }
   }

   public static float getFloat(JsonObject jsonObject, String string, float f) {
      JsonElement jsonElement = jsonObject.get(string);
      return jsonElement == null ? f : jsonElement.getAsFloat();
   }

   public static int[] parseIntArray(JsonElement jsonElement, int n, int[] nArray) {
      if (jsonElement == null) {
         return nArray;
      } else {
         JsonArray asJsonArray = jsonElement.getAsJsonArray();
         if (asJsonArray.size() != n) {
            throw new JsonParseException("Wrong array length: " + asJsonArray.size() + ", should be: " + n + ", array: " + asJsonArray);
         } else {
            int[] nArray2 = new int[asJsonArray.size()];

            for (int i = 0; i < nArray2.length; i++) {
               nArray2[i] = asJsonArray.get(i).getAsInt();
            }

            return nArray2;
         }
      }
   }

   public static String getString(JsonObject jsonObject, String string, String string2) {
      JsonElement jsonElement = jsonObject.get(string);
      return jsonElement == null ? string2 : jsonElement.getAsString();
   }
}
