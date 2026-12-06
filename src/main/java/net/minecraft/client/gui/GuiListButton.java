package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

public class GuiListButton extends GuiButton {
   private boolean value;
   private final GuiPageButtonList.GuiResponder guiResponder;
   private String localizationStr;

   public GuiListButton(GuiPageButtonList.GuiResponder guiResponder, int id, int doubleValue2, int doubleValue, String localizationStr, boolean value) {
      super(id, doubleValue2, doubleValue, 150, 20, "");
      this.localizationStr = localizationStr;
      this.value = value;
      this.displayString = this.buildDisplayString();
      this.guiResponder = guiResponder;
   }

   private String buildDisplayString() {
      return I18n.format(this.localizationStr) + ": " + (this.value ? I18n.format("gui.yes") : I18n.format("gui.no"));
   }

   @Override
   public boolean mousePressed(Minecraft minecraft, int n, int n2) {
      if (super.mousePressed(minecraft, n, n2)) {
         this.value = !this.value;
         this.displayString = this.buildDisplayString();
         this.guiResponder.setEntryValue(this.id, this.value);
         return true;
      } else {
         return false;
      }
   }

   public void setValue(boolean flag) {
      this.value = flag;
      this.displayString = this.buildDisplayString();
      this.guiResponder.setEntryValue(this.id, flag);
   }
}
