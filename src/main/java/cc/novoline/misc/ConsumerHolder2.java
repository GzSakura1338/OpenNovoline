package cc.novoline.misc;

import java.awt.Color;
import java.util.Arrays;
import java.util.function.Consumer;
import wtf.novoline.font.SfBold18;
import wtf.novoline.gui.FontFilter;
import wtf.novoline.utils.render.RenderUtils;

public class ConsumerHolder2 {
   private double doubleValue;
   private double doubleValue2;
   private int intValue;
   private Consumer<String> consumer;
   private double doubleValue3;
   private boolean flag;
   private FontFilter fontFilter = FontFilter.ALL;
   private String text;
   private double doubleValue4;

   public void handleAmount(double d, double d2, double d3, double d4, int n, int n2) {
      this.handleAmount(d, d2, d3, d4);
      RenderUtils.drawRect(
         d,
         d2,
         d + d3,
         d2 + d4,
         !this.checkNumber(n, n2) && !this.flag ? new Color(45, 45, 45, 150).getRGB() : new Color(255, 255, 255, 150).getRGB()
      );
      RenderUtils.drawRect(d + 0.5, d2 + 0.5, d + d3 - 0.5, d2 + d4 - 0.5, new Color(33, 33, 33).getRGB());
      SfBold18.FONT.drawCenteredString(this.fontFilter.getText(), (float)(d + d3 / 2.0) + 3.0F, (float)(d2 + d4 / 2.0 - 3.0), -1, false);
   }

   public void handleAmount(double d, double d2, double d3, double d4) {
      this.doubleValue2 = d;
      this.doubleValue = d2;
      this.doubleValue4 = d3;
      this.doubleValue3 = d4;
   }

   public void setState(boolean flag) {
      this.flag = flag;
   }

   public FontFilter getFontFilter() {
      return this.fontFilter;
   }

   public void handleNumber(int n, int n2, int n3) {
      if (this.checkNumber(n2, n3) && n == 0) {
         this.intValue++;
         this.fontFilter = (FontFilter)Arrays.asList(FontFilter.values()).get(this.intValue % FontFilter.values().length);
         this.consumer.accept(this.fontFilter.getText());
      }
   }

   public boolean checkNumber(int n, int n2) {
      return n >= this.doubleValue2
         && n2 >= this.doubleValue
         && n <= this.doubleValue2 + this.doubleValue4
         && n2 <= this.doubleValue + this.doubleValue3;
   }

   public ConsumerHolder2(String text, Consumer<String> consumer) {
      this.intValue = 0;
      this.text = text;
      this.consumer = consumer;
   }
}
