package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;

public class GuiStreamOptions extends GuiScreen {
   private static final GameSettings.Options[] optionsArray = new GameSettings.Options[]{
      GameSettings.Options.STREAM_BYTES_PER_PIXEL,
      GameSettings.Options.STREAM_FPS,
      GameSettings.Options.STREAM_KBPS,
      GameSettings.Options.STREAM_SEND_METADATA,
      GameSettings.Options.STREAM_VOLUME_MIC,
      GameSettings.Options.STREAM_VOLUME_SYSTEM,
      GameSettings.Options.STREAM_MIC_TOGGLE_BEHAVIOR,
      GameSettings.Options.STREAM_COMPRESSION
   };
   private static final GameSettings.Options[] optionsArray2 = new GameSettings.Options[]{
      GameSettings.Options.STREAM_CHAT_ENABLED, GameSettings.Options.STREAM_CHAT_USER_FILTER
   };
   private int intValue;
   private final GuiScreen guiScreen;
   private boolean flag = false;
   private String text;
   private final GameSettings gameSettings;
   private String text2;

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.text2, this.width / 2, 20, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.text, this.width / 2, this.intValue, 16777215);
      if (this.flag) {
         this.drawCenteredString(
            this.fontRendererObj,
            EnumChatFormatting.RED + I18n.format("options.stream.changes"),
            this.width / 2,
            20 + this.fontRendererObj.getHeight(),
            16777215
         );
      }

      super.drawScreen(n, n2, f);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id < 100 && guiButton instanceof GuiOptionButton) {
            GameSettings.Options options = ((GuiOptionButton)guiButton).returnEnumOptions();
            this.gameSettings.setOptionValue(options, 1);
            guiButton.displayString = this.gameSettings.getKeyBinding(GameSettings.Options.getEnumOptions(guiButton.id));
            if (this.mc.getIStream().isActive() && options != GameSettings.Options.STREAM_CHAT_ENABLED && options != GameSettings.Options.STREAM_CHAT_USER_FILTER) {
               this.flag = true;
            }
         } else if (guiButton instanceof GuiOptionSlider) {
            if (guiButton.id == GameSettings.Options.STREAM_VOLUME_MIC.returnEnumOrdinal()) {
               this.mc.getIStream().update3();
            } else if (guiButton.id == GameSettings.Options.STREAM_VOLUME_SYSTEM.returnEnumOrdinal()) {
               this.mc.getIStream().update3();
            } else if (this.mc.getIStream().isActive()) {
               this.flag = true;
            }
         }

         if (guiButton.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.guiScreen);
         } else if (guiButton.id == 201) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiIngestServers(this));
         }
      }
   }

   public GuiStreamOptions(GuiScreen guiScreen, GameSettings gameSettings) {
      this.guiScreen = guiScreen;
      this.gameSettings = gameSettings;
   }

   @Override
   public void initGui() {
      int n = 0;
      this.text2 = I18n.format("options.stream.title");
      this.text = I18n.format("options.stream.chat.title");

      for (GameSettings.Options options : optionsArray) {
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
                     this.gameSettings.getKeyBinding(options)
                  )
               );
         }

         n++;
      }

      if (n % 2 == 1) {
         n++;
      }

      this.intValue = this.height / 6 + 24 * (n >> 1) + 6;
      n += 2;

      for (GameSettings.Options options2 : optionsArray2) {
         if (options2.getEnumFloat()) {
            this.buttonList
               .add(new GuiOptionSlider(options2.returnEnumOrdinal(), this.width / 2 - 155 + n % 2 * 160, this.height / 6 + 24 * (n >> 1), options2));
         } else {
            this.buttonList
               .add(
                  new GuiOptionButton(
                     options2.returnEnumOrdinal(),
                     this.width / 2 - 155 + n % 2 * 160,
                     this.height / 6 + 24 * (n >> 1),
                     options2,
                     this.gameSettings.getKeyBinding(options2)
                  )
               );
         }

         n++;
      }

      this.buttonList.add(new GuiButton(200, this.width / 2 - 155, this.height / 6 + 168, 150, 20, I18n.format("gui.done")));
      GuiButton guiButton = new GuiButton(201, this.width / 2 + 5, this.height / 6 + 168, 150, 20, I18n.format("options.stream.ingestSelection"));
      guiButton.enabled = this.mc.getIStream().isActive7() && this.mc.getIStream().getArray().length > 0 || this.mc.getIStream().isActive4();
      this.buttonList.add(guiButton);
   }
}
