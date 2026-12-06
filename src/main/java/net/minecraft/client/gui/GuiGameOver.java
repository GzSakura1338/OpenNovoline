package net.minecraft.client.gui;

import wtf.novoline.gui.NovolineMainMenu;
import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

public class GuiGameOver extends GuiScreen implements GuiYesNoCallback {
   private int enableButtonsTimer;
   private boolean unusedFlag = false;

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.enableButtonsTimer++;
      if (this.enableButtonsTimer == 20) {
         for (GuiButton guiButton : this.buttonList) {
            guiButton.enabled = true;
         }
      }
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawGradientRect(0, 0, this.width, this.height, 1615855616, -1602211792);
      GL11.glPushMatrix();
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      boolean hardcoreModeEnabled = this.mc.theWorld.getWorldInfo().isHardcoreModeEnabled();
      String string = hardcoreModeEnabled ? I18n.format("deathScreen.title.hardcore") : I18n.format("deathScreen.title");
      this.drawCenteredString(this.fontRendererObj, string, this.width / 2 / 2, 30, 16777215);
      GL11.glPopMatrix();
      if (hardcoreModeEnabled) {
         this.drawCenteredString(this.fontRendererObj, I18n.format("deathScreen.hardcoreInfo"), this.width / 2, 144, 16777215);
      }

      this.drawCenteredString(
         this.fontRendererObj,
         I18n.format("deathScreen.score") + ": " + EnumChatFormatting.YELLOW + this.mc.thePlayer.getScore(),
         this.width / 2,
         100,
         16777215
      );
      super.drawScreen(n, n2, f);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      switch (guiButton.id) {
         case 0:
            this.mc.thePlayer.respawnPlayer();
            this.mc.displayGuiScreen(null);
            break;
         case 1:
            if (this.mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) {
               this.mc.displayGuiScreen(new NovolineMainMenu());
            } else {
               GuiYesNo guiYesNo = new GuiYesNo(
                  this, I18n.format("deathScreen.quit.confirm"), "", I18n.format("deathScreen.titleScreen"), I18n.format("deathScreen.respawn"), 0
               );
               this.mc.displayGuiScreen(guiYesNo);
               guiYesNo.setButtonDelay(20);
            }
      }
   }

   @Override
   public void initGui() {
      this.buttonList.clear();
      if (this.mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) {
         if (this.mc.isIntegratedServerRunning()) {
            this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 96, I18n.format("deathScreen.deleteWorld")));
         } else {
            this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 96, I18n.format("deathScreen.leaveServer")));
         }
      } else {
         this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 72, I18n.format("deathScreen.respawn")));
         this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 96, I18n.format("deathScreen.titleScreen")));
         if (this.mc.getSession() == null) {
            ((GuiButton)this.buttonList.get(1)).enabled = false;
         }
      }

      for (GuiButton guiButton : this.buttonList) {
         guiButton.enabled = false;
      }
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   @Override
   public void confirmClicked(boolean flag, int n) {
      if (flag) {
         this.mc.theWorld.sendQuittingDisconnectingPacket();
         this.mc.loadWorld(null);
         this.mc.displayGuiScreen(new NovolineMainMenu());
      } else {
         this.mc.thePlayer.respawnPlayer();
         this.mc.displayGuiScreen(null);
      }
   }
}
