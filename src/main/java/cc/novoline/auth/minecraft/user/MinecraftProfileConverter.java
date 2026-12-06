package cc.novoline.auth.minecraft.user;

import cc.novoline.auth.minecraft.user.mcsauth.MinecraftServicesToken;
import cc.novoline.auth.minecraft.user.preq.MinecraftOAuthProfile;

public class MinecraftProfileConverter {
   public MinecraftUser convertToMinecraftUser(MicrosoftOAuthToken microsoftToken, MinecraftServicesToken minecraftToken, MinecraftOAuthProfile profile) throws MinecraftProfileConversionException {
      try {
         return new MinecraftUser(profile, microsoftToken, minecraftToken);
      } catch (RuntimeException runtimeException) {
         throw new MinecraftProfileConversionException(runtimeException);
      }
   }
}
