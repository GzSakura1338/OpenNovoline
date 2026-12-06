package wtf.novoline.module.visuals.tabgui;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.visuals.TabGUI;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.RenderUtils;

public final class TabGuiCategory {
   private final ModuleCategory moduleCategory;
   private final TabGUI tabGUI;
   private final List<TabGuiModule> list;
   private boolean flag;
   private float floatValue;

   public List<TabGuiModule> getList() {
      return this.list;
   }

   public TabGUI getTabGUI() {
      return this.tabGUI;
   }

   public ModuleCategory getModuleCategory() {
      return this.moduleCategory;
   }

   public TabGuiModule getTabGuiModule() {
      Iterator iterator = this.list.iterator();
      boolean flag = true;

      while (iterator.hasNext()) {
         TabGuiModule tabGuiModule = (TabGuiModule)iterator.next();
         if (tabGuiModule.isEnabled()) {
            return tabGuiModule;
         }
      }

      return null;
   }

   public void setState(boolean flag) {
      this.flag = flag;
   }

   public boolean isEnabled() {
      return this.flag;
   }

   public void run() {
      double d = this.tabGUI.getY() + this.tabGUI.getCategories().indexOf(this) * this.tabGUI.getRowHeight();
      double d2 = d + this.tabGUI.getRowHeight();
      double d3 = Minecraft.getMinecraft().getRightClickDelayTimer() / 13;
      if (this.isEnabled2()) {
         if (this.floatValue < 3.0F) {
            this.floatValue = (float)MathHelper.clamp_double(this.floatValue + 3.0 / d3, 0.0, 3.0);
         }
      } else if (this.floatValue > 0.0F) {
         this.floatValue = (float)MathHelper.clamp_double(this.floatValue - 3.0 / d3, 0.0, 3.0);
      }

      String string = this.moduleCategory.name().charAt(0) + this.moduleCategory.name().substring(1).toLowerCase();
      if (this.isEnabled2()) {
         long l = 0L;

         for (int i = (int)d + 1; i < d2 - 1.0; i++) {
            RenderUtils.drawRect(2.0, (double)i, 3.5, (double)(i + 1), Colors.getHudColor(l));
            l -= 120L;
         }
      }

      this.tabGUI.drawString(string, 3.0F + this.floatValue, d + this.tabGUI.getRowHeight(20) * 0.3 - (10 - this.tabGUI.getPadding()) * 0.2, -1);
      if (this.isEnabled()) {
         float f = this.tabGUI.getWidth() + 5;
         float f2 = this.tabGUI.getY();
         float f3 = ((TabGuiModule)this.list.get(this.list.size() - 1)).getNumber() + 6;
         float f4 = this.list.size() * this.tabGUI.getRowHeight();
         this.tabGUI.drawBackground(f, f2, f3, f4);
         this.list.forEach(TabGuiModule::run);
      }
   }

   public TabGuiCategory(TabGUI tabGUI, ModuleCategory moduleCategory) {
      boolean flag = false;
      this.list = new ObjectArrayList<>();
      this.floatValue = 0.0F;
      this.moduleCategory = moduleCategory;
      this.tabGUI = tabGUI;
      this.setState(false);

      for (Module module : tabGUI.getNovoline().getModuleManager().getModules(moduleCategory)) {
         this.list.add(new TabGuiModule(module, this));
      }
   }

   private double[] getAmountArray() {
      double d = 15 + this.tabGUI.getCategories().indexOf(this) * 12;
      String string = this.moduleCategory.name().toUpperCase();
      int n = -1;
      switch (string) {
         case "COMBAT":
            return new double[]{61.0, (float)(d + 5.0)};
         case "MOVEMENT":
         case "PLAYER":
         case "EXPLOITS":
            return new double[]{60.5, (float)(d + 5.0)};
         case "VISUALS":
         case "MISC":
         default:
            return new double[]{60.0, (float)(d + 5.0)};
      }
   }

   public boolean isEnabled2() {
      return this.tabGUI.getCategories().indexOf(this) == this.tabGUI.getSelectedCategory();
   }
}
