package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

public class GuiScreenServerList extends GuiScreen {
   private final ServerData serverData;
   private final GuiScreen parentScreen;
   private GuiTextField serverAddressField;

   @Override
   public void keyTyped(char c, int n) throws IOException {
      if (this.serverAddressField.textboxKeyTyped(c, n)) {
         ((GuiButton)this.buttonList.get(0)).enabled = !this.serverAddressField.getText().isEmpty() && this.serverAddressField.getText().split(":").length > 0;
      } else if (n == 28 || n == 156) {
         this.actionPerformed((GuiButton)this.buttonList.get(0));
      }
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      super.mouseClicked(n, n2, n3);
      this.serverAddressField.mouseClicked(n, n2, n3);
   }

   public GuiScreenServerList(GuiScreen parentScreen, ServerData serverData) {
      this.parentScreen = parentScreen;
      this.serverData = serverData;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id == 1) {
            this.parentScreen.confirmClicked(false, 0);
         } else if (guiButton.id == 0) {
            this.serverData.serverIP = this.serverAddressField.getText();
            this.parentScreen.confirmClicked(true, 0);
         }
      }
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 96 + 12, I18n.format("selectServer.select")));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.format("gui.cancel")));
      this.serverAddressField = new GuiTextField(2, this.fontRendererObj, this.width / 2 - 100, 116, 200, 20);
      this.serverAddressField.setMaxStringLength(128);
      this.serverAddressField.setFocused(true);
      this.serverAddressField.setText(this.mc.gameSettings.lastServer);
      ((GuiButton)this.buttonList.get(0)).enabled = !this.serverAddressField.getText().isEmpty() && this.serverAddressField.getText().split(":").length > 0;
   }

   @Override
   public void startClosing() {
      Keyboard.enableRepeatEvents(false);
      this.mc.gameSettings.lastServer = this.serverAddressField.getText();
      this.mc.gameSettings.saveOptions();
   }

   @Override
   public void updateScreen() {
      this.serverAddressField.updateCursorCounter();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("selectServer.direct"), this.width / 2, 20, 16777215);
      this.drawString(this.fontRendererObj, I18n.format("addServer.enterIp"), this.width / 2 - 100, 100, 10526880);
      this.serverAddressField.drawTextBox();
      super.drawScreen(n, n2, f);
   }
}
