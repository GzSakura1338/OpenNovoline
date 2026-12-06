package net.minecraft.util;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;

public class EnumTypeAdapterFactory implements TypeAdapterFactory {
   private String getName(Object object) {
      return object instanceof Enum ? ((Enum)object).name().toLowerCase(Locale.US) : object.toString().toLowerCase(Locale.US);
   }

   @Override
   public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> typeToken) {
      Class rawType = typeToken.getRawType();
      if (!rawType.isEnum()) {
         return null;
      } else {
         final HashMap hashMap = Maps.newHashMap();

         for (Object object : rawType.getEnumConstants()) {
            hashMap.put(this.getName(object), object);
         }

         return new TypeAdapter<T>() {
            @Override
            public void write(JsonWriter jsonWriter, T t) throws IOException {
               if (t == null) {
                  jsonWriter.nullValue();
               } else {
                  jsonWriter.value(EnumTypeAdapterFactory.createText(EnumTypeAdapterFactory.this, t));
               }
            }

            @Override
            public T read(JsonReader jsonReader) throws IOException {
               if (jsonReader.peek() == JsonToken.NULL) {
                  jsonReader.nextNull();
                  return null;
               } else {
                  return (T)hashMap.get(jsonReader.nextString());
               }
            }
         };
      }
   }

   public static String createText(EnumTypeAdapterFactory enumTypeAdapterFactory, Object object) {
      return enumTypeAdapterFactory.getName(object);
   }
}
