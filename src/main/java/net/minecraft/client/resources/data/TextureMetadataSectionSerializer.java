package net.minecraft.client.resources.data;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import net.minecraft.util.JsonUtils;

public class TextureMetadataSectionSerializer extends BaseMetadataSectionSerializer<TextureMetadataSection> {
   @Override
   public String getSectionName() {
      return "texture";
   }

   public TextureMetadataSection deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
      JsonObject asJsonObject = jsonElement.getAsJsonObject();
      boolean flag = JsonUtils.getBoolean(asJsonObject, "blur", false);
      boolean flag2 = JsonUtils.getBoolean(asJsonObject, "clamp", false);
      ArrayList arrayList = Lists.newArrayList();
      if (asJsonObject.has("mipmaps")) {
         try {
            JsonArray jsonArray = asJsonObject.getAsJsonArray("mipmaps");

            for (int i = 0; i < jsonArray.size(); i++) {
               JsonElement jsonElement2 = jsonArray.get(i);

               try {
                  if (jsonElement2.isJsonPrimitive()) {
                     try {
                        arrayList.add(jsonElement2.getAsInt());
                        continue;
                     } catch (NumberFormatException numberFormatException) {
                        throw new JsonParseException("Invalid texture->mipmap->" + i + ": expected number, was " + jsonElement2, numberFormatException);
                     }
                  }
               } catch (ClassCastException classCastException) {
                  throw createRuntimeException(classCastException);
               }

               if (jsonElement2.isJsonObject()) {
                  throw new JsonParseException("Invalid texture->mipmap->" + i + ": expected number, was " + jsonElement2);
               }
            }
         } catch (ClassCastException classCastException2) {
            throw new JsonParseException("Invalid texture->mipmaps: expected array, was " + asJsonObject.get("mipmaps"), classCastException2);
         }
      }

      return new TextureMetadataSection(flag, flag2, arrayList);
   }

   private static RuntimeException createRuntimeException(RuntimeException runtimeException) {
      return runtimeException;
   }
}
