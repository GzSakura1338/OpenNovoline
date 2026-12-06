package wtf.novoline.module.visuals.hud;

import wtf.novoline.module.visuals.HUD;
import wtf.novoline.module.visuals.hud.KeystrokeKey;
import wtf.novoline.utils.Stopwatch;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.RenderUtils;

public class KeystrokeRipple {
   private int alpha;
   public final KeystrokeKey keystrokeKey;
   private int startAlpha;
   private Stopwatch growStopwatch;
   private Stopwatch fadeStopwatch;

   public static int alphaOf(KeystrokeRipple helper47) {
      return helper47.alpha;
   }

   public KeystrokeRipple(KeystrokeKey keystrokeKey, int intValue2) {
      this.keystrokeKey = keystrokeKey;
      this.startAlpha = intValue2;
      this.growStopwatch = new Stopwatch();
      this.fadeStopwatch = new Stopwatch();
   }

   public void draw(double d, double d2, int n) {
      this.alpha = (int)(this.startAlpha - this.fadeStopwatch.progress(700L, HUD.keyStrokesAlphaOf(this.keystrokeKey.hUD).getValue().intValue()));
      RenderUtils.drawFilledCircle(d, d2, this.growStopwatch.progress(500L, 32.0), Colors.withAlpha(n, this.alpha));
   }
}
