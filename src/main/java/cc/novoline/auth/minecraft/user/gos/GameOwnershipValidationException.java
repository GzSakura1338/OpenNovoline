package cc.novoline.auth.minecraft.user.gos;

import cc.novoline.auth.minecraft.user.MinecraftAuthenticationException;

public class GameOwnershipValidationException extends MinecraftAuthenticationException {
   private final boolean isKnownNotToOwn;

   public GameOwnershipValidationException(Throwable cause) {
      super(cause);
      this.isKnownNotToOwn = false;
   }

   public GameOwnershipValidationException(String message) {
      super(message);
      this.isKnownNotToOwn = true;
   }

   public boolean isKnownNotToOwn() {
      return this.isKnownNotToOwn;
   }

   @Override
   public String getShortKey() {
      return "game_ownership";
   }
}
