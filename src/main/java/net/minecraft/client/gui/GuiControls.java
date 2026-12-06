package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.Sys;

public class GuiControls extends GuiScreen {
   private static final GameSettings.Options[] optionsArr = new GameSettings.Options[]{
      GameSettings.Options.INVERT_MOUSE, GameSettings.Options.SENSITIVITY, GameSettings.Options.TOUCHSCREEN
   };
   private GuiScreen parentScreen;
   private GuiButton buttonReset;
   public String screenTitle = "Controls";
   private GameSettings options;
   private GuiKeyBindingList keyBindingList;
   public long time;
   public KeyBinding buttonId = null;

   public GuiControls(GuiScreen parentScreen, GameSettings options) {
      this.parentScreen = parentScreen;
      this.options = options;
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.keyBindingList.handleMouseInput();
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.id == 200) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (guiButton.id == 201) {
         for (KeyBinding keyBinding : this.mc.gameSettings.keyBindings) {
            keyBinding.setKeyCode(keyBinding.getKeyCodeDefault());
         }

         KeyBinding.resetKeyBindingArrayAndHash();
      } else if (guiButton.id < 100 && guiButton instanceof GuiOptionButton) {
         this.options.setOptionValue(((GuiOptionButton)guiButton).returnEnumOptions(), 1);
         guiButton.displayString = this.options.getKeyBinding(GameSettings.Options.getEnumOptions(guiButton.id));
      }
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      if (this.buttonId != null) {
         if (n == 1) {
            this.options.setOptionKeyBinding(this.buttonId, 0);
         } else if (n != 0) {
            this.options.setOptionKeyBinding(this.buttonId, n);
         } else if (c > 0) {
            this.options.setOptionKeyBinding(this.buttonId, c + 256);
         }

         this.buttonId = null;
         this.time = Sys.getTime() * 1000L / Sys.getTimerResolution();
         KeyBinding.resetKeyBindingArrayAndHash();
      } else {
         super.keyTyped(c, n);
      }
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      if (n3 != 0 || !this.keyBindingList.mouseReleased(n, n2, n3)) {
         super.mouseReleased(n, n2, n3);
      }
   }

   @Override
   public void initGui() {
      this.keyBindingList = new GuiKeyBindingList(this, this.mc);
      this.buttonList.add(new GuiButton(200, this.width / 2 - 155, this.height - 29, 150, 20, I18n.format("gui.done")));
      this.buttonList.add(this.buttonReset = new GuiButton(201, this.width / 2 - 155 + 160, this.height - 29, 150, 20, I18n.format("controls.resetAll")));
      this.screenTitle = I18n.format("controls.title");
      int n = 0;

      for (GameSettings.Options options : optionsArr) {
         if (options.getEnumFloat()) {
            this.buttonList.add(new GuiOptionSlider(options.returnEnumOrdinal(), this.width / 2 - 155 + n % 2 * 160, 18 + 24 * (n >> 1), options));
         } else {
            this.buttonList
               .add(
                  new GuiOptionButton(
                     options.returnEnumOrdinal(), this.width / 2 - 155 + n % 2 * 160, 18 + 24 * (n >> 1), options, this.options.getKeyBinding(options)
                  )
               );
         }

         n++;
      }
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.keyBindingList.drawScreen(n, n2, f);
      this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 8, 16777215);
      boolean flag = true;

      for (KeyBinding keyBinding : this.options.keyBindings) {
         if (keyBinding.getKeyCode() != keyBinding.getKeyCodeDefault()) {
            flag = false;
            break;
         }
      }

      this.buttonReset.enabled = !flag;
      super.drawScreen(n, n2, f);
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      if (this.buttonId != null) {
         this.options.setOptionKeyBinding(this.buttonId, -100 + n3);
         this.buttonId = null;
         KeyBinding.resetKeyBindingArrayAndHash();
      } else if (n3 != 0 || !this.keyBindingList.mouseClicked(n, n2, n3)) {
         super.mouseClicked(n, n2, n3);
      }
   }
}
