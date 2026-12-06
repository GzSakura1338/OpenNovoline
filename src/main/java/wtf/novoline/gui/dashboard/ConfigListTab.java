package wtf.novoline.gui.dashboard;

import java.awt.Color;
import wtf.novoline.command.ConfigsCommand;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.Novoline;
import wtf.novoline.font.ConfigIconsFont;
import wtf.novoline.font.SfMediumFont;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.RenderUtils;

public class ConfigListTab {
   private ConfigList configList;
   public float floatValue = 0.0F;
   private String text;
   private double doubleValue;
   private double doubleValue2;
   private boolean flag;

   public ConfigList getConfigList() {
      return this.configList;
   }

   public String getText() {
      return this.text;
   }

   public void handleNumber(int n, int n2, double d, double d2, Color color) {
      this.doubleValue2 = d;
      this.doubleValue = d2;
      if (this.checkNumber(n, n2) && this.floatValue < 1.0F) {
         this.floatValue = Math.min(1.0F, this.floatValue + (1.0F - this.floatValue) * 0.15F);
      } else if (!this.checkNumber(n, n2) && this.floatValue > 0.0F) {
         this.floatValue = Math.max(0.0F, this.floatValue + -this.floatValue * 0.15F);
      }

      if (this.flag) {
         this.floatValue = 1.0F;
      }

      ClickGUI module = Modules.CLICKGUI.getModule();
      if (module.getDropdownDesign().checkText2("Basic")) {
         RenderUtils.drawRect(
            d, d2, d + 130.0, d2 + 20.0, new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(this.floatValue * 150.0F)).getRGB()
         );
         this.configList.getClickGuiScreen().handleCustomFontRenderer2(SfMediumFont.FAMILY.ofSize(20), this.text, d + 6.0, d2 + 6.5, -1, true);
      } else {
         RenderUtils.drawRect(d, d2, d + 130.0, d2 + 20.0, new Color(0, 0, 0, (int)(this.floatValue * 60.0F)).getRGB());
         this.configList
            .getClickGuiScreen()
            .handleCustomFontRenderer2(
               SfMediumFont.FAMILY.ofSize(20), this.text, d + 6.0, d2 + 6.5, this.checkNumber(n, n2) ? color.getRGB() : -1, true
            );
      }

      boolean flag = n >= d + 110.0 && n <= d + 122.0 && n2 >= d2 + 3.0 && n2 <= d2 + 17.0;
      boolean flag3 = n >= d + 100.0 && n < d + 110.0 && n2 >= d2 + 3.0 && n2 <= d2 + 17.0;
      this.configList
         .getClickGuiScreen()
         .handleCustomFontRenderer2(
            ConfigIconsFont.FAMILY.ofSize(22),
            "A",
            (float)d + 113.0F,
            (float)(d2 + 8.0),
            flag ? new Color(230, 230, 230, 200).getRGB() : new Color(120, 120, 120).getRGB(),
            false
         );
      this.configList
         .getClickGuiScreen()
         .handleCustomFontRenderer2(
            ConfigIconsFont.FAMILY.ofSize(22),
            "B",
            (float)d + 100.0F,
            (float)(d2 + 8.0),
            flag3 ? new Color(230, 230, 230, 200).getRGB() : new Color(120, 120, 120).getRGB(),
            false
         );
   }

   public boolean checkNumber(int n, int n2) {
      return n > this.doubleValue2 && n < this.doubleValue2 + 125.0 && n2 > this.doubleValue && n2 < this.doubleValue + 20.0;
   }

   public boolean isEnabled() {
      return this.flag;
   }

   public ConfigListTab(String text, ConfigList configList) {
      this.text = text;
      this.configList = configList;
   }

   public void handleNumber(int n, int n2, int n3) {
      if (n3 == 0) {
         if (this.checkNumber(n, n2)) {
            if (n < this.doubleValue2 + 100.0) {
               this.flag = true;
            } else if (n > this.doubleValue2 + 110.0) {
               ConfigsCommand.handleConfigManager2(Novoline.getInstance().getModuleManager().getConfigManager(), this.text);
               this.configList.reloadConfigs();
            }
         } else if (this.flag) {
            this.flag = false;
         }
      }
   }
}
