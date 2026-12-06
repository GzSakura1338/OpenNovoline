package cc.novoline.auth.minecraft.user.preq;

import cc.novoline.auth.minecraft.user.MinecraftAuthenticationException;

public class MinecraftProfileRequestException extends MinecraftAuthenticationException {
   public MinecraftProfileRequestException(Throwable cause) {
      super(cause);
   }

   @Override
   public String getShortKey() {
      return "minecraft_profile_request";
   }
}
