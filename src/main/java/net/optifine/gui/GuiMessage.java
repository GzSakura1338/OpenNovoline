package net.optifine.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.src.Config;

public class GuiMessage extends GuiScreen {
   private int ticksUntilEnable;
   private String messageLine1;
   private GuiScreen parentScreen;
   private final List listLines2 = Lists.newArrayList();
   public String confirmButtonText;
   private String messageLine2;

   @Override
   public void updateScreen() {
      super.updateScreen();
      if (--this.ticksUntilEnable == 0) {
         for (GuiButton guiButton : this.buttonList) {
            guiButton.enabled = true;
         }
      }
   }

   public void setButtonDelay(int n) {
      this.ticksUntilEnable = n;

      for (GuiButton guiButton : this.buttonList) {
         guiButton.enabled = false;
      }
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      Config.getMinecraft().displayGuiScreen(this.parentScreen);
   }

   public GuiMessage(GuiScreen parentScreen, String messageLine1, String messageLine2) {
      this.parentScreen = parentScreen;
      this.messageLine1 = messageLine1;
      this.messageLine2 = messageLine2;
      this.confirmButtonText = I18n.format("gui.done");
   }

   @Override
   public void initGui() {
      this.buttonList.add(new GuiOptionButton(0, this.width / 2 - 74, this.height / 6 + 96, this.confirmButtonText));
      this.listLines2.clear();
      this.listLines2.addAll(this.fontRendererObj.listFormattedStringToWidth(this.messageLine2, this.width - 50));
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.messageLine1, this.width / 2, 70, 16777215);
      int n3 = 90;

      for (Object object : this.listLines2) {
         this.drawCenteredString(this.fontRendererObj, (String)object, this.width / 2, n3, 16777215);
         n3 += this.fontRendererObj.getHeight();
      }

      super.drawScreen(n, n2, f);
   }
}
