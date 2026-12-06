package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;

public class GuiErrorScreen extends GuiScreen {
   private String message;
   private String title;

   @Override
   public void initGui() {
      super.initGui();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, 140, I18n.format("gui.cancel")));
   }

   public GuiErrorScreen(String title, String message) {
      this.title = title;
      this.message = message;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      this.mc.displayGuiScreen((GuiScreen)null);
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawGradientRect(0, 0, this.width, this.height, -12574688, -11530224);
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 90, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.message, this.width / 2, 110, 16777215);
      super.drawScreen(n, n2, f);
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
   }
}
