package wtf.novoline.module.visuals.tabgui;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import org.checkerframework.checker.nullness.qual.Nullable;
import wtf.novoline.module.Module;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.RenderUtils;

public final class TabGuiModule {
   private final TabGuiCategory tabGuiCategory;
   private final Module module;
   private float floatValue;
   private final List<TabGuiModuleList> list = new ObjectArrayList<>();
   private boolean flag;

   public Module getModule() {
      return this.module;
   }

   public TabGuiModule(Module module, TabGuiCategory tabGuiCategory) {
      this.floatValue = 0.0F;
      this.module = module;
      this.tabGuiCategory = tabGuiCategory;
      this.setState(false);
      boolean flag = false;

      for (ModuleSetting moduleSetting : ModuleSettings.of(module)) {
         if (this.checkModuleSetting(moduleSetting)) {
            this.list.add(new TabGuiModuleList(moduleSetting, this));
         }
      }
   }

   public int getNumber() {
      int n = 0;
      Iterator iterator = this.tabGuiCategory
         .getTabGUI()
         .getNovoline()
         .getModuleManager()
         .getModules(this.tabGuiCategory.getModuleCategory())
         .iterator();
      boolean flag = true;

      while (iterator.hasNext()) {
         Module module = (Module)iterator.next();
         if (this.tabGuiCategory.getTabGUI().getStringWidth(module.getName()) > n) {
            n = this.tabGuiCategory.getTabGUI().getStringWidth(module.getName());
         }
      }

      return n;
   }

   public boolean checkModuleSetting(ModuleSetting moduleSetting) {
      return moduleSetting.getSettingType() == SettingType.COMBOBOX
         || moduleSetting.getSettingType() == SettingType.CHECKBOX
         || moduleSetting.getSettingType() == SettingType.SLIDER
         || moduleSetting.getSettingType() == SettingType.SELECTBOX;
   }

   public boolean isEnabled() {
      return this.tabGuiCategory.getList().indexOf(this) == this.tabGuiCategory.getTabGUI().getSelectedModule();
   }

   public @Nullable TabGuiModuleList getTabGuiModuleList() {
      return (TabGuiModuleList)this.list.stream().filter(TabGuiModuleList::isEnabled).findFirst().orElse(null);
   }

   public boolean isEmpty() {
      return this.list.isEmpty();
   }

   public boolean isEnabled3() {
      return this.flag;
   }

   public void run() {
      float f = this.tabGuiCategory.getTabGUI().getY()
         + this.tabGuiCategory.getList().indexOf(this) * this.tabGuiCategory.getTabGUI().getRowHeight();
      float f2 = f + this.tabGuiCategory.getTabGUI().getRowHeight();
      double d = Minecraft.getMinecraft().getRightClickDelayTimer() / 13;
      if (this.isEnabled()) {
         if (this.floatValue < 3.0F) {
            this.floatValue = (float)MathHelper.clamp_double(this.floatValue + 3.0 / d, 0.0, 3.0);
         }
      } else if (this.floatValue > 0.0F) {
         this.floatValue = (float)MathHelper.clamp_double(this.floatValue - 3.0 / d, 0.0, 3.0);
      }

      int width = this.tabGuiCategory.getTabGUI().getWidth();
      if (this.isEnabled()) {
         long l = 0L;

         for (int i = (int)f + 1; i < f2 - 2.0F; i++) {
            RenderUtils.drawRect(width + 6.5, (double)i, (double)(width + 8), (double)(i + 1), Colors.getHudColor(l));
            l -= 120L;
         }
      }

      this.tabGuiCategory
         .getTabGUI()
         .drawString(
            this.module.getName(),
            width + 7 + this.floatValue,
            f + this.tabGuiCategory.getTabGUI().getRowHeight(20) * 0.3 - (10 - this.tabGuiCategory.getTabGUI().getPadding()) * 0.2,
            this.module.isEnabled() ? -1 : new Color(163, 163, 163, 255).getRGB()
         );
      if (this.isEnabled3()) {
         float f3 = this.tabGuiCategory.getTabGUI().getWidth() + this.getNumber() + 16;
         float f4 = this.tabGuiCategory.getTabGUI().getY();
         float f5 = ((TabGuiModuleList)this.list.get(0)).getNumber() + 6;
         float f6 = this.list.size() * this.tabGuiCategory.getTabGUI().getRowHeight();
         this.tabGuiCategory.getTabGUI().drawBackground(f3, f4, f5, f6);
         this.list.forEach(TabGuiModuleList::run);
      }
   }

   public void setState(boolean flag) {
      this.flag = flag;
   }

   public TabGuiCategory getTabGuiCategory() {
      return this.tabGuiCategory;
   }

   public List<TabGuiModuleList> getList() {
      return this.list;
   }
}
