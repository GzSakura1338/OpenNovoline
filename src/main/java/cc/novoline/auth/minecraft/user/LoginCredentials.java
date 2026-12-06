package cc.novoline.auth.minecraft.user;

import cc.novoline.auth.minecraft.auth.UUIDTypeAdapter;
import cc.novoline.auth.minecraft.util.StringUtil;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

public class LoginCredentials {
   private final String username;
   private final String session;
   private final String accessToken;
   private final String playerName;
   private final String userType;
   private final String profileName;
   private final String properties;
   private final UUID uuid;

   LoginCredentials(String username, String accessToken, String properties, String playerName, UUID uuid, String userType, String profileName) {
      this.username = StringUtil.requireNotBlank(username, "username");
      this.accessToken = StringUtil.requireNotBlank(accessToken, "accessToken");
      this.properties = StringUtils.isBlank(properties) ? "{}" : properties;
      this.playerName = StringUtil.requireNotBlank(playerName, "playerName");
      this.uuid = uuid;
      this.userType = StringUtil.requireNotBlank(userType, "userType");
      this.profileName = StringUtil.requireNotBlank(profileName, "profileName");
      this.session = String.format(Locale.ROOT, "token:%s:%s", accessToken, UUIDTypeAdapter.toUUID(uuid.toString()));
   }

   public String getUsername() {
      return this.username;
   }

   public String getSession() {
      return this.session;
   }

   public String getAccessToken() {
      return this.accessToken;
   }

   public String getPlayerName() {
      return this.playerName;
   }

   public String getUserType() {
      return this.userType;
   }

   public String getProfileName() {
      return this.profileName;
   }

   public String getProperties() {
      return this.properties;
   }

   public UUID getUuid() {
      return this.uuid;
   }

   public LinkedHashMap map() {
      return new LoginCredentials.LoginCredentials$1(this);
   }

   public String toString() {
      return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
         .append("session", this.session)
         .append("accessToken", this.accessToken)
         .append("playerName", this.playerName)
         .append("userType", this.userType)
         .append("profileName", this.profileName)
         .append("properties", this.properties)
         .append("uuid", this.uuid)
         .build();
   }

   class LoginCredentials$1 extends LinkedHashMap {
      final LoginCredentials this$0;

      LoginCredentials$1(LoginCredentials this$0) {
         this.this$0 = this$0;
      }
   }
}
