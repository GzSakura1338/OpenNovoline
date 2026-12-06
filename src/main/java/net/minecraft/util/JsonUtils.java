package net.minecraft.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import org.apache.commons.lang3.StringUtils;

public class JsonUtils {
   public static boolean isString(JsonElement jsonElement) {
      return jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString();
   }

   public static boolean getBoolean(JsonElement jsonElement, String string) {
      if (jsonElement.isJsonPrimitive()) {
         return jsonElement.getAsBoolean();
      } else {
         throw new JsonSyntaxException("Expected " + string + " to be a Boolean, was " + toString(jsonElement));
      }
   }

   public static float getFloat(JsonObject jsonObject, String string) {
      if (jsonObject.has(string)) {
         return getFloat(jsonObject.get(string), string);
      } else {
         throw new JsonSyntaxException("Missing " + string + ", expected to find a Float");
      }
   }

   public static float getFloat(JsonElement jsonElement, String string) {
      if (jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isNumber()) {
         return jsonElement.getAsFloat();
      } else {
         throw new JsonSyntaxException("Expected " + string + " to be a Float, was " + toString(jsonElement));
      }
   }

   public static int getInt(JsonObject jsonObject, String string) {
      if (jsonObject.has(string)) {
         return getInt(jsonObject.get(string), string);
      } else {
         throw new JsonSyntaxException("Missing " + string + ", expected to find a Int");
      }
   }

   public static boolean isBoolean(JsonObject jsonObject, String string) {
      return isJsonPrimitive(jsonObject, string) && jsonObject.getAsJsonPrimitive(string).isBoolean();
   }

   public static JsonArray getJsonArray(JsonElement jsonElement, String string) {
      if (jsonElement.isJsonArray()) {
         return jsonElement.getAsJsonArray();
      } else {
         throw new JsonSyntaxException("Expected " + string + " to be a JsonArray, was " + toString(jsonElement));
      }
   }

   public static boolean hasField(JsonObject jsonObject, String string) {
      return jsonObject != null && jsonObject.get(string) != null;
   }

   public static JsonArray getJsonArray(JsonObject jsonObject, String string, JsonArray jsonArray) {
      return jsonObject.has(string) ? getJsonArray(jsonObject.get(string), string) : jsonArray;
   }

   public static int getInt(JsonElement jsonElement, String string) {
      if (jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isNumber()) {
         return jsonElement.getAsInt();
      } else {
         throw new JsonSyntaxException("Expected " + string + " to be a Int, was " + toString(jsonElement));
      }
   }

   public static boolean isJsonArray(JsonObject jsonObject, String string) {
      return hasField(jsonObject, string) && jsonObject.get(string).isJsonArray();
   }

   public static float getFloat(JsonObject jsonObject, String string, float f) {
      return jsonObject.has(string) ? getFloat(jsonObject.get(string), string) : f;
   }

   public static String getString(JsonElement jsonElement, String string) {
      if (jsonElement.isJsonPrimitive()) {
         return jsonElement.getAsString();
      } else {
         throw new JsonSyntaxException("Expected " + string + " to be a string, was " + toString(jsonElement));
      }
   }

   public static JsonObject getJsonObject(JsonElement jsonElement, String string) {
      if (jsonElement.isJsonObject()) {
         return jsonElement.getAsJsonObject();
      } else {
         throw new JsonSyntaxException("Expected " + string + " to be a JsonObject, was " + toString(jsonElement));
      }
   }

   public static boolean isJsonPrimitive(JsonObject jsonObject, String string) {
      return hasField(jsonObject, string) && jsonObject.get(string).isJsonPrimitive();
   }

   public static JsonArray getJsonArray(JsonObject jsonObject, String string) {
      if (jsonObject.has(string)) {
         return getJsonArray(jsonObject.get(string), string);
      } else {
         throw new JsonSyntaxException("Missing " + string + ", expected to find a JsonArray");
      }
   }

   public static String getString(JsonObject jsonObject, String string) {
      if (jsonObject.has(string)) {
         return getString(jsonObject.get(string), string);
      } else {
         throw new JsonSyntaxException("Missing " + string + ", expected to find a string");
      }
   }

   public static String getString(JsonObject jsonObject, String string, String string2) {
      return jsonObject.has(string) ? getString(jsonObject.get(string), string) : string2;
   }

   public static JsonObject getJsonObject(JsonObject jsonObject, String string) {
      if (jsonObject.has(string)) {
         return getJsonObject(jsonObject.get(string), string);
      } else {
         throw new JsonSyntaxException("Missing " + string + ", expected to find a JsonObject");
      }
   }

   public static boolean getBoolean(JsonObject jsonObject, String string) {
      if (jsonObject.has(string)) {
         return getBoolean(jsonObject.get(string), string);
      } else {
         throw new JsonSyntaxException("Missing " + string + ", expected to find a Boolean");
      }
   }

   public static String toString(JsonElement jsonElement) {
      String string = StringUtils.abbreviateMiddle(String.valueOf(jsonElement), "...", 10);
      if (jsonElement == null) {
         return "null (missing)";
      } else if (jsonElement.isJsonNull()) {
         return "null (json)";
      } else if (jsonElement.isJsonArray()) {
         return "an array (" + string + ")";
      } else if (jsonElement.isJsonObject()) {
         return "an object (" + string + ")";
      } else {
         if (jsonElement.isJsonPrimitive()) {
            JsonPrimitive asJsonPrimitive = jsonElement.getAsJsonPrimitive();
            if (asJsonPrimitive.isNumber()) {
               return "a number (" + string + ")";
            }

            if (asJsonPrimitive.isBoolean()) {
               return "a boolean (" + string + ")";
            }
         }

         return string;
      }
   }

   public static int getInt(JsonObject jsonObject, String string, int n) {
      return jsonObject.has(string) ? getInt(jsonObject.get(string), string) : n;
   }

   public static JsonObject getJsonObject(JsonObject jsonObject, String string, JsonObject jsonObject2) {
      return jsonObject.has(string) ? getJsonObject(jsonObject.get(string), string) : jsonObject2;
   }

   public static boolean getBoolean(JsonObject jsonObject, String string, boolean flag) {
      return jsonObject.has(string) ? getBoolean(jsonObject.get(string), string) : flag;
   }

   public static boolean isString(JsonObject jsonObject, String string) {
      return isJsonPrimitive(jsonObject, string) && jsonObject.getAsJsonPrimitive(string).isString();
   }
}
