package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.stream.IStream;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.EnumDifficulty;
import org.checkerframework.checker.nullness.qual.NonNull;

public class GuiOptions extends GuiScreen implements GuiYesNoCallback {
   private static final GameSettings.Options[] OPTIONS = new GameSettings.Options[]{GameSettings.Options.FOV};
   private final GameSettings game_settings_1;
   private GuiLockIconButton difficultyLockButton;
   private GuiButton difficultyButton;
   public String screenTitle = "Options";
   private final GuiScreen parentScreen;

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 15, 16777215);
      super.drawScreen(n, n2, f);
   }

   public GuiOptions(GuiScreen parentScreen, GameSettings game_settings_1) {
      this.parentScreen = parentScreen;
      this.game_settings_1 = game_settings_1;
   }

   public String getDifficultyText(EnumDifficulty enumDifficulty) {
      ChatComponentText chatComponentText = new ChatComponentText("");
      chatComponentText.appendSibling(new ChatComponentTranslation("options.difficulty"));
      chatComponentText.appendText(": ");
      chatComponentText.appendSibling(new ChatComponentTranslation(enumDifficulty.getDifficultyResourceKey()));
      return chatComponentText.getFormattedText();
   }

   @Override
   public void confirmClicked(boolean flag, int n) {
      this.mc.displayGuiScreen(this);
      if (n == 109 && flag && this.mc.theWorld != null) {
         this.mc.theWorld.getWorldInfo().setDifficultyLocked(true);
         this.difficultyLockButton.setLocked(true);
         this.difficultyLockButton.enabled = false;
         this.difficultyButton.enabled = false;
      }
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id < 100 && guiButton instanceof GuiOptionButton) {
            GameSettings.Options options = ((GuiOptionButton)guiButton).returnEnumOptions();
            this.game_settings_1.setOptionValue(options, 1);
            guiButton.displayString = this.game_settings_1.getKeyBinding(GameSettings.Options.getEnumOptions(guiButton.id));
         }

         if (guiButton.id == 108) {
            this.mc.theWorld.getWorldInfo().setDifficulty(EnumDifficulty.getDifficultyEnum(this.mc.theWorld.getDifficulty().getDifficultyId() + 1));
            this.difficultyButton.displayString = this.getDifficultyText(this.mc.theWorld.getDifficulty());
         }

         if (guiButton.id == 109) {
            this.mc
               .displayGuiScreen(
                  new GuiYesNo(
                     this,
                     new ChatComponentTranslation("difficulty.lock.title").getFormattedText(),
                     new ChatComponentTranslation(
                           "difficulty.lock.question", new ChatComponentTranslation(this.mc.theWorld.getWorldInfo().getDifficulty().getDifficultyResourceKey())
                        )
                        .getFormattedText(),
                     109
                  )
               );
         }

         if (guiButton.id == 110) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiCustomizeSkin(this));
         }

         if (guiButton.id == 8675309) {
            this.mc.entityRenderer.activateNextShader();
         }

         if (guiButton.id == 101) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiVideoSettings(this, this.game_settings_1));
         }

         if (guiButton.id == 100) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiControls(this, this.game_settings_1));
         }

         if (guiButton.id == 102) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiLanguage(this, this.game_settings_1, this.mc.getLanguageManager()));
         }

         if (guiButton.id == 103) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new ScreenChatOptions(this, this.game_settings_1));
         }

         if (guiButton.id == 104) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiSnooper(this, this.game_settings_1));
         }

         if (guiButton.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentScreen);
         }

         if (guiButton.id == 105) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiScreenResourcePacks(this));
         }

         if (guiButton.id == 106) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiScreenOptionsSounds(this, this.game_settings_1));
         }

         if (guiButton.id == 107) {
            this.mc.gameSettings.saveOptions();
            IStream iStream = this.mc.getIStream();
            if (iStream.isActive9() && iStream.isActive6()) {
               this.mc.displayGuiScreen(new GuiStreamOptions(this, this.game_settings_1));
            } else {
               GuiStreamUnavailable.handleGuiScreen(this);
            }
         }
      }
   }

   @Override
   public void initGui() {
      int n = 0;
      this.screenTitle = I18n.format("options.title");

      for (GameSettings.Options options : OPTIONS) {
         if (options.getEnumFloat()) {
            this.buttonList
               .add(new GuiOptionSlider(options.returnEnumOrdinal(), this.width / 2 - 155 + n % 2 * 160, this.height / 6 - 12 + 24 * (n >> 1), options));
         } else {
            GuiOptionButton guiOptionButton = new GuiOptionButton(
               options.returnEnumOrdinal(),
               this.width / 2 - 155 + n % 2 * 160,
               this.height / 6 - 12 + 24 * (n >> 1),
               options,
               this.game_settings_1.getKeyBinding(options)
            );
            this.buttonList.add(guiOptionButton);
         }

         n++;
      }

      if (this.mc.theWorld != null) {
         EnumDifficulty difficulty = this.mc.theWorld.getDifficulty();
         this.difficultyButton = new GuiButton(
            108, this.width / 2 - 155 + n % 2 * 160, this.height / 6 - 12 + 24 * (n >> 1), 150, 20, this.getDifficultyText(difficulty)
         );
         this.buttonList.add(this.difficultyButton);
         if (this.mc.isSingleplayer() && !this.mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) {
            this.difficultyButton.setWidth(this.difficultyButton.getButtonWidth() - 20);
            this.difficultyLockButton = new GuiLockIconButton(
               109, (int)this.difficultyButton.doubleValue2 + this.difficultyButton.getButtonWidth(), (int)this.difficultyButton.doubleValue
            );
            this.buttonList.add(this.difficultyLockButton);
            this.difficultyLockButton.setLocked(this.mc.theWorld.getWorldInfo().isDifficultyLocked());
            this.difficultyLockButton.enabled = !this.difficultyLockButton.isLocked();
            this.difficultyButton.enabled = !this.difficultyLockButton.isLocked();
         } else {
            this.difficultyButton.enabled = false;
         }
      }

      this.buttonList.add(new GuiButton(110, this.width / 2 - 155, this.height / 6 + 48 - 6, 150, 20, I18n.format("options.skinCustomisation")));
      this.buttonList
         .add(
            new GuiButton(8675309, this.width / 2 + 5, this.height / 6 + 48 - 6, 150, 20, "Super Secret Settings...") {
               @Override
               public void playPressSound(@NonNull SoundHandler soundHandler) {
                  SoundEventAccessorComposite soundEventAccessorComposite = soundHandler.getRandomSoundFromCategories(
                     SoundCategory.ANIMALS, SoundCategory.BLOCKS, SoundCategory.MOBS, SoundCategory.PLAYERS, SoundCategory.WEATHER
                  );
                  if (soundEventAccessorComposite != null) {
                     soundHandler.playSound(PositionedSoundRecord.create(soundEventAccessorComposite.getSoundEventLocation(), 0.5F));
                  }
               }
            }
         );
      this.buttonList.add(new GuiButton(106, this.width / 2 - 155, this.height / 6 + 72 - 6, 150, 20, I18n.format("options.sounds")));
      this.buttonList.add(new GuiButton(107, this.width / 2 + 5, this.height / 6 + 72 - 6, 150, 20, I18n.format("options.stream")));
      this.buttonList.add(new GuiButton(101, this.width / 2 - 155, this.height / 6 + 96 - 6, 150, 20, I18n.format("options.video")));
      this.buttonList.add(new GuiButton(100, this.width / 2 + 5, this.height / 6 + 96 - 6, 150, 20, I18n.format("options.controls")));
      this.buttonList.add(new GuiButton(102, this.width / 2 - 155, this.height / 6 + 120 - 6, 150, 20, I18n.format("options.language")));
      this.buttonList.add(new GuiButton(103, this.width / 2 + 5, this.height / 6 + 120 - 6, 150, 20, I18n.format("options.chat.title")));
      this.buttonList.add(new GuiButton(105, this.width / 2 - 155, this.height / 6 + 144 - 6, 150, 20, I18n.format("options.resourcepack")));
      this.buttonList.add(new GuiButton(104, this.width / 2 + 5, this.height / 6 + 144 - 6, 150, 20, I18n.format("options.snooper.view")));
      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168, I18n.format("gui.done")));
   }
}
