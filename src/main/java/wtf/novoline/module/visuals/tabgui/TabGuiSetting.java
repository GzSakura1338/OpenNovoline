package wtf.novoline.module.visuals.tabgui;

import java.awt.Color;
import java.text.DecimalFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.RenderUtils;

public final class TabGuiSetting {
   private final TabGuiModuleList tabGuiModuleList;
   private String text;
   private float floatValue = 0.0F;

   public TabGuiSetting(TabGuiModuleList tabGuiModuleList, String text) {
      this.text = text;
      this.tabGuiModuleList = tabGuiModuleList;
   }

   public TabGuiSetting(TabGuiModuleList tabGuiModuleList) {
      this.tabGuiModuleList = tabGuiModuleList;
   }

   public String getText() {
      return this.text;
   }

   public void run() {
      float f = this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getY()
         + this.tabGuiModuleList.getList().indexOf(this) * this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getRowHeight();
      float f2 = f + this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getRowHeight();
      double d = Minecraft.getMinecraft().getRightClickDelayTimer() / 13;
      int n = this.getTabGuiModuleList().getTabGuiModule().getTabGuiCategory().getTabGUI().getWidth()
         + this.getTabGuiModuleList().getTabGuiModule().getNumber();
      if (this.isEnabled()) {
         if (this.floatValue < 3.0F) {
            this.floatValue = (float)MathHelper.clamp_double(this.floatValue + 3.0 / d, 0.0, 3.0);
         }
      } else if (this.floatValue > 0.0F) {
         this.floatValue = (float)MathHelper.clamp_double(this.floatValue - 3.0 / d, 0.0, 3.0);
      }

      switch (TabGuiSetting.SwitchMap1.$SwitchMap$wtf$novoline$module$setting$SettingType[this.tabGuiModuleList
         .getModuleSetting()
         .getSettingType()
         .ordinal()]) {
         case 1:
            double snappedValue = this.tabGuiModuleList.getModuleSetting().getSnappedValue();
            double d3 = (int)(snappedValue * 100.0) / 100.0;
            String string;
            if (d3 % 1.0 == 0.0) {
               string = new DecimalFormat("0.##").format(d3);
            } else {
               string = d3 + "";
            }

            this.getTabGuiModuleList()
               .getTabGuiModule()
               .getTabGuiCategory()
               .getTabGUI()
               .drawString(
                  string,
                  n + this.tabGuiModuleList.getNumber() + 29.5,
                  f + this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getRowHeight(20) * 0.3,
                  -1
               );
            break;
         case 2:
            if (this.isEnabled()) {
               long l = 0L;

               for (int i = (int)f + 1; i < f2 - 2.0F; i++) {
                  RenderUtils.drawRect(
                     (double)(n + this.tabGuiModuleList.getNumber() + 28),
                     (double)i,
                     n + this.tabGuiModuleList.getNumber() + 29.5,
                     (double)(i + 1),
                     Colors.getHudColor(l)
                  );
                  l -= 120L;
               }
            }

            this.getTabGuiModuleList()
               .getTabGuiModule()
               .getTabGuiCategory()
               .getTabGUI()
               .drawString(
                  this.text,
                  n + this.tabGuiModuleList.getNumber() + 31,
                  f + this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getRowHeight(20) * 0.3,
                  this.tabGuiModuleList.getModuleSetting().getMode().equalsIgnoreCase(this.text) ? -1 : new Color(163, 163, 163, 255).getRGB()
               );
            break;
         case 3:
            if (this.isEnabled()) {
               long l2 = 0L;

               for (int j = (int)f + 1; j < f2 - 2.0F; j++) {
                  RenderUtils.drawRect(
                     (double)(n + this.tabGuiModuleList.getNumber() + 28),
                     (double)j,
                     n + this.tabGuiModuleList.getNumber() + 29.5,
                     (double)(j + 1),
                     Colors.getHudColor(l2)
                  );
                  l2 -= 120L;
               }
            }

            this.getTabGuiModuleList()
               .getTabGuiModule()
               .getTabGuiCategory()
               .getTabGUI()
               .drawString(
                  this.text,
                  n + this.tabGuiModuleList.getNumber() + 31,
                  f + this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getRowHeight(20) * 0.3,
                  this.tabGuiModuleList.getModuleSetting().getMultiSelectValue().contains(this.text) ? -1 : new Color(163, 163, 163, 255).getRGB()
               );
      }
   }

   public int getNumber() {
      int n = 0;
      boolean flag = false;
      switch (TabGuiSetting.SwitchMap1.$SwitchMap$wtf$novoline$module$setting$SettingType[this.tabGuiModuleList
         .getModuleSetting()
         .getSettingType()
         .ordinal()]) {
         case 1:
            double snappedValue = this.tabGuiModuleList.getModuleSetting().getSnappedValue();
            double d = (int)(snappedValue * 100.0) / 100.0;
            String string;
            if (d % 1.0 == 0.0) {
               string = new DecimalFormat("0.##").format(d);
            } else {
               string = d + "";
            }

            return this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getStringWidth(string);
         case 2:
            for (String string2 : this.tabGuiModuleList.getModuleSetting().getModeValue2().getList()) {
               if (this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getStringWidth(string2) > n) {
                  n = this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getStringWidth(string2);
               }
            }
            break;
         case 3:
            for (String string3 : this.tabGuiModuleList.getModuleSetting().getMultiSelectValue().getAcceptableValues()) {
               if (this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getStringWidth(string3) > n) {
                  n = this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getStringWidth(string3);
               }
            }
      }

      return n;
   }

   public TabGuiModuleList getTabGuiModuleList() {
      return this.tabGuiModuleList;
   }

   public boolean isEnabled() {
      return this.tabGuiModuleList.getList().indexOf(this) == this.tabGuiModuleList.getTabGuiModule().getTabGuiCategory().getTabGUI().getSelectedOption();
   }

   public static class SwitchMap1 {
      public static final int[] $SwitchMap$wtf$novoline$module$setting$SettingType = new int[SettingType.values().length];

      static {
         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.SLIDER.ordinal()] = 1;
         } catch (NoSuchFieldError noSuchFieldError) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.COMBOBOX.ordinal()] = 2;
         } catch (NoSuchFieldError noSuchFieldError2) {
         }

         try {
            $SwitchMap$wtf$novoline$module$setting$SettingType[SettingType.SELECTBOX.ordinal()] = 3;
         } catch (NoSuchFieldError noSuchFieldError3) {
         }
      }
   }
}
