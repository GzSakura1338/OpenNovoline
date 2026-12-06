package cc.novoline.synthetic;

import wtf.novoline.utils.render.RoundedRectShader;

public class AnimationRenderCall {
   public static void handleRoundedRectShader(
      RoundedRectShader roundedRectShader, double d, double d2, double d3, double d4, double d5, double d6, float f, Runnable runnable, float f2
   ) {
      roundedRectShader.draw(d, d2, d3, d4, d5, d6, f, runnable, f2);
   }

   public static void handleRoundedRectShader(
      RoundedRectShader roundedRectShader, double d, double d2, double d3, double d4, double d5, double d6, float f, float[] fArray, Runnable runnable
   ) {
      roundedRectShader.draw(d, d2, d3, d4, d5, d6, f, fArray, runnable);
   }
}
