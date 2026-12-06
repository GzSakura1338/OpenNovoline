package cc.novoline.auth.minecraft.user.xb.auth;

import cc.novoline.auth.minecraft.user.MinecraftAuthenticationException;

public class XboxLiveAuthenticationException extends MinecraftAuthenticationException {
   public XboxLiveAuthenticationException(Throwable cause) {
      super(cause);
   }

   @Override
   public String getShortKey() {
      return "xbox_live_authentication";
   }
}
