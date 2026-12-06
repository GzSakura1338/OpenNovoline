package net.minecraft.client.gui;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiSelectWorld extends GuiScreen implements GuiYesNoCallback {
   private static final Logger logger = LogManager.getLogger();
   private int selectedIndex;
   private boolean selectWorldInProgress;
   private GuiSelectWorld.List availableWorlds;
   private GuiButton recreateButton;
   private boolean confirmingDelete;
   private final DateFormat dateFormatter = new SimpleDateFormat();
   private java.util.List<SaveFormatComparator> saveList;
   private GuiButton deleteButton;
   private final String[] gameModeNames;
   private String conversionLabel;
   public GuiScreen parentScreen;
   private GuiButton selectButton;
   private String worldLabel;
   public String screenTitle = "Select world";
   private GuiButton renameButton;

   public static int calculateNumber(GuiSelectWorld guiSelectWorld, int n) {
      return guiSelectWorld.selectedIndex = n;
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.availableWorlds.handleMouseInput();
   }

   public static GuiButton renameButtonOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.renameButton;
   }

   public static GuiButton recreateButtonOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.recreateButton;
   }

   public static GuiYesNo makeDeleteWorldYesNo(GuiYesNoCallback guiYesNoCallback, String string, int n) {
      String string2 = I18n.format("selectWorld.deleteQuestion");
      String string3 = "'" + string + "' " + I18n.format("selectWorld.deleteWarning");
      String string4 = I18n.format("selectWorld.deleteButton");
      String string5 = I18n.format("gui.cancel");
      return new GuiYesNo(guiYesNoCallback, string2, string3, string4, string5, n);
   }

   public void addWorldSelectionButtons() {
      this.buttonList.add(this.selectButton = new GuiButton(1, this.width / 2 - 154, this.height - 52, 150, 20, I18n.format("selectWorld.select")));
      this.buttonList.add(new GuiButton(3, this.width / 2 + 4, this.height - 52, 150, 20, I18n.format("selectWorld.create")));
      this.buttonList.add(this.renameButton = new GuiButton(6, this.width / 2 - 154, this.height - 28, 72, 20, I18n.format("selectWorld.rename")));
      this.buttonList.add(this.deleteButton = new GuiButton(2, this.width / 2 - 76, this.height - 28, 72, 20, I18n.format("selectWorld.delete")));
      this.buttonList.add(this.recreateButton = new GuiButton(7, this.width / 2 + 4, this.height - 28, 72, 20, I18n.format("selectWorld.recreate")));
      this.buttonList.add(new GuiButton(0, this.width / 2 + 82, this.height - 28, 72, 20, I18n.format("gui.cancel")));
      this.selectButton.enabled = false;
      this.deleteButton.enabled = false;
      this.renameButton.enabled = false;
      this.recreateButton.enabled = false;
   }

   public static DateFormat dateFormatterOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.dateFormatter;
   }

   public static GuiButton selectButtonOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.selectButton;
   }

   public static String conversionLabelOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.conversionLabel;
   }

   public GuiSelectWorld(GuiScreen parentScreen) {
      this.gameModeNames = new String[4];
      this.parentScreen = parentScreen;
   }

   public static String[] gameModeNamesOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.gameModeNames;
   }

   public String getSaveDisplayName(int n) {
      String displayName = ((SaveFormatComparator)this.saveList.get(n)).getDisplayName();
      if (StringUtils.isEmpty(displayName)) {
         displayName = I18n.format("selectWorld.world") + " " + (n + 1);
      }

      return displayName;
   }

   public static int selectedIndexOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.selectedIndex;
   }

   public static String worldLabelOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.worldLabel;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id == 2) {
            String string = this.getSaveDisplayName(this.selectedIndex);
            if (string != null) {
               this.confirmingDelete = true;
               GuiYesNo guiYesNo = makeDeleteWorldYesNo(this, string, this.selectedIndex);
               this.mc.displayGuiScreen(guiYesNo);
            }
         } else if (guiButton.id == 1) {
            this.selectWorld(this.selectedIndex);
         } else if (guiButton.id == 3) {
            this.mc.displayGuiScreen(new GuiCreateWorld(this));
         } else if (guiButton.id == 6) {
            this.mc.displayGuiScreen(new GuiRenameWorld(this, this.getSaveFileName(this.selectedIndex)));
         } else if (guiButton.id == 0) {
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (guiButton.id == 7) {
            GuiCreateWorld guiCreateWorld = new GuiCreateWorld(this);
            ISaveHandler iSaveHandler = this.mc.getSaveLoader().getSaveLoader(this.getSaveFileName(this.selectedIndex), false);
            WorldInfo worldInfo = iSaveHandler.loadWorldInfo();
            iSaveHandler.flush();
            guiCreateWorld.recreateFromExistingWorld(worldInfo);
            this.mc.displayGuiScreen(guiCreateWorld);
         } else {
            this.availableWorlds.actionPerformed(guiButton);
         }
      }
   }

   public static java.util.List saveListOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.saveList;
   }

   public String getSaveFileName(int n) {
      return ((SaveFormatComparator)this.saveList.get(n)).getFileName();
   }

   public void selectWorld(int n) {
      this.mc.displayGuiScreen(null);
      if (!this.selectWorldInProgress) {
         this.selectWorldInProgress = true;
         String string = this.getSaveFileName(n);
         if (string == null) {
            string = "World" + n;
         }

         String string2 = this.getSaveDisplayName(n);
         if (string2 == null) {
            string2 = "World" + n;
         }

         if (this.mc.getSaveLoader().canLoadWorld(string)) {
            this.mc.launchIntegratedServer(string, string2, null);
         }
      }
   }

   @Override
   public void confirmClicked(boolean flag, int n) {
      if (this.confirmingDelete) {
         this.confirmingDelete = false;
         if (flag) {
            ISaveFormat saveLoader = this.mc.getSaveLoader();
            saveLoader.flushCache();
            saveLoader.deleteWorldDirectory(this.getSaveFileName(n));

            try {
               this.loadLevelList();
            } catch (AnvilConverterException anvilConverterException) {
               logger.error("Couldn't load level list", anvilConverterException);
            }
         }

         this.mc.displayGuiScreen(this);
      }
   }

   public static GuiButton deleteButtonOf(GuiSelectWorld guiSelectWorld) {
      return guiSelectWorld.deleteButton;
   }

   private void loadLevelList() throws AnvilConverterException {
      ISaveFormat saveLoader = this.mc.getSaveLoader();
      this.saveList = saveLoader.getSaveList();
      Collections.sort(this.saveList);
      this.selectedIndex = -1;
   }

   @Override
   public void initGui() {
      this.screenTitle = I18n.format("selectWorld.title");

      try {
         this.loadLevelList();
      } catch (AnvilConverterException anvilConverterException) {
         logger.error("Couldn't load level list", anvilConverterException);
         this.mc.displayGuiScreen(new GuiErrorScreen("Unable to load worlds", anvilConverterException.getMessage()));
         return;
      }

      this.worldLabel = I18n.format("selectWorld.world");
      this.conversionLabel = I18n.format("selectWorld.conversion");
      this.gameModeNames[WorldSettings.GameType.SURVIVAL.getID()] = I18n.format("gameMode.survival");
      this.gameModeNames[WorldSettings.GameType.CREATIVE.getID()] = I18n.format("gameMode.creative");
      this.gameModeNames[WorldSettings.GameType.ADVENTURE.getID()] = I18n.format("gameMode.adventure");
      this.gameModeNames[WorldSettings.GameType.SPECTATOR.getID()] = I18n.format("gameMode.spectator");
      this.availableWorlds = new GuiSelectWorld.List(this.mc);
      this.availableWorlds.registerScrollButtons(4, 5);
      this.addWorldSelectionButtons();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.availableWorlds.drawScreen(n, n2, f);
      this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 20, 16777215);
      super.drawScreen(n, n2, f);
   }

   public class List extends GuiSlot {
      @Override
      public int getContentHeight() {
         return GuiSelectWorld.saveListOf(GuiSelectWorld.this).size() * 36;
      }

      @Override
      public boolean isSelected(int n) {
         return n == GuiSelectWorld.selectedIndexOf(GuiSelectWorld.this);
      }

      public List(Minecraft mc2) {
         super(mc2, GuiSelectWorld.this.width, GuiSelectWorld.this.height, 32, GuiSelectWorld.this.height - 64, 36);
      }

      @Override
      public int getSize() {
         return GuiSelectWorld.saveListOf(GuiSelectWorld.this).size();
      }

      @Override
      public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
         SaveFormatComparator saveFormatComparator = (SaveFormatComparator)GuiSelectWorld.saveListOf(GuiSelectWorld.this).get(n);
         String displayName = saveFormatComparator.getDisplayName();
         if (StringUtils.isEmpty(displayName)) {
            displayName = GuiSelectWorld.worldLabelOf(GuiSelectWorld.this) + " " + (n + 1);
         }

         String fileName = saveFormatComparator.getFileName();
         fileName = fileName + " (" + GuiSelectWorld.dateFormatterOf(GuiSelectWorld.this).format(new Date(saveFormatComparator.getLastTimePlayed()));
         fileName = fileName + ")";
         String string = "";
         if (saveFormatComparator.requiresConversion()) {
            string = GuiSelectWorld.conversionLabelOf(GuiSelectWorld.this) + " " + string;
         } else {
            string = GuiSelectWorld.gameModeNamesOf(GuiSelectWorld.this)[saveFormatComparator.getEnumGameType().getID()];
            if (saveFormatComparator.isHardcoreModeEnabled()) {
               string = EnumChatFormatting.DARK_RED + I18n.format("gameMode.hardcore") + EnumChatFormatting.RESET;
            }

            if (saveFormatComparator.getCheatsEnabled()) {
               string = string + ", " + I18n.format("selectWorld.cheats");
            }
         }

         GuiSelectWorld.this.drawString(GuiSelectWorld.this.fontRendererObj, displayName, n2 + 2, n3 + 1, 16777215);
         GuiSelectWorld.this.drawString(GuiSelectWorld.this.fontRendererObj, fileName, n2 + 2, n3 + 12, 8421504);
         GuiSelectWorld.this.drawString(GuiSelectWorld.this.fontRendererObj, string, n2 + 2, n3 + 12 + 10, 8421504);
      }

      @Override
      public void drawBackground() {
         GuiSelectWorld.this.drawDefaultBackground();
      }

      @Override
      public void elementClicked(int n, boolean flag, int n2, int n3) {
         GuiSelectWorld.calculateNumber(GuiSelectWorld.this, n);
         boolean flag3 = GuiSelectWorld.selectedIndexOf(GuiSelectWorld.this) >= 0 && GuiSelectWorld.selectedIndexOf(GuiSelectWorld.this) < this.getSize();
         GuiSelectWorld.selectButtonOf(GuiSelectWorld.this).enabled = flag3;
         GuiSelectWorld.deleteButtonOf(GuiSelectWorld.this).enabled = flag3;
         GuiSelectWorld.renameButtonOf(GuiSelectWorld.this).enabled = flag3;
         GuiSelectWorld.recreateButtonOf(GuiSelectWorld.this).enabled = flag3;
         if (flag && flag3) {
            GuiSelectWorld.this.selectWorld(n);
         }
      }
   }
}
