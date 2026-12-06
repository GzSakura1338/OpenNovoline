package wtf.novoline.gui.dashboard;

import java.awt.Color;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.FontFamily;
import wtf.novoline.utils.render.RenderUtils;

public class ConfigEntry {
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private int intValue = -1;
   public String text;
   private boolean flag;
   private double doubleValue4;

   public void setNumber(int n) {
      this.intValue = n;
   }

   public double getAmount() {
      return this.doubleValue3;
   }

   public void handleFontFamily(FontFamily fontFamily, int n, int n2, double d, double d2, int n3, int n4) {
      this.doubleValue = d;
      this.doubleValue2 = d2;
      RenderUtils.drawRect(d, d2, d + this.doubleValue3, d2 + this.doubleValue4, this.checkNumber(n, n2) ? n4 : n3);
      RenderUtils.drawRect(d + 1.0, d2 + 1.0, d + this.doubleValue3 - 1.0, d2 + this.doubleValue4 - 1.0, n3);
      CustomFontRenderer customFontRenderer = fontFamily.ofSize(17);
      Color color = new Color(this.intValue);
      int n5 = this.flag ? color.getRGB() : color.darker().darker().getRGB();
      customFontRenderer.drawString(
         this.text,
         d + this.doubleValue3 / 2.0 - customFontRenderer.getStringWidth(this.text) / 2 - (this.text.equals("D") ? 0.5 : 0.0),
         d2 + 0.5 + this.doubleValue4 / 2.0 - customFontRenderer.getHeight() / 2,
         n5,
         true
      );
   }

   public boolean isEnabled() {
      return this.flag;
   }

   public void handleNumber(int n, int n2, int n3) {
      if (n3 == 0 && this.checkNumber(n, n2)) {
         this.flag = !this.flag;
      }
   }

   public void handleFontFamily(FontFamily fontFamily, int n, int n2, double d, double d2) {
      this.doubleValue = d;
      this.doubleValue2 = d2;
      RenderUtils.drawRect(
         d,
         d2,
         d + this.doubleValue3,
         d2 + this.doubleValue4,
         this.checkNumber(n, n2) ? new Color(60, 60, 60).getRGB() : new Color(54, 54, 54).getRGB()
      );
      RenderUtils.drawRect(d + 1.0, d2 + 1.0, d + this.doubleValue3 - 1.0, d2 + this.doubleValue4 - 1.0, new Color(50, 50, 50).getRGB());
      CustomFontRenderer customFontRenderer = fontFamily.ofSize(17);
      Color color = new Color(this.intValue);
      int n3 = this.flag ? color.getRGB() : color.darker().darker().getRGB();
      customFontRenderer.drawString(
         this.text,
         d + this.doubleValue3 / 2.0 - customFontRenderer.getStringWidth(this.text) / 2 - (this.text.equals("D") ? 0.5 : 0.0),
         d2 + 0.5 + this.doubleValue4 / 2.0 - customFontRenderer.getHeight() / 2,
         n3,
         true
      );
   }

   public ConfigEntry(String text, double doubleValue3, double doubleValue4, boolean flag) {
      this.text = text;
      this.doubleValue3 = doubleValue3;
      this.doubleValue4 = doubleValue4;
      this.flag = flag;
   }

   public double getAmount2() {
      return this.doubleValue4;
   }

   public boolean checkNumber(int n, int n2) {
      return n >= this.doubleValue
         && n <= this.doubleValue + this.doubleValue3
         && n2 >= this.doubleValue2
         && n2 <= this.doubleValue2 + this.doubleValue4;
   }
}
