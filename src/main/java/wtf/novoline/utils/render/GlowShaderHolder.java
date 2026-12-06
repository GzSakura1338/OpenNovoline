package wtf.novoline.utils.render;

public enum GlowShaderHolder {
   INSTANCE;

   private final GlowShader glowShader = new GlowShader();

   public static GlowShader get(GlowShaderHolder glowShaderHolder) {
      return glowShaderHolder.glowShader;
   }
}
