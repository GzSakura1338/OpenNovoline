package wtf.novoline.gui.clickgui;

import java.awt.Color;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.module.Modules;
import wtf.novoline.script.Script;
import wtf.novoline.utils.render.RenderUtils;

public class ScriptEntry {
   private float floatValue = 0.0F;
   private double doubleValue;
   private boolean flag;
   private double doubleValue2;
   private Script script;

   public boolean checkNumber(int n, int n2) {
      return n > this.doubleValue2 && n < this.doubleValue2 + 120.0 && n2 > this.doubleValue && n2 < this.doubleValue + 20.0;
   }

   public void handleNumber(int n, int n2, int n3) {
      if (this.checkNumber(n, n2)) {
         this.flag = true;
      } else if (this.flag) {
         this.flag = false;
      }
   }

   public boolean isEnabled() {
      return this.flag;
   }

   public void handleClickGuiScreen(ClickGuiScreen clickGuiScreen, int n, int n2, double d, double d2, Color color) {
      this.doubleValue2 = d;
      this.doubleValue = d2;
      if (this.checkNumber(n, n2)) {
         if (this.floatValue < 1.0F) {
            this.floatValue = this.floatValue + (1.0F - this.floatValue) * 0.1F;
         }
      } else if (this.floatValue > 0.0F) {
         this.floatValue = this.floatValue - this.floatValue * 0.1F;
      }

      if (this.flag) {
         this.floatValue = 1.0F;
      }

      ClickGUI module = Modules.CLICKGUI.getModule();
      if (module.getDropdownDesign().checkText2("Basic")) {
         RenderUtils.drawRect(
            d, d2, d + 130.0, d2 + 20.0, new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(this.floatValue * 150.0F)).getRGB()
         );
         clickGuiScreen.handleCustomFontRenderer2(SfMediumFont.FAMILY.ofSize(20), this.script.getName(), d + 6.0, d2 + 6.5, -1, true);
      } else {
         RenderUtils.drawRect(d, d2, d + 130.0, d2 + 20.0, new Color(0, 0, 0, (int)(this.floatValue * 60.0F)).getRGB());
         clickGuiScreen.handleCustomFontRenderer2(
            SfMediumFont.FAMILY.ofSize(20),
            this.script.getName(),
            d + 6.0,
            d2 + 6.5,
            !this.checkNumber(n, n2) && !this.flag ? -1 : color.getRGB(),
            true
         );
      }
   }

   public ScriptEntry(Script script) {
      this.script = script;
   }

   public Script getScript() {
      return this.script;
   }
}
