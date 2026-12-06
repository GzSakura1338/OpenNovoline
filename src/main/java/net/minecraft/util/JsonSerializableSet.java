package net.minecraft.util;

import com.google.common.collect.ForwardingSet;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Set;

public class JsonSerializableSet extends ForwardingSet<String> implements IJsonSerializable {
   private final Set<String> underlyingSet = Sets.<String>newHashSet();

   @Override
   public void fromJson(JsonElement jsonElement) {
      if (jsonElement.isJsonArray()) {
         for (JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
            this.add(jsonElement2.getAsString());
         }
      }
   }

   @Override
   public JsonElement getSerializableElement() {
      JsonArray jsonArray = new JsonArray();

      for (String string : this) {
         jsonArray.add(new JsonPrimitive(string));
      }

      return jsonArray;
   }

   @Override
   public Set<String> delegate() {
      return this.underlyingSet;
   }
}
