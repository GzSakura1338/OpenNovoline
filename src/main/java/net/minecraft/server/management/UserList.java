package net.minecraft.server.management;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserList<K, V extends UserListEntry<K>> {
   private static final Logger logger = LogManager.getLogger();
   private static final ParameterizedType saveFileFormat = new ParameterizedType() {
      public Type getRawType() {
         return List.class;
      }

      public Type[] getActualTypeArguments() {
         return new Type[]{UserListEntry.class};
      }

      public Type getOwnerType() {
         return null;
      }
   };
   private final Map<String, V> values = Maps.<String, V>newHashMap();
   private final File saveFile;
   private boolean lanServer = true;
   public final Gson gson;

   public Map<String, V> getValues() {
      return this.values;
   }

   public UserListEntry<K> createEntry(JsonObject jsonObject) {
      return new UserListEntry<>(null, jsonObject);
   }

   private void removeExpired() {
      ArrayList arrayList = Lists.newArrayList();

      for (UserListEntry userListEntry : this.values.values()) {
         if (userListEntry.hasBanExpired()) {
            arrayList.add(userListEntry.getValue());
         }
      }

      for (Object object : arrayList) {
         this.values.remove(object);
      }
   }

   public V getEntry(K k) {
      this.removeExpired();
      return (V)this.values.get(this.getObjectKey((K)k));
   }

   public UserList(File saveFile) {
      this.saveFile = saveFile;
      GsonBuilder gsonBuilder = new GsonBuilder().setPrettyPrinting();
      gsonBuilder.registerTypeHierarchyAdapter(UserListEntry.class, new UserList.Serializer());
      this.gson = gsonBuilder.create();
   }

   public void removeEntry(K k) {
      this.values.remove(this.getObjectKey((K)k));

      try {
         this.writeChanges();
      } catch (IOException ioException) {
         logger.warn("Could not save the list after removing a user.", ioException);
      }
   }

   public String[] getKeys() {
      return (String[])this.values.keySet().toArray(new String[this.values.size()]);
   }

   public boolean isLanServer() {
      return this.lanServer;
   }

   public void setLanServer(boolean flag) {
      this.lanServer = flag;
   }

   public String getObjectKey(K k) {
      return k.toString();
   }

   public boolean hasEntry(K k) {
      return this.values.containsKey(this.getObjectKey((K)k));
   }

   public void addEntry(V v) {
      this.values.put(this.getObjectKey((K)v.getValue()), v);

      try {
         this.writeChanges();
      } catch (IOException ioException) {
         logger.warn("Could not save the list after adding a user.", ioException);
      }
   }

   public void writeChanges() throws IOException {
      Collection collection = this.values.values();
      String string = this.gson.toJson(collection);
      BufferedWriter bufferedWriter = null;

      try {
         bufferedWriter = Files.newWriter(this.saveFile, Charsets.UTF_8);
         bufferedWriter.write(string);
      } finally {
         IOUtils.closeQuietly(bufferedWriter);
      }
   }

   public class Serializer<K> implements JsonDeserializer<UserListEntry<K>>, JsonSerializer<UserListEntry<K>> {
      private Serializer() {
      }

      public JsonElement serialize(UserListEntry<K> userListEntry, Type type, JsonSerializationContext jsonSerializationContext) {
         JsonObject jsonObject = new JsonObject();
         userListEntry.onSerialization(jsonObject);
         return jsonObject;
      }

      public UserListEntry<K> deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         if (jsonElement.isJsonObject()) {
            JsonObject asJsonObject = jsonElement.getAsJsonObject();
            return (UserListEntry)UserList.this.createEntry(asJsonObject);
         } else {
            return null;
         }
      }
   }
}
