package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

public class ScreenChatOptions extends GuiScreen {
   private static final GameSettings.Options[] CHAT_OPTIONS = new GameSettings.Options[]{
      GameSettings.Options.CHAT_VISIBILITY,
      GameSettings.Options.CHAT_COLOR,
      GameSettings.Options.CHAT_LINKS,
      GameSettings.Options.CHAT_OPACITY,
      GameSettings.Options.CHAT_LINKS_PROMPT,
      GameSettings.Options.CHAT_SCALE,
      GameSettings.Options.CHAT_HEIGHT_FOCUSED,
      GameSettings.Options.CHAT_HEIGHT_UNFOCUSED,
      GameSettings.Options.CHAT_WIDTH,
      GameSettings.Options.REDUCED_DEBUG_INFO
   };
   private final GuiScreen parentScreen;
   private final GameSettings game_settings;
   private String title;

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id < 100 && guiButton instanceof GuiOptionButton) {
            this.game_settings.setOptionValue(((GuiOptionButton)guiButton).returnEnumOptions(), 1);
            guiButton.displayString = this.game_settings.getKeyBinding(GameSettings.Options.getEnumOptions(guiButton.id));
         }

         if (guiButton.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentScreen);
         }
      }
   }

   @Override
   public void initGui() {
      int n = 0;
      this.title = I18n.format("options.chat.title");

      for (GameSettings.Options options : CHAT_OPTIONS) {
         if (options.getEnumFloat()) {
            this.buttonList.add(new GuiOptionSlider(options.returnEnumOrdinal(), this.width / 2 - 155 + n % 2 * 160, this.height / 6 + 24 * (n >> 1), options));
         } else {
            this.buttonList
               .add(
                  new GuiOptionButton(
                     options.returnEnumOrdinal(),
                     this.width / 2 - 155 + n % 2 * 160,
                     this.height / 6 + 24 * (n >> 1),
                     options,
                     this.game_settings.getKeyBinding(options)
                  )
               );
         }

         n++;
      }

      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 120, I18n.format("gui.done")));
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 20, 16777215);
      super.drawScreen(n, n2, f);
   }

   public ScreenChatOptions(GuiScreen parentScreen, GameSettings game_settings) {
      this.parentScreen = parentScreen;
      this.game_settings = game_settings;
   }
}
