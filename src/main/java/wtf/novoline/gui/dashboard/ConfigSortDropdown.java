package wtf.novoline.gui.dashboard;

import java.awt.Color;
import java.util.Arrays;
import java.util.function.Consumer;
import wtf.novoline.font.SfBold18;
import wtf.novoline.utils.render.RenderUtils;

public class ConfigSortDropdown {
   private String text;
   private int intValue;
   private double doubleValue;
   private ConfigSortMode configSortMode = ConfigSortMode.MOST_RECENT;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private boolean flag;
   private Consumer<String> consumer;

   public void handleAmount(double d, double d2, double d3, double d4, int n, int n2, int n3, int n4) {
      this.handleAmount(d, d2, d3, d4);
      RenderUtils.drawRect(d, d2, d + d3, d2 + d4, n);
      RenderUtils.drawRect(d + 1.0, d2 + 1.0, d + d3 - 1.0, d2 + d4 - 1.0, n2);
      SfBold18.FONT
         .drawCenteredString(this.text + ": " + this.configSortMode.getText(), (float)(d + d3 / 2.0), (float)(d2 + d4 / 2.0 - 3.0), -1, false);
   }

   public ConfigSortMode getConfigSortMode() {
      return this.configSortMode;
   }

   public void setState(boolean flag) {
      this.flag = flag;
   }

   public ConfigSortDropdown(String text, Consumer<String> consumer) {
      this.intValue = 0;
      this.text = text;
      this.consumer = consumer;
   }

   public boolean checkNumber(int n, int n2) {
      return n >= this.doubleValue2
         && n2 >= this.doubleValue
         && n <= this.doubleValue2 + this.doubleValue3
         && n2 <= this.doubleValue + this.doubleValue4;
   }

   public void handleNumber(int n, int n2, int n3) {
      if (this.checkNumber(n2, n3) && n == 0) {
         this.intValue++;
         this.configSortMode = (ConfigSortMode)Arrays.asList(ConfigSortMode.values()).get(this.intValue % ConfigSortMode.values().length);
         this.consumer.accept(this.configSortMode.getText());
      }
   }

   public boolean isEnabled() {
      return this.flag;
   }

   public void handleAmount(double d, double d2, double d3, double d4, int n, int n2) {
      this.handleAmount(d, d2, d3, d4);
      RenderUtils.drawRect(
         d,
         d2,
         d + d3,
         d2 + d4,
         !this.checkNumber(n, n2) && !this.flag ? new Color(20, 20, 20, 150).getRGB() : new Color(255, 255, 255, 150).getRGB()
      );
      RenderUtils.drawRect(d + 0.5, d2 + 0.5, d + d3 - 0.5, d2 + d4 - 0.5, new Color(33, 33, 33).getRGB());
      SfBold18.FONT
         .drawCenteredString(this.text + ": " + this.configSortMode.getText(), (float)(d + d3 / 2.0), (float)(d2 + d4 / 2.0 - 3.0), -1, false);
   }

   public void handleAmount(double d, double d2, double d3, double d4) {
      this.doubleValue2 = d;
      this.doubleValue = d2;
      this.doubleValue3 = d3;
      this.doubleValue4 = d4;
   }
}
