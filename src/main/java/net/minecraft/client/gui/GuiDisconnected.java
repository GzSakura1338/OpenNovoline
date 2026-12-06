package net.minecraft.client.gui;

import wtf.novoline.Novoline;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.render.GuiScaleUtil;
import wtf.novoline.auth.MicrosoftLogin;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IChatComponent;
import net.skidunion.UserInfo;
import wtf.novoline.module.visuals.ClickGUI;

public class GuiDisconnected extends GuiScreen {
   private final GuiScreen parentScreen;
   private GuiButton guiButton;
   private MicrosoftLogin microsoftLogin = new MicrosoftLogin();
   private int textHeight;
   private List<String> multilineMessage;
   private final IChatComponent message;
   private final String reason;
   private ServerData serverData;
   private GuiButton guiButton2;

   private void setState(boolean flag) {
      this.guiButton2.enabled = flag;
      this.guiButton.enabled = flag;
   }

   public GuiDisconnected(GuiScreen parentScreen, String string, IChatComponent message) {
      this.parentScreen = parentScreen;
      this.reason = I18n.format(string);
      this.message = message;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      Novoline novoline = this.mc.getNovoline();
      switch (guiButton.id) {
         case 0:
            this.mc.displayGuiScreen(this.parentScreen);
            break;
         case 1:
            this.run2();
         case 2:
         case 3:
         case 4:
      }
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
      Novoline.getInstance().getAltManager().keyTyped(c, n);
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      int n4 = GuiScaleUtil.scaleXInt(n);
      int n5 = GuiScaleUtil.scaleYInt(n2);
      Novoline.getInstance().getAltManager().mouseReleased(n4, n5);
   }

   private void run2() {
      this.mc.displayGuiScreen(new GuiConnecting(this.parentScreen, this.mc, this.serverData));
   }

   @Override
   public void initGui() {
      ClickGUI module = Modules.CLICKGUI.getModule();
      Novoline novoline = Novoline.getInstance();
      novoline.getNotificationManager().getNotifications().clear();
      this.buttonList.clear();
      this.multilineMessage = this.fontRendererObj.listFormattedStringToWidth(this.message.getFormattedText(), this.width - 50);
      this.textHeight = this.multilineMessage.size() * this.fontRendererObj.getHeight();
      int n = this.width / 2 - 100;
      int n2 = this.height / 2 + this.textHeight / 2 + this.fontRendererObj.getHeight();
      this.buttonList.add(new GuiButton(0, n, n2, I18n.format("gui.toMenu")));
      this.buttonList.add(this.guiButton2 = new GuiButton(1, n, n2 + 25, "Reconnect"));
      this.serverData = this.mc.getNovoline().getServerData();
      this.guiButton2.enabled = this.serverData != null;
      Novoline.getInstance().getAltManager().initPanels();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(
         this.fontRendererObj, this.reason, this.width / 2, this.height / 2 - this.textHeight / 2 - this.fontRendererObj.getHeight() * 2, 11184810
      );
      int n3 = this.height / 2 - this.textHeight / 2;
      if (this.multilineMessage != null) {
         for (String string : this.multilineMessage) {
            this.drawCenteredString(this.fontRendererObj, string, this.width / 2, n3, 16777215);
            n3 += this.fontRendererObj.getHeight();
         }
      }

      int n4 = this.height / 2 + this.textHeight / 2 + this.fontRendererObj.getHeight();
      if (this.mc.session != null && this.serverData != null) {
         this.fontRendererObj
            .drawString(
               "Playing on: " + this.mc.session.getUsername() + " | " + this.serverData.serverIP,
               this.width / 2 - this.fontRendererObj.calculateNumber("Playing on: " + this.mc.session.getUsername() + " | " + this.serverData.serverIP) / 2,
               n4 + 51,
               -1
            );
      }

      double d = GuiScaleUtil.getInverseScale(true);
      int n5 = GuiScaleUtil.scaleXInt(n);
      int n6 = GuiScaleUtil.scaleYInt(n2);
      Novoline.getInstance().getAltManager().draw(n5, n6);
      GuiScaleUtil.undoScale(d);
      super.drawScreen(n, n2, f);
   }

   public List<String> getMultilineMessage() {
      return this.multilineMessage;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      int n4 = GuiScaleUtil.scaleXInt(n);
      int n5 = GuiScaleUtil.scaleYInt(n2);
      Novoline.getInstance().getAltManager().mouseClicked(n4, n5, n3);
      super.mouseClicked(n, n2, n3);
   }

   public boolean isEnabled() {
      int n = Integer.parseInt(UserInfo.rank);
      return n == 1 || n == 2 || n == 4 || n == 5;
   }
}
