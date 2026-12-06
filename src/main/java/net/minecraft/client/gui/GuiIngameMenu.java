package net.minecraft.client.gui;

import wtf.novoline.gui.NovolineMainMenu;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.gui.achievement.GuiStats;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.resources.I18n;

public class GuiIngameMenu extends GuiScreen {
   private int visibleTime;
   private int saveStep;

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.visibleTime++;
   }

   @Override
   public void actionPerformed(GuiButton guiButton) {
      switch (guiButton.id) {
         case 0:
            this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
            break;
         case 1:
            if (this.mc.theWorld != null) {
               this.mc.theWorld.sendQuittingDisconnectingPacket();
               this.mc.theWorld = null;
            }

            this.mc.displayGuiScreen(new NovolineMainMenu());
            guiButton.enabled = false;
         case 2:
         case 3:
         default:
            break;
         case 4:
            this.mc.displayGuiScreen(null);
            this.mc.setIngameFocus();
            break;
         case 5:
            this.mc.displayGuiScreen(new GuiAchievements(this, this.mc.thePlayer.getStatWriter()));
            break;
         case 6:
            this.mc.displayGuiScreen(new GuiStats(this, this.mc.thePlayer.getStatWriter()));
            break;
         case 7:
            this.mc.displayGuiScreen(new GuiShareToLan(this));
            break;
         case 8:
            this.mc.theWorld.sendQuittingDisconnectingPacket();
            this.mc.displayGuiScreen(new GuiConnecting(this.mc.guiScreen, this.mc, this.mc.getCurrentServerData()));
      }
   }

   @Override
   public void initGui() {
      this.saveStep = 0;
      this.buttonList.clear();
      int n = -16;
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 120 + n, I18n.format("menu.returnToMenu")));
      if (!this.mc.isIntegratedServerRunning()) {
         ((GuiButton)this.buttonList.get(0)).displayString = I18n.format("menu.disconnect");
      }

      this.buttonList.add(new GuiButton(4, this.width / 2 - 100, this.height / 4 + 24 + n, I18n.format("menu.returnToGame")));
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 96 + n, 98, 20, I18n.format("menu.options")));
      GuiButton guiButton;
      this.buttonList.add(guiButton = new GuiButton(7, this.width / 2 + 2, this.height / 4 + 96 + n, 98, 20, I18n.format("menu.shareToLan")));
      this.buttonList.add(new GuiButton(5, this.width / 2 - 100, this.height / 4 + 48 + n, 98, 20, I18n.format("gui.achievements")));
      this.buttonList.add(new GuiButton(6, this.width / 2 + 2, this.height / 4 + 48 + n, 98, 20, I18n.format("gui.stats")));
      GuiButton guiButton2;
      this.buttonList.add(guiButton2 = new GuiButton(8, this.width / 2 - 100, this.height / 4 + 73 + n, "Reconnect"));
      boolean flag = this.mc.isSingleplayer() && !this.mc.getIntegratedServer().getPublic();
      guiButton2.enabled = !flag;
      guiButton.enabled = flag;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("menu.game"), this.width / 2, 40, 16777215);
      super.drawScreen(n, n2, f);
   }
}
