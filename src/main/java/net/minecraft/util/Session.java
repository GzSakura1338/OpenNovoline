package net.minecraft.util;

import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.util.Map;
import java.util.UUID;

public class Session {
   private final Session.Type sessionType;
   private final String username;
   private final String token;
   private final String playerID;

   public String getToken() {
      return this.token;
   }

   public String getSessionID() {
      return "token:" + this.token + ":" + this.playerID;
   }

   public Session(String username, String playerID, String token, String string) {
      this.username = username;
      this.playerID = playerID;
      this.token = token;
      this.sessionType = Session.Type.setSessionType(string);
   }

   public Session.Type getSessionType() {
      return this.sessionType;
   }

   public GameProfile getProfile() {
      try {
         UUID uuid = UUIDTypeAdapter.fromString(this.getPlayerID());
         return new GameProfile(uuid, this.username);
      } catch (IllegalArgumentException illegalArgumentException) {
         return new GameProfile(null, this.username);
      }
   }

   public String getPlayerID() {
      return this.playerID;
   }

   public String getUsername() {
      return this.username;
   }

   public static enum Type {
      LEGACY("legacy"),
      MOJANG("mojang");

      private static final Map<String, Session.Type> SESSION_TYPES = Maps.<String, Session.Type>newHashMap();
      private final String sessionType;

      private Type(String sessionType) {
         this.sessionType = sessionType;
      }

      static {
         for (Session.Type type : values()) {
            SESSION_TYPES.put(type.sessionType, type);
         }
      }

      public static Session.Type setSessionType(String string) {
         return (Session.Type)SESSION_TYPES.get(string.toLowerCase());
      }
   }
}
