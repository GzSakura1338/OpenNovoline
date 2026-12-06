package wtf.novoline.gui;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.optifine.ConnectedTexturesCompact$Dir;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.Novoline;
import wtf.novoline.font.Icon24;
import wtf.novoline.font.Icon35;
import wtf.novoline.font.SfRegular16;
import wtf.novoline.font.SfRegular20;
import wtf.novoline.gui.ModuleSettingsWindow;
import wtf.novoline.gui.WelcomeScreen;
import wtf.novoline.module.ModuleHolder;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.RenderUtils;

public class WelcomeCategoryTab {
   private boolean selected;
   private final List<ModuleSettingsWindow> moduleEntries = new CopyOnWriteArrayList();
   private int intValue = 5;
   private final ModuleCategory moduleCategory;
   private final int tabY;
   private final Novoline novoline;

   @NotNull
   private String getIconGlyph() {
      String string = this.moduleCategory.name();
      switch (string) {
         case "COMBAT":
            return "D";
         case "MOVEMENT":
            return "A";
         case "PLAYER":
            return "B";
         case "VISUALS":
            return "C";
         case "MISC":
            return "F";
         case "EXPLOITS":
            return "G";
         default:
            return "";
      }
   }

   public void handleChar(char c, int n) {
      for (ModuleSettingsWindow moduleSettingsWindow : this.moduleEntries) {
         moduleSettingsWindow.handleChar(c, n);
      }
   }

   private double[] getAmountArray() {
      String string = this.moduleCategory.name();
      switch (string) {
         case "COMBAT":
            return new double[]{
               Novoline.getInstance().getWelcomeScreen().getPanelX() + 21.5,
               Novoline.getInstance().getWelcomeScreen().getPanelY() + this.tabY - 4.5
            };
         case "MOVEMENT":
            return new double[]{
               Novoline.getInstance().getWelcomeScreen().getPanelX() + 22.5,
               Novoline.getInstance().getWelcomeScreen().getPanelY() + this.tabY - 5
            };
         case "PLAYER":
            return new double[]{
               Novoline.getInstance().getWelcomeScreen().getPanelX() + 22.2,
               Novoline.getInstance().getWelcomeScreen().getPanelY() + this.tabY - 6
            };
         case "VISUALS":
            return new double[]{
               Novoline.getInstance().getWelcomeScreen().getPanelX() + 22.0,
               Novoline.getInstance().getWelcomeScreen().getPanelY() + this.tabY - 5
            };
         case "EXPLOITS":
            return new double[]{
               Novoline.getInstance().getWelcomeScreen().getPanelX() + 22.3,
               Novoline.getInstance().getWelcomeScreen().getPanelY() + this.tabY - 5.6
            };
         case "MISC":
            return new double[]{
               Novoline.getInstance().getWelcomeScreen().getPanelX() + 22.5,
               Novoline.getInstance().getWelcomeScreen().getPanelY() + this.tabY - 5
            };
         default:
            return new double[]{
               Novoline.getInstance().getWelcomeScreen().getPanelX() + 22.0,
               Novoline.getInstance().getWelcomeScreen().getPanelY() + this.tabY - 5
            };
      }
   }

   public WelcomeCategoryTab(@NotNull Novoline novoline, @NotNull ModuleCategory moduleCategory, int intValue2) {
      this.novoline = novoline;
      this.moduleCategory = moduleCategory;
      this.tabY = intValue2;
      int n = 30;

      for (ModuleHolder moduleHolder : this.novoline.getModuleManager().getModules().values()) {
         Module module = moduleHolder.getModule();
         if (module.getModuleCategory().equals(this.moduleCategory)) {
            this.moduleEntries.add(new ModuleSettingsWindow(module, n));
            n += 18;
         }
      }
   }

   public boolean isHovered(int n, int n2) {
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();
      return n >= welcomeScreen.getPanelX() + 8
         && n <= welcomeScreen.getPanelX() + 35
         && n2 >= welcomeScreen.getPanelY() + this.tabY - 15
         && n2 <= welcomeScreen.getPanelY() + this.tabY + 15;
   }

