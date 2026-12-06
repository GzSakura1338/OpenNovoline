package cc.novoline.auth.minecraft.user;

public class MinecraftProfileConversionException extends MinecraftAuthenticationException {
   public MinecraftProfileConversionException(Throwable cause) {
      super(cause);
   }

   @Override
   public String getShortKey() {
      return "minecraft_profile_conversion";
   }
}
