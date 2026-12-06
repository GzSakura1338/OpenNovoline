package net.minecraft.realms;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;

public class RealmsEditBox {
   private final GuiTextField guiTextField;

   public boolean isFocused() {
      return this.guiTextField.isFocused();
   }

   public void drawTextBox() {
      this.guiTextField.drawTextBox();
   }

   public void setEnabled(boolean flag) {
      this.guiTextField.setEnabled(flag);
   }

   public void updateCursorCounter() {
      this.guiTextField.updateCursorCounter();
   }

   public RealmsEditBox(int n, int n2, int n3, int n4, int n5) {
      this.guiTextField = new GuiTextField(n, Minecraft.getMinecraft().fontRendererObj, n2, n3, n4, n5);
   }

   public void setFocused(boolean flag) {
      this.guiTextField.setFocused(flag);
   }

   public void mouseClicked(int n, int n2, int n3) {
      this.guiTextField.mouseClicked(n, n2, n3);
   }

   public void setMaxStringLength(int n) {
      this.guiTextField.setMaxStringLength(n);
   }

   public void setText(String string) {
      this.guiTextField.setText(string);
   }

   public String getText() {
      return this.guiTextField.getText();
   }

   public void handleChar(char c, int n) {
      this.guiTextField.textboxKeyTyped(c, n);
   }
}
