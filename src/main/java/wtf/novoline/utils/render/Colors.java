package wtf.novoline.utils.render;

import java.awt.Color;
import net.minecraft.util.MathHelper;
import wtf.novoline.module.value.StringValue;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.module.Modules;

public enum Colors {
   BLACK(-16711423),
   BLUE(-12028161),
   DARKBLUE(-12621684),
   GREEN(-9830551),
   DARKGREEN(-9320847),
   WHITE(-65794),
   AQUA(-7820064),
   DARKAQUA(-12621684),
   GREY(-9868951),
   DARKGREY(-14342875),
   RED(-65536),
   DARKRED(-8388608),
   ORANGE(-29696),
   DARKORANGE(-2263808),
   YELLOW(-256),
   DARKYELLOW(-2702025),
   MAGENTA(-18751),
   DARKMAGENTA(-2252579);

   private static final double CONSTANT_0_7 = 0.7;
   private final int color;

   public static int blend(int[] nArray, double d) {
      int n = nArray.length;
      if (d == 1.0) {
         return nArray[0];
      } else if (d == 0.0) {
         return nArray[n - 1];
      } else {
         double d2 = Math.max(0.0, (1.0 - d) * (n - 1));
         int n2 = (int)d2;
         return pingPong(nArray[n2], nArray[n2 + 1], d2 - n2);
      }
   }

   public static int fade(int n, int n2, long l, long l2, double d) {
      return pingPong(n, n2, (System.currentTimeMillis() + l) % l2 / d);
   }

   public static int pingPong(int n, int n2, double d) {
      if (d > 1.0) {
         d = 1.0 - d % 1.0;
      }

      return interpolate(n, n2, d);
   }

   public static int getHudColor(long l) {
      HUD module = Modules.HUD.getModule();
      StringValue colorEffect = module.getColorEffect();
      if (colorEffect.checkText2("Static")) {
         return module.getColor().getValue();
      } else if (colorEffect.checkText2("Brightness")) {
         return hudBrightness(l);
      } else if (colorEffect.checkText2("Breath")) {
         return breath(module.getColor().getValue());
      } else if (colorEffect.checkText2("Fade")) {
         return fade(module.getFadeBeginColor().getValue(), module.getFadeEndColor().getValue(), l);
      } else if (colorEffect.checkText2("Rainbow")) {
         float[] fArray = module.getColor().toHsb();
         return rainbow(l, fArray[1], fArray[2]);
      } else {
         return WHITE.color;
      }
   }

   public static int darker(int n) {
      Color color = new Color(n);
      return new Color(
            Math.max((int)(color.getRed() * 0.7), 0), Math.max((int)(color.getGreen() * 0.7), 0), Math.max((int)(color.getBlue() * 0.7), 0), color.getAlpha()
         )
         .getRGB();
   }

   public static Color getHudAwtColor(long l) {
      return new Color(getHudColor(l));
   }

   public int getDarker() {
      return darker(this.color);
   }

   public static int hudRainbow(long l) {
      float[] fArray = Modules.HUD.<HUD>getModule().getColor().toHsb();
      double d = Math.ceil((System.currentTimeMillis() + l) / 11L);
      d %= 360.0;
      return Color.getHSBColor((float)d / 360.0F, fArray[1], fArray[2]).getRGB();
   }

   public static int rainbow(long l, float f, float f2) {
      double d = Math.ceil((System.currentTimeMillis() + l) / 16L);
      d %= 360.0;
      return Color.getHSBColor((float)d / 360.0F, f, f2).getRGB();
   }

   public static int hudBrightness(long l) {
      float[] fArray = Modules.HUD.<HUD>getModule().getColor().toHsb();
      Color color = Color.getHSBColor(fArray[0], fArray[1], 1.0F);
      Color color3 = Color.getHSBColor(fArray[0], fArray[1], 0.455F);
      return fade(color.getRGB(), color3.getRGB(), l, 2400L, 1200.0);
   }

   public int brighterBy(double d) {
      return brighter(this.color, d);
   }

   public static int darker(int n, double d) {
      Color color = new Color(n);
      return new Color(
            Math.max((int)(color.getRed() * d), 0), Math.max((int)(color.getGreen() * d), 0), Math.max((int)(color.getBlue() * d), 0), color.getAlpha()
         )
         .getRGB();
   }

   public static int brighter(int n, double d) {
      Color color = new Color(n);
      return new Color(
            Math.min((int)(color.getRed() / d), 255),
            Math.min((int)(color.getGreen() / d), 255),
            Math.min((int)(color.getBlue() / d), 255),
            color.getAlpha()
         )
         .getRGB();
   }

   public int getColor() {
      return this.color;
   }

   public int darkerBy(double d) {
      return darker(this.color, d);
   }

   public static int interpolate(int n, int n2, double d) {
      double d2 = 1.0 - d;
      int n3 = (int)((n >> 16 & 0xFF) * d2 + (n2 >> 16 & 0xFF) * d);
      int n4 = (int)((n >> 8 & 0xFF) * d2 + (n2 >> 8 & 0xFF) * d);
      int n5 = (int)((n & 0xFF) * d2 + (n2 & 0xFF) * d);
      int n6 = (int)((n >> 24 & 0xFF) * d2 + (n2 >> 24 & 0xFF) * d);
      return (n6 & 0xFF) << 24 | (n3 & 0xFF) << 16 | (n4 & 0xFF) << 8 | n5 & 0xFF;
   }

   private Colors(int color) {
      this.color = color;
   }

   public static int rgba(int n, int n2, int n3, int n4) {
      int n5 = MathHelper.clamp_int(n4, 0, 255) << 24;
      n5 |= MathHelper.clamp_int(n, 0, 255) << 16;
      n5 |= MathHelper.clamp_int(n2, 0, 255) << 8;
      return n5 | MathHelper.clamp_int(n3, 0, 255);
   }

   public static int fade(int n, int n2, long l) {
      return pingPong(n, n2, (System.currentTimeMillis() + l) % 4000L / 2000.0);
   }

   public int getBrighter() {
      return brighter(this.color);
   }

   public static int withAlpha(int n, int n2) {
      Color color = new Color(n);
      return rgba(color.getRed(), color.getGreen(), color.getBlue(), n2);
   }

   public static int breath(int n) {
      Color color = new Color(n);
      float[] fArray = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), new float[3]);
      Color color3 = Color.getHSBColor(fArray[0], fArray[1], 1.0F);
      Color color4 = Color.getHSBColor(fArray[0], fArray[1], 0.455F);
      return fade(color3.getRGB(), color4.getRGB(), 0L, 2400L, 1200.0);
   }

   public static int brighter(int n) {
      Color color = new Color(n);
      return new Color(
            Math.min((int)(color.getRed() / 0.7), 255), Math.min((int)(color.getGreen() / 0.7), 255), Math.min((int)(color.getBlue() / 0.7), 255), color.getAlpha()
         )
         .getRGB();
   }
}
