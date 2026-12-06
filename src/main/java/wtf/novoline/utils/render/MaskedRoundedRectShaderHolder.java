package wtf.novoline.utils.render;

public enum MaskedRoundedRectShaderHolder {
   INSTANCE;

   private final MaskedRoundedRectShader maskedRoundedRectShader = new MaskedRoundedRectShader();

   public static MaskedRoundedRectShader get(MaskedRoundedRectShaderHolder maskedRoundedRectShaderHolder) {
      return maskedRoundedRectShaderHolder.maskedRoundedRectShader;
   }
}
