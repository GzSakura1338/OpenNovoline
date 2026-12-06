package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;

public class GuiConfirmOpenLink extends GuiYesNo {
   private final String linkText;
   private final String openLinkWarning;
   private boolean showSecurityWarning = true;
   private final String copyLinkButtonText;

   public GuiConfirmOpenLink(GuiYesNoCallback parentScreen, String messageLine2, int parentButtonClickedId) {
      super(parentScreen, I18n.format("chat.link.confirm"), messageLine2, parentButtonClickedId);
      this.confirmButtonText = I18n.format("gui.yes");
      this.cancelButtonText = I18n.format("gui.no");
      this.copyLinkButtonText = I18n.format("chat.copy");
      this.openLinkWarning = I18n.format("chat.link.warning");
      this.linkText = messageLine2;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.id == 2) {
         this.copyLinkToClipboard();
      }

      this.parentScreen.confirmClicked(guiButton.id == 0, this.parentButtonClickedId);
   }

   @Override
   public void initGui() {
      super.initGui();
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 50 - 105, this.height / 6 + 96, 100, 20, this.confirmButtonText));
      this.buttonList.add(new GuiButton(2, this.width / 2 - 50, this.height / 6 + 96, 100, 20, this.copyLinkButtonText));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 50 + 105, this.height / 6 + 96, 100, 20, this.cancelButtonText));
   }

   public void disableSecurityWarning() {
      this.showSecurityWarning = false;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      super.drawScreen(n, n2, f);
      if (this.showSecurityWarning) {
         this.drawCenteredString(this.fontRendererObj, this.openLinkWarning, this.width / 2, 110, 16764108);
      }
   }

   public void copyLinkToClipboard() {
      GuiScreen.setClipboardString(this.linkText);
   }
}
