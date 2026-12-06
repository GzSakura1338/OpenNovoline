package cc.novoline.auth.minecraft.user.mcsauth;

import cc.novoline.auth.minecraft.user.preq.Validatable;
import java.time.Instant;

public class MinecraftServicesToken implements Validatable {
   private final Instant createdAt;
   private String accessToken;
   private int expiresIn;

   public MinecraftServicesToken(String accessToken, int expiresIn) {
      this.accessToken = accessToken;
      this.createdAt = Instant.now();
      this.expiresIn = expiresIn;
   }

   public MinecraftServicesToken(String accessToken, Instant expiresAt) {
      this.accessToken = accessToken;
      this.createdAt = expiresAt.minusSeconds(3600L);
      this.expiresIn = 3600;
   }

   public MinecraftServicesToken() {
      this.createdAt = Instant.now();
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         MinecraftServicesToken that = (MinecraftServicesToken)o;
         return this.expiresIn == that.expiresIn && this.accessToken.equals(that.accessToken);
      } else {
         return false;
      }
   }

   public int hashCode() {
      int result = this.accessToken.hashCode();
      return 31 * result + this.expiresIn;
   }

   public String getAccessToken() {
      return this.accessToken;
   }

   public int getExpiresIn() {
      return this.expiresIn;
   }

   public Instant calculateExpiryTime() {
      return this.createdAt.plusSeconds(this.expiresIn);
   }

   public boolean isExpired() {
      return Instant.now().isAfter(this.calculateExpiryTime());
   }

   public String toString() {
      return "MinecraftServicesToken{accessToken='" + this.accessToken + '\'' + ", expiresIn=" + this.expiresIn + '}';
   }

   @Override
   public void validate() {
      Validatable.notEmpty(this.accessToken, "accessToken");
      Validatable.notNegative(this.expiresIn, "expiresIn");
   }
}
