package cc.novoline.auth.minecraft.user;

import cc.novoline.auth.minecraft.user.preq.Validatable;
import java.time.Instant;
import java.util.Objects;

public class MicrosoftOAuthToken implements Validatable {
   private final Instant createdAt;
   private String accessToken;
   private String refreshToken;
   private int expiresIn;

   public MicrosoftOAuthToken(String accessToken, String refreshToken, int expiresIn) {
      this.accessToken = accessToken;
      this.refreshToken = refreshToken;
      this.createdAt = Instant.now();
      this.expiresIn = expiresIn;
   }

   public MicrosoftOAuthToken(String accessToken, String refreshToken, Instant expiresAt) {
      this.accessToken = accessToken;
      this.refreshToken = refreshToken;
      this.createdAt = expiresAt.minusSeconds(3600L);
      this.expiresIn = 3600;
   }

   public MicrosoftOAuthToken() {
      this.createdAt = Instant.now();
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         MicrosoftOAuthToken that = (MicrosoftOAuthToken)o;
         return this.expiresIn == that.expiresIn && Objects.equals(this.accessToken, that.accessToken) && Objects.equals(this.refreshToken, that.refreshToken);
      } else {
         return false;
      }
   }

   public int hashCode() {
      int result = this.accessToken != null ? this.accessToken.hashCode() : 0;
      result = 31 * result + (this.refreshToken != null ? this.refreshToken.hashCode() : 0);
      return 31 * result + this.expiresIn;
   }

   public String getAccessToken() {
      return this.accessToken;
   }

   public String getRefreshToken() {
      return this.refreshToken;
   }

   public Instant calculateExpiryTime() {
      return this.createdAt.plusSeconds(this.expiresIn);
   }

   public boolean isExpired() {
      return Instant.now().isAfter(this.calculateExpiryTime());
   }

   public String toString() {
      return "MicrosoftOAuthToken{accessToken='"
         + this.accessToken
         + '\''
         + ", refreshToken='"
         + this.refreshToken
         + '\''
         + ", expiresIn="
         + this.expiresIn
         + ", createdAt="
         + this.createdAt
         + '}';
   }

   @Override
   public void validate() {
      Validatable.notNull(this.accessToken, "accessToken");
      Validatable.notNull(this.createdAt, "createdAt");
   }
}
