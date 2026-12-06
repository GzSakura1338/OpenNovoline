package wtf.novoline.module.visuals.tabgui;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.RenderUtils;

public final class TabGuiModuleList {
   private final TabGuiModule tabGuiModule;
   private boolean flag;
   private float floatValue;
   private final ModuleSetting moduleSetting;
   private final List<TabGuiSetting> list = new ObjectArrayList<>();

   public void run() {
      float f = this.tabGuiModule.getTabGuiCategory().getTabGUI().getY()
         + this.tabGuiModule.getList().indexOf(this) * this.tabGuiModule.getTabGuiCategory().getTabGUI().getRowHeight();
      float f2 = f + this.tabGuiModule.getTabGuiCategory().getTabGUI().getRowHeight();
      double d = Minecraft.getMinecraft().getRightClickDelayTimer() / 13;
      if (this.isEnabled()) {
         if (this.floatValue < 3.0F) {
            this.floatValue = (float)MathHelper.clamp_double(this.floatValue + 3.0 / d, 0.0, 3.0);
         }
      } else if (this.floatValue > 0.0F) {
         this.floatValue = (float)MathHelper.clamp_double(this.floatValue - 3.0 / d, 0.0, 3.0);
      }

      int n = this.tabGuiModule.getTabGuiCategory().getTabGUI().getWidth() + this.tabGuiModule.getNumber();
      if (this.isEnabled()) {
         long l = 0L;

         for (int i = (int)f + 1; i < f2 - 2.0F; i++) {
            RenderUtils.drawRect(n + 17.5, (double)i, (double)(n + 19), (double)(i + 1), Colors.getHudColor(l));
            l -= 120L;
         }
      }

      this.tabGuiModule
         .getTabGuiCategory()
         .getTabGUI()
         .drawString(
            this.moduleSetting.getName(),
            n + this.floatValue + 18.0F,
            f
               + this.tabGuiModule.getTabGuiCategory().getTabGUI().getRowHeight(20) * 0.3
               - (10 - this.tabGuiModule.getTabGuiCategory().getTabGUI().getPadding()) * 0.2,
            this.moduleSetting.getSettingType() == SettingType.CHECKBOX
               ? (this.getModuleSetting().getBooleanValue().getValue() ? -1 : new Color(163, 163, 163, 255).getRGB())
               : -1
         );
      if (this.isEnabled2()) {
         TabGuiSetting tabGuiSetting = (TabGuiSetting)this.list.get(0);
         SettingType settingType = tabGuiSetting.getTabGuiModuleList().getModuleSetting().getSettingType();
         float f3 = this.tabGuiModule.getTabGuiCategory().getTabGUI().getY();
         float f4 = this.list.size() * this.tabGuiModule.getTabGuiCategory().getTabGUI().getRowHeight();
         if (settingType == SettingType.COMBOBOX) {
            float f5 = n + tabGuiSetting.getTabGuiModuleList().getNumber() + 27;
            float f6 = tabGuiSetting.getNumber() + 10;
            this.tabGuiModule.getTabGuiCategory().getTabGUI().drawBackground(f5, f3, f6, f4);
         } else if (settingType == SettingType.SELECTBOX) {
            float f7 = n + tabGuiSetting.getTabGuiModuleList().getNumber() + 27;
            float f8 = tabGuiSetting.getNumber() + 10;
            this.tabGuiModule.getTabGuiCategory().getTabGUI().drawBackground(f7, f3, f8, f4);
         } else if (settingType == SettingType.SLIDER) {
            float f9 = n + tabGuiSetting.getTabGuiModuleList().getNumber() + 27;
            float f10 = tabGuiSetting.getNumber() + 5.0F;
            this.tabGuiModule.getTabGuiCategory().getTabGUI().drawBackground(f9, f3, f10, f4);
         }

         this.list.forEach(TabGuiSetting::run);
      }
   }

   public ModuleSetting getModuleSetting() {
      return this.moduleSetting;
   }

   public void setState(boolean flag) {
      this.flag = flag;
   }

   public TabGuiModule getTabGuiModule() {
      return this.tabGuiModule;
   }

   public boolean isEnabled() {
      return this.tabGuiModule.getList().indexOf(this) == this.tabGuiModule.getTabGuiCategory().getTabGUI().getSelectedSetting();
   }

   public List<TabGuiSetting> getList() {
      return this.list;
   }

   public boolean isEnabled2() {
      return this.flag;
   }

   public int getNumber() {
      return ModuleSettings.of(this.tabGuiModule.getModule())
         .stream()
         .mapToInt(moduleSetting -> this.tabGuiModule.getTabGuiCategory().getTabGUI().getStringWidth(moduleSetting.getName()))
         .filter(n -> n >= 0)
         .max()
         .orElse(0);
   }

   public TabGuiModuleList(ModuleSetting moduleSetting, TabGuiModule tabGuiModule) {
      this.floatValue = 0.0F;
      this.moduleSetting = moduleSetting;
      this.tabGuiModule = tabGuiModule;
      boolean flag = true;
      this.setState(false);
      switch (moduleSetting.getSettingType()) {
         case SLIDER:
            this.list.add(new TabGuiSetting(this));
            break;
         case SELECTBOX:
            for (String string : moduleSetting.getMultiSelectValue().getAcceptableValues()) {
               this.list.add(new TabGuiSetting(this, string));
            }
            break;
         case COMBOBOX:
            for (String string2 : moduleSetting.getModeValue2().getList()) {
               this.list.add(new TabGuiSetting(this, string2));
            }
      }
   }

   public @Nullable TabGuiSetting getTabGuiSetting() {
      return (TabGuiSetting)this.list.stream().filter(TabGuiSetting::isEnabled).findFirst().orElse(null);
   }
}
