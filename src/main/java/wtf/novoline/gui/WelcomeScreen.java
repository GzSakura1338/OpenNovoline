package wtf.novoline.gui;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.optifine.ConnectedTexturesCompact$Dir;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.input.Mouse;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.Novoline;
import wtf.novoline.font.Icon35;
import wtf.novoline.font.SfRegular16;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.render.RenderUtils;

public class WelcomeScreen extends GuiScreen {
   private static final Timer timer = new Timer();
   private int resizeOffsetX;
   private boolean resizing;
   private int dragOffsetX;
   private final List<WelcomeCategoryTab> categoryTabs;
   private int dragOffsetY;
   private int panelX;
   private int nextTabY = 63;
   private final List<WelcomeConfigEntry> configEntries;
   private int intValue6;
   private int panelWidth;
   private int resizeOffsetY;
   private final Novoline novoline;
   private int panelHeight;
   private int panelY;
   private boolean dragging;
   private boolean configTabSelected;

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      if (n3 == 0) {
         this.dragging = false;
         this.resizing = false;
      }

      this.categoryTabs.stream().filter(WelcomeCategoryTab::isSelected).findFirst().ifPresent(listHolder3 -> listHolder3.handleNumber(n, n2, n3));
   }

   public int getPanelY() {
      return this.panelY;
   }

   @Override
   public void startClosing() {
      for (ModuleSetting moduleSetting : ModuleSettings.all()) {
         switch (moduleSetting.getSettingType()) {
            case SLIDER:
               moduleSetting.setDragging(false);
               break;
            case COMBOBOX:
            case SELECTBOX:
               moduleSetting.setDropdownOpen(false);
               break;
            case TEXTBOX:
               moduleSetting.setFocused(false);
         }
      }
   }

   public int getPanelWidth() {
      return this.panelWidth;
   }

   @Override
   public void initGui() {
      super.initGui();
   }

   public int getNumber6() {
      return super.height * 2;
   }

   public boolean isConfigTabSelected() {
      return this.configTabSelected;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      if (this.dragging) {
         this.panelX = this.dragOffsetX + n;
         this.panelY = this.dragOffsetY + n2;
      }

      if (this.resizing) {
         if (this.resizeOffsetX + n > 190) {
            this.panelWidth = this.resizeOffsetX + n;
         }

         if (this.resizeOffsetY + n2 > 300) {
            this.panelHeight = this.resizeOffsetY + n2;
         }
      }

      RenderUtils.drawRoundedRectF((float)this.panelX, (float)(this.panelY - 10), (float)(150 + this.panelWidth), (float)(this.panelY + 5), 8.0F, -14671323);
      RenderUtils.drawRoundedRectF((float)this.panelX, (float)this.panelY, 49.0F, (float)this.panelHeight, 6.0F, -14671323);
      this.handleNumber(this.panelX, this.panelY, this.panelX + 10, this.panelY + 4, -14671323);
      RenderUtils.drawRoundedRectF((float)(this.panelX + 45 + 105), (float)this.panelY, (float)this.panelWidth, (float)this.panelHeight, 4.0F, -13223618);
      RenderUtils.drawRoundedRectF((float)(this.panelX + 7), (float)(this.panelY + 40), 31.0F, 3.0F, 0.0F, -13684426);
      this.handleNumber(this.panelX + 44, this.panelY, this.panelX + 45 + 110, this.panelY + this.panelHeight, -13684426);
      this.handleNumber(this.panelX + 44, this.panelY + 20, this.panelX + 45 + 105 + this.panelWidth, this.panelY + 21, -14671323);
      if (!this.isAnyCategoryTabSelected() && !this.configTabSelected) {
         FontRenderer fontRenderer = this.mc.fontRendererObj;
         fontRenderer.drawStringWithShadow("<------------", this.panelX + 59, this.panelY + 65, -9801351);
         fontRenderer.drawStringWithShadow("Select one of", this.panelX + 67, this.panelY + 75, -9801351);
         fontRenderer.drawStringWithShadow("these", this.panelX + 85, this.panelY + 85, -9801351);
         fontRenderer.drawStringWithShadow("-------------", this.panelX + 59, this.panelY + 95, -9801351);
         fontRenderer.drawStringWithShadow("Enjoy the Novoline", this.panelX + 54, this.panelY + 105, -9801351);
         fontRenderer.drawStringWithShadow("Experience", this.panelX + 70, this.panelY + 117, -9801351);
         fontRenderer.drawStringWithShadow("N O V O L I N E", this.panelX + 64, this.panelY + 7, -9801351);
         fontRenderer.drawStringWithShadow(
            "Build " + this.novoline.getVersion(),
            this.panelX + 45 + 105 + (this.panelWidth / 2.0F - fontRenderer.calculateNumber("091019 - B E T A") / 2.0F),
            this.panelY + 7,
            -9801351
         );
      }

      this.categoryTabs.forEach(listHolder3 -> listHolder3.handleNumber(n, n2));
      WelcomeConfigPanel.handleNumber(n, n2);
      RenderUtils.drawFilledCircleF((float)(this.panelX + 22), (float)(this.panelY + 20), 15.0F, -13223617);
      Icon35.FONT.drawString("?", (float)(this.panelX + 14), (float)(this.panelY + 14), -1);
      if (this.isOverDiscordButton(n, n2)) {
         RenderUtils.drawRoundedRectF(
            (float)(this.panelX - SfRegular16.FONT.getStringWidth("Discord Server") - 12),
            (float)(this.panelY + 14),
            (float)(SfRegular16.FONT.getStringWidth("Discord Server") + 7),
            10.0F,
            5.0F,
            -13684945
         );
         SfRegular16.FONT
            .drawString(
               "Discord Server", (float)(this.panelX - SfRegular16.FONT.getStringWidth("Discord Server") - 10), (float)(this.panelY + 16), -1
            );
      }

      super.drawScreen(n, n2, f);
   }

   @Nullable
   public WelcomeCategoryTab getSelectedCategoryTab() {
      return (WelcomeCategoryTab)this.categoryTabs.stream().filter(WelcomeCategoryTab::isSelected).findAny().orElse(null);
   }

   public int getNumber2() {
      return super.width * 2;
   }

   private boolean isOverResizeCorner(int n, int n2) {
      return n >= this.panelX + 45 + 105 + this.panelWidth - 5
         && n <= this.panelX + 45 + 105 + this.panelWidth
         && n2 >= this.panelY + this.panelHeight - 5
         && n2 <= this.panelY + this.panelHeight;
   }

   @NotNull
   public List<WelcomeConfigEntry> getConfigEntries() {
      return this.configEntries;
   }

   @Nullable
   public static ConnectedTexturesCompact$Dir createDir() {
      int dWheel = Mouse.getDWheel();
      if (dWheel > 0) {
         return ConnectedTexturesCompact$Dir.UP;
      } else {
         return dWheel < 0 ? ConnectedTexturesCompact$Dir.DOWN : null;
      }
   }

   public WelcomeScreen(@NotNull Novoline novoline) {
      this.panelX = 100;
      this.panelY = 100;
      this.panelWidth = 190;
      this.panelHeight = 300;
      this.categoryTabs = new ObjectArrayList<>();
      this.configEntries = new CopyOnWriteArrayList();
      this.novoline = novoline;

      for (ModuleCategory moduleCategory : ModuleCategory.values()) {
         this.categoryTabs.add(new WelcomeCategoryTab(this.novoline, moduleCategory, this.nextTabY));
         this.nextTabY += 35;
      }
   }

   public int getPanelX() {
      return this.panelX;
   }

   @Override
   public void keyTyped(char c, int n) {
      WelcomeCategoryTab listHolder3 = this.getSelectedCategoryTab();
      if (n == 1
         && (listHolder3 == null || listHolder3.getModuleEntries().stream().noneMatch(ModuleSettingsWindow::isEnabled2))
         && ModuleSettings.all()
            .stream()
            .noneMatch(
               moduleSetting -> (moduleSetting.getSettingType() == SettingType.SELECTBOX || moduleSetting.getSettingType() == SettingType.COMBOBOX) && moduleSetting.isDropdownOpen()
                  || moduleSetting.getSettingType() == SettingType.TEXTBOX && moduleSetting.isFocused()
            )) {
         if (!WelcomeConfigPanel.flag) {
            this.mc.displayGuiScreen(null);
            if (this.mc.currentScreen == null) {
               this.mc.setIngameFocus();
            }
         }
      } else {
         if (listHolder3 != null) {
            listHolder3.handleChar(c, n);
         }

         WelcomeConfigPanel.handleChar(c, n);
      }
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      if (n3 == 0) {
         for (WelcomeCategoryTab listHolder3 : this.categoryTabs) {
            if (listHolder3.isHovered(n, n2)) {
               for (WelcomeCategoryTab listHolder32 : this.categoryTabs) {
                  listHolder32.setSelected(false);
               }

               listHolder3.setSelected(true);
               this.configTabSelected = false;
            }
         }

         if (this.isOverTitleBar(n, n2)) {
            this.dragOffsetX = this.panelX - n;
            this.dragOffsetY = this.panelY - n2;
            this.dragging = true;
         }

         if (this.isOverResizeCorner(n, n2)) {
            this.resizeOffsetX = this.panelWidth - n;
            this.resizeOffsetY = this.panelHeight - n2;
            this.resizing = true;
         }

         if (WelcomeConfigPanel.checkNumber(n, n2)) {
            if (!this.configTabSelected) {
               this.reloadConfigEntries();
            }

            for (WelcomeCategoryTab listHolder33 : this.categoryTabs) {
               listHolder33.setSelected(false);
            }

            this.configTabSelected = true;
         }
      }

      WelcomeCategoryTab listHolder34 = this.getSelectedCategoryTab();
      if (listHolder34 != null) {
         listHolder34.mouseClicked(n, n2, n3);
      }

      if (this.isOverDiscordButton(n, n2)) {
         try {
            Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler https://discord.gg/qXHPgHQ");
         } catch (Exception exception) {
         }
      }

      if (this.configTabSelected) {
         WelcomeConfigPanel.handleNumber(n, n2, n3);
      }

      super.mouseClicked(n, n2, n3);
   }

   private boolean isAnyCategoryTabSelected() {
      return this.categoryTabs.stream().anyMatch(WelcomeCategoryTab::isSelected);
   }

   public void reloadConfigEntries() {
      this.configEntries.clear();

      List list;
      try {
         String string = ".novo";
         list = (List)Files.walk(this.novoline.getModuleManager().getConfigManager().getConfigDirectory())
            .filter(path -> Files.isRegularFile(path, new LinkOption[0]))
            .filter(path2 -> path2.getFileName().toString().endsWith(string))
            .collect(Collectors.toCollection(ObjectArrayList::new));
      } catch (IOException ioException) {
         Novoline.getLogger().error("An I/O error occurred while getting contents of configs folder", ioException);
         return;
      }

      try {
         for (Path path3 : (Iterable<Path>) (list)) {
            this.configEntries.add(WelcomeConfigEntry.fromPath(path3));
         }
      } catch (Throwable throwable) {
         throwable.printStackTrace();
      }
   }

   public int getPanelHeight() {
      return this.panelHeight;
   }

   private boolean isOverDiscordButton(int n, int n2) {
      return n >= this.panelX + 7 && n <= this.panelX + 37 && n2 >= this.panelY + 5 && n2 <= this.panelY + 35;
   }

   private boolean isOverTitleBar(int n, int n2) {
      return n >= this.panelX && n <= this.panelX + 45 + 105 + this.panelWidth && n2 >= this.panelY - 7 && n2 <= this.panelY + 20;
   }
}
