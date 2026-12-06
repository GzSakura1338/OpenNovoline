package net.minecraft.network;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Type;
import java.util.UUID;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.JsonUtils;

public class ServerStatusResponse {
   private ServerStatusResponse.MinecraftProtocolVersionIdentifier protocolVersion;
   private IChatComponent serverMotd;
   private String favicon;
   private ServerStatusResponse.PlayerCountData playerCount;

   public void setPlayerCountData(ServerStatusResponse.PlayerCountData playerCountData) {
      this.playerCount = playerCountData;
   }

   public ServerStatusResponse.MinecraftProtocolVersionIdentifier getProtocolVersionInfo() {
      return this.protocolVersion;
   }

   public IChatComponent getServerDescription() {
      return this.serverMotd;
   }

   public ServerStatusResponse.PlayerCountData getPlayerCountData() {
      return this.playerCount;
   }

   public void setServerDescription(IChatComponent iChatComponent) {
      this.serverMotd = iChatComponent;
   }

   public void setFavicon(String string) {
      this.favicon = string;
   }

   public void setProtocolVersionInfo(ServerStatusResponse.MinecraftProtocolVersionIdentifier minecraftProtocolVersionIdentifier) {
      this.protocolVersion = minecraftProtocolVersionIdentifier;
   }

   public String getFavicon() {
      return this.favicon;
   }

   public static class MinecraftProtocolVersionIdentifier {
      private final String name;
      private final int protocol;

      public String getName() {
         return this.name;
      }

      public MinecraftProtocolVersionIdentifier(String name, int protocol) {
         this.name = name;
         this.protocol = protocol;
      }

      public int getProtocol() {
         return this.protocol;
      }

      public static class Serializer
         implements JsonDeserializer<ServerStatusResponse.MinecraftProtocolVersionIdentifier>,
         JsonSerializer<ServerStatusResponse.MinecraftProtocolVersionIdentifier> {
         public JsonElement serialize(ServerStatusResponse.MinecraftProtocolVersionIdentifier minecraftProtocolVersionIdentifier, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("name", minecraftProtocolVersionIdentifier.getName());
            jsonObject.addProperty("protocol", minecraftProtocolVersionIdentifier.getProtocol());
            return jsonObject;
         }

         public ServerStatusResponse.MinecraftProtocolVersionIdentifier deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "version");
            return new ServerStatusResponse.MinecraftProtocolVersionIdentifier(JsonUtils.getString(jsonObject, "name"), JsonUtils.getInt(jsonObject, "protocol"));
         }
      }
   }

   public static class PlayerCountData {
      private GameProfile[] players;
      private final int onlinePlayerCount;
      private final int maxPlayers;

      public void setPlayers(GameProfile[] gameProfileArray) {
         this.players = gameProfileArray;
      }

      public int getMaxPlayers() {
         return this.maxPlayers;
      }

      public GameProfile[] getPlayers() {
         return this.players;
      }

      public int getOnlinePlayerCount() {
         return this.onlinePlayerCount;
      }

      public PlayerCountData(int maxPlayers, int onlinePlayerCount) {
         this.maxPlayers = maxPlayers;
         this.onlinePlayerCount = onlinePlayerCount;
      }

      public static class Serializer implements JsonDeserializer<ServerStatusResponse.PlayerCountData>, JsonSerializer<ServerStatusResponse.PlayerCountData> {
         public JsonElement serialize(ServerStatusResponse.PlayerCountData playerCountData, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("max", playerCountData.getMaxPlayers());
            jsonObject.addProperty("online", playerCountData.getOnlinePlayerCount());
            if (playerCountData.getPlayers() != null && playerCountData.getPlayers().length > 0) {
               JsonArray jsonArray = new JsonArray();

               for (int i = 0; i < playerCountData.getPlayers().length; i++) {
                  JsonObject jsonObject2 = new JsonObject();
                  UUID id = playerCountData.getPlayers()[i].getId();
                  jsonObject2.addProperty("id", id == null ? "" : id.toString());
                  jsonObject2.addProperty("name", playerCountData.getPlayers()[i].getName());
                  jsonArray.add(jsonObject2);
               }

               jsonObject.add("sample", jsonArray);
            }

            return jsonObject;
         }

         public ServerStatusResponse.PlayerCountData deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "players");
            ServerStatusResponse.PlayerCountData playerCountData = new ServerStatusResponse.PlayerCountData(
               JsonUtils.getInt(jsonObject, "max"), JsonUtils.getInt(jsonObject, "online")
            );
            if (JsonUtils.isJsonArray(jsonObject, "sample")) {
               JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "sample");
               if (jsonArray.size() > 0) {
                  GameProfile[] gameProfileArray = new GameProfile[jsonArray.size()];

                  for (int i = 0; i < gameProfileArray.length; i++) {
                     JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonArray.get(i), "player[" + i + "]");
                     String string = JsonUtils.getString(jsonObject2, "id");
                     gameProfileArray[i] = new GameProfile(UUID.fromString(string), JsonUtils.getString(jsonObject2, "name"));
                  }

                  playerCountData.setPlayers(gameProfileArray);
               }
            }

            return playerCountData;
         }
      }
   }

   public static class Serializer implements JsonDeserializer<ServerStatusResponse>, JsonSerializer<ServerStatusResponse> {
      public ServerStatusResponse deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
         JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "status");
         ServerStatusResponse serverStatusResponse = new ServerStatusResponse();
         if (jsonObject.has("description")) {
            serverStatusResponse.setServerDescription(jsonDeserializationContext.deserialize(jsonObject.get("description"), IChatComponent.class));
         }

         if (jsonObject.has("players")) {
            serverStatusResponse.setPlayerCountData(jsonDeserializationContext.deserialize(jsonObject.get("players"), ServerStatusResponse.PlayerCountData.class));
         }

         if (jsonObject.has("version")) {
            serverStatusResponse.setProtocolVersionInfo(jsonDeserializationContext.deserialize(jsonObject.get("version"), ServerStatusResponse.MinecraftProtocolVersionIdentifier.class));
         }

         if (jsonObject.has("favicon")) {
            serverStatusResponse.setFavicon(JsonUtils.getString(jsonObject, "favicon"));
         }

         return serverStatusResponse;
      }

      public JsonElement serialize(ServerStatusResponse serverStatusResponse, Type type, JsonSerializationContext jsonSerializationContext) {
         JsonObject jsonObject = new JsonObject();
         if (serverStatusResponse.getServerDescription() != null) {
            jsonObject.add("description", jsonSerializationContext.serialize(serverStatusResponse.getServerDescription()));
         }

         if (serverStatusResponse.getPlayerCountData() != null) {
            jsonObject.add("players", jsonSerializationContext.serialize(serverStatusResponse.getPlayerCountData()));
         }

         if (serverStatusResponse.getProtocolVersionInfo() != null) {
            jsonObject.add("version", jsonSerializationContext.serialize(serverStatusResponse.getProtocolVersionInfo()));
         }

         if (serverStatusResponse.getFavicon() != null) {
            jsonObject.addProperty("favicon", serverStatusResponse.getFavicon());
         }

         return jsonObject;
      }
   }
}
