package wtf.novoline.gui.component;

import java.awt.Color;
import java.util.function.Consumer;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.gui.clickgui.ClickGuiScreen;
import wtf.novoline.utils.render.RenderUtils;

public class ActionButton {
   public Consumer<String> action;
   private double doubleValue;
   private double doubleValue2;
   public String label;
   private double doubleValue3;
   private double doubleValue4;

   public ActionButton(String label, Consumer<String> action, double doubleValue4, double doubleValue) {
      this.label = label;
      this.action = action;
      this.doubleValue4 = doubleValue4;
      this.doubleValue = doubleValue;
   }

   public void handleClickGuiScreen(ClickGuiScreen clickGuiScreen, int n, int n2, double d, double d2, int n3, int n4) {
      this.doubleValue3 = d;
      this.doubleValue2 = d2;
      RenderUtils.drawRect(d, d2, d + this.doubleValue4, d2 + this.doubleValue, this.checkNumber(n, n2) ? n4 : n3);
      RenderUtils.drawRect(d + 1.0, d2 + 1.0, d + this.doubleValue4 - 1.0, d2 + this.doubleValue - 1.0, n3);
      CustomFontRenderer customFontRenderer = SfMediumFont.FAMILY.ofSize(17);
      clickGuiScreen.handleCustomFontRenderer2(
         customFontRenderer,
         this.label,
         d + this.doubleValue4 / 2.0 - customFontRenderer.getStringWidth(this.label) / 2,
         d2 + 0.5 + this.doubleValue / 2.0 - customFontRenderer.getHeight() / 2,
         -1,
         true
      );
   }

   public void handleClickGuiScreen(ClickGuiScreen clickGuiScreen, int n, int n2, double d, double d2) {
      this.doubleValue3 = d;
      this.doubleValue2 = d2;
      RenderUtils.drawRect(
         d,
         d2,
         d + this.doubleValue4,
         d2 + this.doubleValue,
         this.checkNumber(n, n2) ? new Color(60, 60, 60).getRGB() : new Color(54, 54, 54).getRGB()
      );
      RenderUtils.drawRect(d + 1.0, d2 + 1.0, d + this.doubleValue4 - 1.0, d2 + this.doubleValue - 1.0, new Color(50, 50, 50).getRGB());
      CustomFontRenderer customFontRenderer = SfMediumFont.FAMILY.ofSize(17);
      clickGuiScreen.handleCustomFontRenderer2(
         customFontRenderer,
         this.label,
         d + this.doubleValue4 / 2.0 - customFontRenderer.getStringWidth(this.label) / 2,
         d2 + 0.5 + this.doubleValue / 2.0 - customFontRenderer.getHeight() / 2,
         -1,
         true
      );
   }

   public boolean checkNumber(int n, int n2) {
      return n >= this.doubleValue3
         && n <= this.doubleValue3 + this.doubleValue4
         && n2 >= this.doubleValue2
         && n2 <= this.doubleValue2 + this.doubleValue;
   }

   public void handleNumber(int n, int n2, int n3) {
      if (n3 == 0 && this.checkNumber(n, n2)) {
         this.action.accept("");
      }
   }
}
