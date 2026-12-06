package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.resources.I18n;

public class GuiYesNo extends GuiScreen {
   public int parentButtonClickedId;
   public String confirmButtonText;
   private int ticksUntilEnable;
   private String messageLine2;
   public String cancelButtonText;
   private final List<String> multilineMessage = Lists.<String>newArrayList();
   public String messageLine1;
   public GuiYesNoCallback parentScreen;

   public GuiYesNo(GuiYesNoCallback parentScreen, String messageLine1, String messageLine2, int parentButtonClickedId) {
      this.parentScreen = parentScreen;
      this.messageLine1 = messageLine1;
      this.messageLine2 = messageLine2;
      this.parentButtonClickedId = parentButtonClickedId;
      this.confirmButtonText = I18n.format("gui.yes");
      this.cancelButtonText = I18n.format("gui.no");
   }

   public GuiYesNo(GuiYesNoCallback parentScreen, String messageLine1, String messageLine2, String confirmButtonText, String cancelButtonText, int parentButtonClickedId) {
      this.parentScreen = parentScreen;
      this.messageLine1 = messageLine1;
      this.messageLine2 = messageLine2;
      this.confirmButtonText = confirmButtonText;
      this.cancelButtonText = cancelButtonText;
      this.parentButtonClickedId = parentButtonClickedId;
   }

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
   public void initGui() {
      this.buttonList.add(new GuiOptionButton(0, this.width / 2 - 155, this.height / 6 + 96, this.confirmButtonText));
      this.buttonList.add(new GuiOptionButton(1, this.width / 2 - 155 + 160, this.height / 6 + 96, this.cancelButtonText));
      this.multilineMessage.clear();
      this.multilineMessage.addAll(this.fontRendererObj.listFormattedStringToWidth(this.messageLine2, this.width - 50));
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.messageLine1, this.width / 2, 70, 16777215);
      int n3 = 90;

      for (String string : this.multilineMessage) {
         this.drawCenteredString(this.fontRendererObj, string, this.width / 2, n3, 16777215);
         n3 += this.fontRendererObj.getHeight();
      }

      super.drawScreen(n, n2, f);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      this.parentScreen.confirmClicked(guiButton.id == 0, this.parentButtonClickedId);
   }
}
