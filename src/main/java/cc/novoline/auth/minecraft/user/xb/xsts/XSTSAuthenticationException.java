package cc.novoline.auth.minecraft.user.xb.xsts;

import cc.novoline.auth.minecraft.user.MinecraftAuthenticationException;

public class XSTSAuthenticationException extends MinecraftAuthenticationException {
   public XSTSAuthenticationException() {
   }

   public XSTSAuthenticationException(Throwable cause) {
      super(cause);
   }

   @Override
   public String getShortKey() {
      return "xsts_authentication";
   }
}
