package wtf.novoline.utils.render;

public enum RoundedBorderShaderHolder {
   INSTANCE;

   private final RoundedBorderShader roundedBorderShader = new RoundedBorderShader();

   public static RoundedBorderShader get(RoundedBorderShaderHolder roundedBorderShaderHolder) {
      return roundedBorderShaderHolder.roundedBorderShader;
   }
}
