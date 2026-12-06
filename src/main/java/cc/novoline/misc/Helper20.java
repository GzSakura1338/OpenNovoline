package cc.novoline.misc;

import org.lwjgl.opengl.GL11;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.IconFont2Font;

public class Helper20 {
   private CustomFontRenderer customFontRenderer = IconFont2Font.FAMILY.ofSize(93);
   private double doubleValue;
   private double doubleValue2;
   private String text;

   public boolean checkNumber(int n, int n2) {
      return n > this.doubleValue
         && n <= this.doubleValue + this.customFontRenderer.getStringWidth(this.text)
         && n2 > this.doubleValue2
         && n2 <= this.doubleValue2 + this.customFontRenderer.getHeight();
   }

   public void setAmount3(double d) {
      this.doubleValue2 = d;
   }

   public void setAmount2(double d) {
      this.doubleValue = d;
   }

   public Helper20(String text, double doubleValue, double doubleValue2) {
      this.text = text;
      this.doubleValue = doubleValue;
      this.doubleValue2 = doubleValue2;
   }

   public void setAmount(double d) {
      GL11.glScaled(d, d, d);
      double d2 = this.doubleValue * (1.0 / d);
      double d3 = this.doubleValue2 * (1.0 / d);
      d2 -= this.customFontRenderer.getStringWidth(this.text) / 2;
      d3 -= this.customFontRenderer.getHeight() / 2;
      this.customFontRenderer.drawString(this.text, d2, d3, 16777215, true);
      GL11.glScaled(1.0 / d, 1.0 / d, 1.0 / d);
   }
}