   public void handleNumber(int n, int n2) {
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();
      if (this.selected && this.checkNumber(n, n2)) {
         ConnectedTexturesCompact$Dir connectedTexturesCompact$Dir = WelcomeScreen.createDir();
         if (connectedTexturesCompact$Dir != null) {
            switch (connectedTexturesCompact$Dir) {
               case DOWN:
                  if (!this.moduleEntries.isEmpty() && ((ModuleSettingsWindow)this.moduleEntries.get(this.moduleEntries.size() - 1)).getNumber() > welcomeScreen.getPanelHeight() - 14) {
                     for (ModuleSettingsWindow moduleSettingsWindow : this.moduleEntries) {
                        moduleSettingsWindow.setNumber(moduleSettingsWindow.getNumber() - 7);
                     }
                  }
                  break;
               case UP:
                  if (((ModuleSettingsWindow)this.moduleEntries.get(0)).getNumber() < 30) {
                     for (ModuleSettingsWindow moduleSettingsWindow2 : this.moduleEntries) {
                        moduleSettingsWindow2.setNumber(moduleSettingsWindow2.getNumber() + 7);
                     }
                  }
            }
         }
      }

      int panelX = welcomeScreen.getPanelX();
      int panelY = welcomeScreen.getPanelY();
      ClickGUI module = Modules.CLICKGUI.getModule();
      int textColor = module.getTextColor();
      if (this.isHovered(n, n2)) {
         if (this.selected) {
            RenderUtils.drawRect(
               (float)panelX, (float)(panelY + this.tabY - this.intValue), (float)(panelX + 2), (float)(panelY + this.tabY + this.intValue), -1
            );
         } else {
            RenderUtils.drawRect((float)panelX, (float)(panelY + this.tabY - 5), (float)(panelX + 2), (float)(panelY + this.tabY + 5), -1);
         }

         RenderUtils.drawRoundedRectF(
            (float)(
               panelX
                  - SfRegular16.FONT
                     .getStringWidth(this.moduleCategory.name().substring(0, 1).toUpperCase() + this.moduleCategory.name().substring(1).toLowerCase())
                  - 12
            ),
            (float)(panelY + this.tabY - 6),
            (float)(
               SfRegular16.FONT
                     .getStringWidth(this.moduleCategory.name().substring(0, 1).toUpperCase() + this.moduleCategory.name().substring(1).toLowerCase())
                  + 7
            ),
            11.0F,
            5.0F,
            -13684945
         );
         SfRegular16.FONT
            .drawString(
               this.moduleCategory.name().substring(0, 1).toUpperCase() + this.moduleCategory.name().substring(1).toLowerCase(),
               (float)(
                  panelX
                     - SfRegular16.FONT
                        .getStringWidth(this.moduleCategory.name().substring(0, 1).toUpperCase() + this.moduleCategory.name().substring(1).toLowerCase())
                     - 9
               ),
               (float)(panelY + this.tabY - 3),
               -1
            );
      } else if (this.selected) {
         RenderUtils.drawRect(
            (float)panelX, (float)(panelY + this.tabY - this.intValue), (float)(panelX + 2), (float)(panelY + this.tabY + this.intValue), -1
         );
      }

      if (this.selected && this.intValue <= 10) {
         this.intValue++;
      } else if (!this.selected) {
         this.intValue = 5;
      }

      RenderUtils.drawFilledCircleF((float)(panelX + 22), (float)(panelY + this.tabY), 15.0F, -13223617);
      Icon35.FONT
         .drawCenteredString(this.getIconGlyph(), (float)this.getAmountArray()[0], (float)this.getAmountArray()[1], this.isHovered(n, n2) ? textColor : -1, false);
      if (this.selected) {
         Icon24.FONT.drawString(this.getIconGlyph(), (float)(panelX + (this.getIconGlyph().equals("D") ? 49 : 50)), (float)(panelY + 7), -1025);
         SfRegular20.FONT
            .drawString(
               this.moduleCategory.name().substring(0, 1).toUpperCase() + this.moduleCategory.name().substring(1).toLowerCase(),
               (float)(panelX + 63),
               (float)(panelY + 7),
               -1025
            );
         GL11.glPushMatrix();
         GL11.glScissor(0, welcomeScreen.getNumber6() - welcomeScreen.getPanelY() * 2 - welcomeScreen.getPanelHeight() * 2, 1920, welcomeScreen.getPanelHeight() * 2 - 42);
         GL11.glEnable(3089);
         this.moduleEntries.stream().sorted((moduleSettingsWindow3, moduleSettingsWindow4) -> Boolean.compare(moduleSettingsWindow3.isEnabled(), moduleSettingsWindow4.isEnabled())).forEach(moduleSettingsWindow5 -> moduleSettingsWindow5.handleNumber2(n, n2));

         for (ModuleSettingsWindow moduleSettingsWindow6 : this.moduleEntries) {
            moduleSettingsWindow6.handleNumber(n, n2);
         }

         GL11.glDisable(3089);
         GL11.glPopMatrix();
      }
   }

