package cc.novoline.auth.minecraft.user.mcsauth;

import cc.novoline.auth.minecraft.user.MinecraftAuthenticationException;

public class MinecraftServicesAuthenticationException extends MinecraftAuthenticationException {
   public MinecraftServicesAuthenticationException(Throwable cause) {
      super(cause);
   }

   @Override
   public String getShortKey() {
      return "minecraft_services_auth";
   }
}
