package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.optifine.gui.GuiAnimationSettingsOF;
import net.optifine.gui.GuiDetailSettingsOF;
import net.optifine.gui.GuiOptionButtonOF;
import net.optifine.gui.GuiOptionSliderOF;
import net.optifine.gui.GuiOtherSettingsOF;
import net.optifine.gui.GuiPerformanceSettingsOF;
import net.optifine.gui.GuiQualitySettingsOF;
import net.optifine.gui.TooltipManager;
import net.optifine.shaders.gui.GuiShaders;

public class GuiVideoSettings extends GuiScreen {
   private static GameSettings.Options[] videoOptions = new GameSettings.Options[]{
      GameSettings.Options.GRAPHICS,
      GameSettings.Options.RENDER_DISTANCE,
      GameSettings.Options.AMBIENT_OCCLUSION,
      GameSettings.Options.FRAMERATE_LIMIT,
      GameSettings.Options.AO_LEVEL,
      GameSettings.Options.VIEW_BOBBING,
      GameSettings.Options.GUI_SCALE,
      GameSettings.Options.USE_VBO,
      GameSettings.Options.GAMMA,
      GameSettings.Options.BLOCK_ALTERNATIVES,
      GameSettings.Options.FOG_FANCY,
      GameSettings.Options.FOG_START
   };
   private GameSettings guiGameSettings;
   public String screenTitle = "Video Settings";
   private GuiScreen parentGuiScreen;
   private TooltipManager tooltipManager = new TooltipManager(this);

   public static void drawGradientRect(GuiScreen guiScreen, int n, int n2, int n3, int n4, int n5, int n6) {
      guiScreen.drawGradientRect(n, n2, n3, n4, n5, n6);
   }

   public static int calculateNumber(GuiButton guiButton) {
      return guiButton.yPosition;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         int n = this.guiGameSettings.guiScale;
         if (guiButton.id < 200 && guiButton instanceof GuiOptionButton) {
            this.guiGameSettings.setOptionValue(((GuiOptionButton)guiButton).returnEnumOptions(), 1);
            guiButton.displayString = this.guiGameSettings.getKeyBinding(GameSettings.Options.getEnumOptions(guiButton.id));
         }

         if (guiButton.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentGuiScreen);
         }

         if (this.guiGameSettings.guiScale != n) {
            ScaledResolution scaledResolution = new ScaledResolution(this.mc);
            int scaledWidth = scaledResolution.getScaledWidth();
            int scaledHeight = scaledResolution.getScaledHeight();
            this.setWorldAndResolution(this.mc, scaledWidth, scaledHeight);
         }

         if (guiButton.id == 201) {
            this.mc.gameSettings.saveOptions();
            GuiDetailSettingsOF guiDetailSettingsOF = new GuiDetailSettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(guiDetailSettingsOF);
         }

         if (guiButton.id == 202) {
            this.mc.gameSettings.saveOptions();
            GuiQualitySettingsOF guiQualitySettingsOF = new GuiQualitySettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(guiQualitySettingsOF);
         }

         if (guiButton.id == 211) {
            this.mc.gameSettings.saveOptions();
            GuiAnimationSettingsOF guiAnimationSettingsOF = new GuiAnimationSettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(guiAnimationSettingsOF);
         }

         if (guiButton.id == 212) {
            this.mc.gameSettings.saveOptions();
            GuiPerformanceSettingsOF guiPerformanceSettingsOF = new GuiPerformanceSettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(guiPerformanceSettingsOF);
         }

         if (guiButton.id == 222) {
            this.mc.gameSettings.saveOptions();
            GuiOtherSettingsOF guiOtherSettingsOF = new GuiOtherSettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(guiOtherSettingsOF);
         }

         if (guiButton.id == 231) {
            if (Config.isAntialiasing() || Config.isAntialiasingConfigured()) {
               Config.showGuiMessage(I18n.format("of.message.shaders.aa1"), I18n.format("of.message.shaders.aa2"));
               return;
            }

            if (Config.isAnisotropicFiltering()) {
               Config.showGuiMessage(I18n.format("of.message.shaders.af1"), I18n.format("of.message.shaders.af2"));
               return;
            }

            this.mc.gameSettings.saveOptions();
            GuiShaders guiShaders = new GuiShaders(this, this.guiGameSettings);
            this.mc.displayGuiScreen(guiShaders);
         }
      }
   }

   public GuiVideoSettings(GuiScreen parentGuiScreen, GameSettings guiGameSettings) {
      this.parentGuiScreen = parentGuiScreen;
      this.guiGameSettings = guiGameSettings;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 15, 16777215);
      String string = "OptiFine_1.8.8_HD_U_H8";
      String string2 = "HD_U";
      if (string2.equals("HD")) {
         string = "OptiFine HD H8";
      }

      if (string2.equals("HD_U")) {
         string = "OptiFine HD H8 Ultra";
      }

      if (string2.equals("L")) {
         string = "OptiFine H8 Light";
      }

      this.drawString(this.fontRendererObj, string, 2, this.height - 10, 8421504);
      String string3 = "Minecraft 1.8.8";
      int n3 = this.fontRendererObj.calculateNumber(string3);
      this.drawString(this.fontRendererObj, string3, this.width - n3 - 2, this.height - 10, 8421504);
      super.drawScreen(n, n2, f);
      this.tooltipManager.drawTooltips(n, n2, this.buttonList);
   }

   public static int calculateNumber2(GuiButton guiButton) {
      return guiButton.intValue;
   }

   @Override
   public void initGui() {
      this.screenTitle = I18n.format("options.videoTitle");
      this.buttonList.clear();

      for (int i = 0; i < videoOptions.length; i++) {
         GameSettings.Options options = videoOptions[i];
         if (options != null) {
            int n = this.width / 2 - 155 + i % 2 * 160;
            int n2 = this.height / 6 + 21 * (i / 2) - 12;
            if (options.getEnumFloat()) {
               this.buttonList.add(new GuiOptionSliderOF(options.returnEnumOrdinal(), n, n2, options));
            } else {
               this.buttonList.add(new GuiOptionButtonOF(options.returnEnumOrdinal(), n, n2, options, this.guiGameSettings.getKeyBinding(options)));
            }
         }
      }

      int n3 = this.height / 6 + 21 * (videoOptions.length / 2) - 12;
      int n4 = this.width / 2 - 155 + 0;
      this.buttonList.add(new GuiOptionButton(231, n4, n3, I18n.format("of.options.shaders")));
      n4 = this.width / 2 - 155 + 160;
      this.buttonList.add(new GuiOptionButton(202, n4, n3, I18n.format("of.options.quality")));
      n3 += 21;
      n4 = this.width / 2 - 155 + 0;
      this.buttonList.add(new GuiOptionButton(201, n4, n3, I18n.format("of.options.details")));
      n4 = this.width / 2 - 155 + 160;
      this.buttonList.add(new GuiOptionButton(212, n4, n3, I18n.format("of.options.performance")));
      n3 += 21;
      n4 = this.width / 2 - 155 + 0;
      this.buttonList.add(new GuiOptionButton(211, n4, n3, I18n.format("of.options.animations")));
      n4 = this.width / 2 - 155 + 160;
      this.buttonList.add(new GuiOptionButton(222, n4, n3, I18n.format("of.options.other")));
      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168 + 11, I18n.format("gui.done")));
   }
}
