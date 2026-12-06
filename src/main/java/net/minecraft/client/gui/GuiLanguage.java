package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.Language;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.client.settings.GameSettings;

public class GuiLanguage extends GuiScreen {
   private final LanguageManager languageManager;
   private GuiLanguage.List list;
   private GuiOptionButton confirmSettingsBtn;
   public GuiScreen parentScreen;
   private final GameSettings game_settings_3;
   private GuiOptionButton forceUnicodeFontBtn;

   public static GuiOptionButton confirmSettingsBtnOf(GuiLanguage guiLanguage) {
      return guiLanguage.confirmSettingsBtn;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.list.drawScreen(n, n2, f);
      this.drawCenteredString(this.fontRendererObj, I18n.format("options.language"), this.width / 2, 16, 16777215);
      this.drawCenteredString(this.fontRendererObj, "(" + I18n.format("options.languageWarning") + ")", this.width / 2, this.height - 56, 8421504);
      super.drawScreen(n, n2, f);
   }

   public static LanguageManager languageManagerOf(GuiLanguage guiLanguage) {
      return guiLanguage.languageManager;
   }

   public static GuiOptionButton forceUnicodeFontBtnOf(GuiLanguage guiLanguage) {
      return guiLanguage.forceUnicodeFontBtn;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         switch (guiButton.id) {
            case 5:
               break;
            case 6:
               this.mc.displayGuiScreen(this.parentScreen);
               break;
            case 100:
               if (guiButton instanceof GuiOptionButton) {
                  this.game_settings_3.setOptionValue(((GuiOptionButton)guiButton).returnEnumOptions(), 1);
                  guiButton.displayString = this.game_settings_3.getKeyBinding(GameSettings.Options.FORCE_UNICODE_FONT);
                  ScaledResolution scaledResolution = new ScaledResolution(this.mc);
                  int scaledWidth = scaledResolution.getScaledWidth();
                  int scaledHeight = scaledResolution.getScaledHeight();
                  this.setWorldAndResolution(this.mc, scaledWidth, scaledHeight);
               }
               break;
            default:
               this.list.actionPerformed(guiButton);
         }
      }
   }

   public GuiLanguage(GuiScreen parentScreen, GameSettings game_settings_3, LanguageManager languageManager) {
      this.parentScreen = parentScreen;
      this.game_settings_3 = game_settings_3;
      this.languageManager = languageManager;
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.list.handleMouseInput();
   }

   public static GameSettings game_settings_3Of(GuiLanguage guiLanguage) {
      return guiLanguage.game_settings_3;
   }

   @Override
   public void initGui() {
      this.buttonList
         .add(
            this.forceUnicodeFontBtn = new GuiOptionButton(
               100,
               this.width / 2 - 155,
               this.height - 38,
               GameSettings.Options.FORCE_UNICODE_FONT,
               this.game_settings_3.getKeyBinding(GameSettings.Options.FORCE_UNICODE_FONT)
            )
         );
      this.buttonList.add(this.confirmSettingsBtn = new GuiOptionButton(6, this.width / 2 - 155 + 160, this.height - 38, I18n.format("gui.done")));
      this.list = new GuiLanguage.List(this.mc);
      this.list.registerScrollButtons(7, 8);
   }

   public class List extends GuiSlot {
      private final Map<String, Language> languageMap;
      private final java.util.List<String> langCodeList = Lists.<String>newArrayList();

      @Override
      public void elementClicked(int n, boolean flag, int n2, int n3) {
         Language language = (Language)this.languageMap.get(this.langCodeList.get(n));
         GuiLanguage.languageManagerOf(GuiLanguage.this).setCurrentLanguage(language);
         GuiLanguage.game_settings_3Of(GuiLanguage.this).language = language.getLanguageCode();
         this.mc2.refreshResources();
         GuiLanguage.this.fontRendererObj
            .setUnicodeFlag(
               GuiLanguage.languageManagerOf(GuiLanguage.this).isCurrentLocaleUnicode()
                  || GuiLanguage.game_settings_3Of(GuiLanguage.this).forceUnicodeFont
            );
         GuiLanguage.this.fontRendererObj.setBidiFlag(GuiLanguage.languageManagerOf(GuiLanguage.this).isCurrentLanguageBidirectional());
         GuiLanguage.confirmSettingsBtnOf(GuiLanguage.this).displayString = I18n.format("gui.done");
         GuiLanguage.forceUnicodeFontBtnOf(GuiLanguage.this).displayString = GuiLanguage.game_settings_3Of(GuiLanguage.this)
            .getKeyBinding(GameSettings.Options.FORCE_UNICODE_FONT);
         GuiLanguage.game_settings_3Of(GuiLanguage.this).saveOptions();
      }

      @Override
      public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
         GuiLanguage.this.fontRendererObj.setBidiFlag(true);
         GuiLanguage.this.drawCenteredString(
            GuiLanguage.this.fontRendererObj, ((Language)this.languageMap.get(this.langCodeList.get(n))).toString(), this.width / 2, n3 + 1, 16777215
         );
         GuiLanguage.this.fontRendererObj.setBidiFlag(GuiLanguage.languageManagerOf(GuiLanguage.this).getCurrentLanguage().isBidirectional());
      }

      @Override
      public void drawBackground() {
         GuiLanguage.this.drawDefaultBackground();
      }

      @Override
      public int getSize() {
         return this.langCodeList.size();
      }

      @Override
      public int getContentHeight() {
         return this.getSize() * 18;
      }

      public List(Minecraft mc2) {
         super(mc2, GuiLanguage.this.width, GuiLanguage.this.height, 32, GuiLanguage.this.height - 65 + 4, 18);
         this.languageMap = Maps.<String, Language>newHashMap();

         for (Language language : GuiLanguage.languageManagerOf(GuiLanguage.this).getLanguages()) {
            this.languageMap.put(language.getLanguageCode(), language);
            this.langCodeList.add(language.getLanguageCode());
         }
      }

      @Override
      public boolean isSelected(int n) {
         return ((String)this.langCodeList.get(n)).equals(GuiLanguage.languageManagerOf(GuiLanguage.this).getCurrentLanguage().getLanguageCode());
      }
   }
}
