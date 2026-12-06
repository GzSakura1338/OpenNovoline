package net.minecraft.realms;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiButtonRealmsProxy;
import net.minecraft.util.ResourceLocation;

public class RealmsButton {
   public static final ResourceLocation resourceLocation = new ResourceLocation("textures/gui/widgets.png");
   private GuiButtonRealmsProxy guiButtonRealmsProxy;

   public GuiButton getGuiButtonRealmsProxy() {
      return this.guiButtonRealmsProxy;
   }

   public void handleNumber(int n, int n2) {
   }

   public boolean isActive() {
      return this.guiButtonRealmsProxy.isEnabled();
   }

   public int getYPosition() {
      return this.guiButtonRealmsProxy.getYPosition();
   }

   public void handleString(String string) {
      this.guiButtonRealmsProxy.setDisplayString(string);
   }

   public int getInt(boolean flag) {
      return this.guiButtonRealmsProxy.getInt(flag);
   }

   public int getNumber() {
      return this.guiButtonRealmsProxy.getInt2();
   }

   public int getButtonWidth() {
      return this.guiButtonRealmsProxy.getButtonWidth();
   }

   public void handleInt2(int n, int n2) {
      this.guiButtonRealmsProxy.drawButton(Minecraft.getMinecraft(), n, n2);
   }

   public int getInt2() {
      return this.guiButtonRealmsProxy.getId();
   }

   public RealmsButton(int n, int n2, int n3, int n4, int n5, String string) {
      this.guiButtonRealmsProxy = new GuiButtonRealmsProxy(this, n, n2, n3, string, n4, n5);
   }

   public RealmsButton(int n, int n2, int n3, String string) {
      this.guiButtonRealmsProxy = new GuiButtonRealmsProxy(this, n, n2, n3, string);
   }

   public void handleNumber2(int n, int n2) {
   }

   public void setState(boolean flag) {
      this.guiButtonRealmsProxy.setState(flag);
   }

   public void handleNumber3(int n, int n2) {
   }

   public void drawTexturedModalRect(int n, int n2, int n3, int n4, int n5, int n6) {
      this.guiButtonRealmsProxy.drawTexturedModalRect(n, n2, n3, n4, n5, n6);
   }
}
