package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.WorldInfo;
import org.lwjgl.input.Keyboard;

public class GuiRenameWorld extends GuiScreen {
   private GuiScreen parentScreen;
   private GuiTextField worldNameField;
   private final String saveName;

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("selectWorld.renameTitle"), this.width / 2, 20, 16777215);
      this.drawString(this.fontRendererObj, I18n.format("selectWorld.enterName"), this.width / 2 - 100, 47, 10526880);
      this.worldNameField.drawTextBox();
      super.drawScreen(n, n2, f);
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      this.worldNameField.textboxKeyTyped(c, n);
      ((GuiButton)this.buttonList.get(0)).enabled = !this.worldNameField.getText().trim().isEmpty();
      if (n == 28 || n == 156) {
         this.actionPerformed((GuiButton)this.buttonList.get(0));
      }
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      super.mouseClicked(n, n2, n3);
      this.worldNameField.mouseClicked(n, n2, n3);
   }

   @Override
   public void startClosing() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public void updateScreen() {
      this.worldNameField.updateCursorCounter();
   }

   public GuiRenameWorld(GuiScreen parentScreen, String saveName) {
      this.parentScreen = parentScreen;
      this.saveName = saveName;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id == 1) {
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (guiButton.id == 0) {
            ISaveFormat saveLoader = this.mc.getSaveLoader();
            saveLoader.renameWorld(this.saveName, this.worldNameField.getText().trim());
            this.mc.displayGuiScreen(this.parentScreen);
         }
      }
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 96 + 12, I18n.format("selectWorld.renameButton")));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.format("gui.cancel")));
      ISaveFormat saveLoader = this.mc.getSaveLoader();
      WorldInfo worldInfo = saveLoader.getWorldInfo(this.saveName);
      String worldName = worldInfo.getWorldName();
      this.worldNameField = new GuiTextField(2, this.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
      this.worldNameField.setFocused(true);
      this.worldNameField.setText(worldName);
   }
}