   public void handleNumber(int n, int n2, int n3) {
      this.moduleEntries.forEach(moduleSettingsWindow -> moduleSettingsWindow.handleNumber2(n, n2, n3));
   }

   public boolean isSelected() {
      return this.selected;
   }

   public List<ModuleSettingsWindow> getModuleEntries() {
      return this.moduleEntries;
   }

   public void setSelected(boolean flag) {
      if (!(this.selected = flag)) {
         for (ModuleSetting moduleSetting : ModuleSettings.all()) {
            switch (moduleSetting.getSettingType()) {
               case COMBOBOX:
               case SELECTBOX:
                  moduleSetting.setDropdownOpen(false);
                  break;
               case TEXTBOX:
                  moduleSetting.setFocused(false);
            }
         }
      }
   }

   private boolean isEnabled() {
      return this.moduleEntries.stream().anyMatch(ModuleSettingsWindow::isEnabled);
   }

   public void mouseClicked(int n, int n2, int n3) {
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();

      for (ModuleSettingsWindow moduleSettingsWindow : this.moduleEntries) {
         moduleSettingsWindow.handleNumber(n, n2, n3);
      }

      switch (n3) {
         case 0:
            for (ModuleSettingsWindow moduleSettingsWindow2 : this.moduleEntries) {
               if (moduleSettingsWindow2.checkNumber(n, n2) && n2 >= welcomeScreen.getPanelY() + 20 && n2 <= welcomeScreen.getPanelY() + welcomeScreen.getPanelHeight()) {
                  moduleSettingsWindow2.getModule().toggle();
                  break;
               }
            }
            break;
         case 1:
            for (ModuleSettingsWindow moduleSettingsWindow3 : this.moduleEntries) {
               if (moduleSettingsWindow3.checkNumber(n, n2) && n2 >= welcomeScreen.getPanelY() + 20 && n2 <= welcomeScreen.getPanelY() + welcomeScreen.getPanelHeight()) {
                  for (ModuleSettingsWindow moduleSettingsWindow4 : this.moduleEntries) {
                     if (!moduleSettingsWindow4.equals(moduleSettingsWindow3)) {
                        moduleSettingsWindow4.setState(false);
                     }
                  }

                  moduleSettingsWindow3.setState(!moduleSettingsWindow3.isEnabled());
                  break;
               }
            }
      }
   }

   private boolean checkNumber(int n, int n2) {
      WelcomeScreen welcomeScreen = Novoline.getInstance().getWelcomeScreen();
      return n >= welcomeScreen.getPanelX() + 45 && n <= welcomeScreen.getPanelX() + 45 + 110 && n2 >= welcomeScreen.getPanelY() + 22 && n2 <= welcomeScreen.getPanelY() + 300;
   }
}
