package cc.novoline.auth.minecraft.user.oauth.exchange;

import cc.novoline.auth.minecraft.user.MinecraftAuthenticationException;

public class MicrosoftOAuthCodeExchangeException extends MinecraftAuthenticationException {
   public MicrosoftOAuthCodeExchangeException(Throwable cause) {
      super(cause);
   }

   @Override
   public String getShortKey() {
      return "microsoft_oauth_code_exchange";
   }
}
