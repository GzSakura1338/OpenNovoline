package wtf.novoline.utils.render;

public enum RoundedRectShaderHolder {
   INSTANCE;

   private final RoundedRectShader roundedRectShader = new RoundedRectShader();

   public static RoundedRectShader get(RoundedRectShaderHolder roundedRectShaderHolder) {
      return roundedRectShaderHolder.roundedRectShader;
   }
}
