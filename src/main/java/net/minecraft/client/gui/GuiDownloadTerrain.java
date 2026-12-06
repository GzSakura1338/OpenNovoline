package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.network.play.client.C00PacketKeepAlive;

public class GuiDownloadTerrain extends GuiScreen {
   private final NetHandlerPlayClient netHandlerPlayClient;
   private int progress;

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   @Override
   public void keyTyped(char c, int n) throws IOException {
   }

   @Override
   public void initGui() {
      this.buttonList.clear();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawBackground(0);
      this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.downloadingTerrain"), this.width / 2, this.height / 2 - 50, 16777215);
      super.drawScreen(n, n2, f);
   }

   public GuiDownloadTerrain(NetHandlerPlayClient netHandlerPlayClient) {
      this.netHandlerPlayClient = netHandlerPlayClient;
   }

   @Override
   public void updateScreen() {
      this.progress++;
      if (this.progress % 20 == 0) {
         this.netHandlerPlayClient.addToSendQueue(new C00PacketKeepAlive());
      }
   }
}
