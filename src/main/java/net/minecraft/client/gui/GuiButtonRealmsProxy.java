package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.realms.RealmsButton;

public class GuiButtonRealmsProxy extends GuiButton {
   private RealmsButton realmsButton;

   public GuiButtonRealmsProxy(RealmsButton realmsButton, int id, int doubleValue2, int doubleValue, String displayString) {
      super(id, doubleValue2, doubleValue, displayString);
      this.realmsButton = realmsButton;
   }

   public int getInt(boolean flag) {
      return super.getHoverState(flag);
   }

   public RealmsButton getRealmsButton() {
      return this.realmsButton;
   }

   @Override
   public int getHoverState(boolean flag) {
      return this.realmsButton.getInt(flag);
   }

   @Override
   public void mouseDragged(Minecraft minecraft, int n, int n2) {
      this.realmsButton.handleNumber3(n, n2);
   }

   public int getId() {
      return super.id;
   }

   @Override
   public boolean mousePressed(Minecraft minecraft, int n, int n2) {
      if (super.mousePressed(minecraft, n, n2)) {
         this.realmsButton.handleNumber2(n, n2);
      }

      return super.mousePressed(minecraft, n, n2);
   }

   public int getYPosition() {
      return (int)super.doubleValue;
   }

   public GuiButtonRealmsProxy(RealmsButton realmsButton, int id, int doubleValue2, int doubleValue, String displayString, int intValue, int yPosition) {
      super(id, doubleValue2, doubleValue, intValue, yPosition, displayString);
      this.realmsButton = realmsButton;
   }

   public int getInt2() {
      return this.yPosition;
   }

   public void setState(boolean flag) {
      super.enabled = flag;
   }

   @Override
   public int getButtonWidth() {
      return super.getButtonWidth();
   }

   @Override
   public void mouseReleased(int n, int n2) {
      this.realmsButton.handleNumber(n, n2);
   }

   public boolean isEnabled() {
      return super.enabled;
   }

   public void setDisplayString(String string) {
      super.displayString = string;
   }
}
