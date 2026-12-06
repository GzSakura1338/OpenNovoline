package wtf.novoline.gui.dashboard;

import java.awt.Color;
import wtf.novoline.font.ConfigIconsFont;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.gui.clickgui.ClickGuiScreen;

public class ConfigListItem {
   private double doubleValue;
   public boolean flag;
   public long longValue;
   public String text;
   public long longValue2;
   private double doubleValue2;
   public boolean flag2;
   public ConfigToolbar configToolbar;
   public String text2;

   public ConfigListItem(String text, String text2, long longValue2, long longValue, ConfigToolbar configToolbar) {
      this.text = text;
      this.text2 = text2;
      this.configToolbar = configToolbar;
      this.longValue = longValue;
      this.longValue2 = longValue2;
   }

   public void handleNumber(int n, int n2, int n3) {
      if (n3 == 0 && this.checkNumber(n, n2) && n > this.doubleValue + 100.0) {
      }
   }

   public long getNumber() {
      return this.longValue;
   }

   public long getNumber2() {
      return this.longValue2;
   }

   public boolean checkNumber(int n, int n2) {
      return n > this.doubleValue && n < this.doubleValue + 115.0 && n2 > this.doubleValue2 && n2 < this.doubleValue2 + 20.0;
   }

   public void handleClickGuiScreen(ClickGuiScreen clickGuiScreen, int n, int n2, double d, double d2) {
      this.doubleValue = d;
      this.doubleValue2 = d2;
      clickGuiScreen.handleCustomFontRenderer2(SfMediumFont.FAMILY.ofSize(20), this.text, d + 6.0, d2 + 6.5, -1, true);
      boolean flag = n >= d + 110.0 && n <= d + 120.0 && n2 >= d2 + 2.0 && n2 <= d2 + 16.0;
      clickGuiScreen.handleCustomFontRenderer2(
         ConfigIconsFont.FAMILY.ofSize(20),
         "D",
         (float)d + 111.0F,
         (float)(d2 + 8.0),
         flag ? new Color(230, 230, 230, 200).getRGB() : new Color(100, 100, 100, 255).getRGB(),
         false
      );
   }
}
