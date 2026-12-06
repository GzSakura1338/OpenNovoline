package net.minecraft.client.gui;

import java.io.IOException;
import java.net.IDN;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

public class GuiScreenAddServer extends GuiScreen {
   private GuiTextField serverNameField;
   private final GuiScreen parentScreen;
   private GuiButton serverResourcePacks;
   private Predicate<String> predicate = string -> {
      if (string.isEmpty()) {
         return true;
      } else {
         String[] stringArray = string.split(":");
         if (stringArray.length == 0) {
            return true;
         } else {
            try {
               String string2 = IDN.toASCII(stringArray[0]);
               return true;
            } catch (IllegalArgumentException illegalArgumentException) {
               return false;
            }
         }
      }
   };
   private GuiTextField serverIPField;
   private final ServerData serverData;

   @Override
   public void keyTyped(char c, int n) throws IOException {
      this.serverNameField.textboxKeyTyped(c, n);
      this.serverIPField.textboxKeyTyped(c, n);
      if (n == 15) {
         this.serverNameField.setFocused(!this.serverNameField.isFocused());
         this.serverIPField.setFocused(!this.serverIPField.isFocused());
      }

      if (n == 28 || n == 156) {
         this.actionPerformed((GuiButton)this.buttonList.get(0));
      }

      ((GuiButton)this.buttonList.get(0)).enabled = !this.serverIPField.getText().isEmpty()
         && this.serverIPField.getText().split(":").length > 0
         && !this.serverNameField.getText().isEmpty();
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      super.mouseClicked(n, n2, n3);
      this.serverIPField.mouseClicked(n, n2, n3);
      this.serverNameField.mouseClicked(n, n2, n3);
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 96 + 18, I18n.format("addServer.add")));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 120 + 18, I18n.format("gui.cancel")));
      this.buttonList
         .add(
            this.serverResourcePacks = new GuiButton(
               2,
               this.width / 2 - 100,
               this.height / 4 + 72,
               I18n.format("addServer.resourcePack") + ": " + this.serverData.getResourceMode().getMotd().getFormattedText()
            )
         );
      this.serverNameField = new GuiTextField(0, this.fontRendererObj, this.width / 2 - 100, 66, 200, 20);
      this.serverNameField.setFocused(true);
      this.serverNameField.setText(this.serverData.serverName);
      this.serverIPField = new GuiTextField(1, this.fontRendererObj, this.width / 2 - 100, 106, 200, 20);
      this.serverIPField.setMaxStringLength(128);
      this.serverIPField.setText(this.serverData.serverIP);
      this.serverIPField.setPredicate(this.predicate);
      ((GuiButton)this.buttonList.get(0)).enabled = !this.serverIPField.getText().isEmpty()
         && this.serverIPField.getText().split(":").length > 0
         && !this.serverNameField.getText().isEmpty();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("addServer.title"), this.width / 2, 17, 16777215);
      this.drawString(this.fontRendererObj, I18n.format("addServer.enterName"), this.width / 2 - 100, 53, 10526880);
      this.drawString(this.fontRendererObj, I18n.format("addServer.enterIp"), this.width / 2 - 100, 94, 10526880);
      this.serverNameField.drawTextBox();
      this.serverIPField.drawTextBox();
      super.drawScreen(n, n2, f);
   }

   @Override
   public void updateScreen() {
      this.serverNameField.updateCursorCounter();
      this.serverIPField.updateCursorCounter();
   }

   @Override
   public void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         if (guiButton.id == 2) {
            this.serverData
               .setResourceMode(
                  ServerData.ServerResourceMode.values()[(this.serverData.getResourceMode().ordinal() + 1) % ServerData.ServerResourceMode.values().length]
               );
            this.serverResourcePacks.displayString = I18n.format("addServer.resourcePack")
               + ": "
               + this.serverData.getResourceMode().getMotd().getFormattedText();
         } else if (guiButton.id == 1) {
            this.parentScreen.confirmClicked(false, 0);
         } else if (guiButton.id == 0) {
            this.serverData.serverName = this.serverNameField.getText();
            this.serverData.serverIP = this.serverIPField.getText();
            this.parentScreen.confirmClicked(true, 0);
         }
      }
   }

   public GuiScreenAddServer(GuiScreen parentScreen, ServerData serverData) {
      this.parentScreen = parentScreen;
      this.serverData = serverData;
   }

   @Override
   public void startClosing() {
      Keyboard.enableRepeatEvents(false);
   }
}
