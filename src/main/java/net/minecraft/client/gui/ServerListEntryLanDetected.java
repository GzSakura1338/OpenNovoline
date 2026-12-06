package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.LanServerDetector$LanServer;
import net.minecraft.client.resources.I18n;
import org.lwjgl.Sys;

public class ServerListEntryLanDetected implements GuiListExtended.IGuiListEntry {
   public final Minecraft mc;
   public final LanServerDetector$LanServer lanServer;
   private final GuiMultiplayer owner;
   private long lastClickTime = 0L;

   public LanServerDetector$LanServer getLanServer() {
      return this.lanServer;
   }

   @Override
   public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
      this.owner.selectServer(n);
      if (Sys.getTime() * 1000L / Sys.getTimerResolution() - this.lastClickTime < 250L) {
         this.owner.connectToSelected();
      }

      this.lastClickTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      return false;
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   public ServerListEntryLanDetected(GuiMultiplayer owner, LanServerDetector$LanServer lanServer) {
      this.owner = owner;
      this.lanServer = lanServer;
      this.mc = Minecraft.getMinecraft();
   }

   @Override
   public void setSelected(int n, int n2, int n3) {
   }

   @Override
   public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      this.mc.fontRendererObj.drawString(I18n.format("lanServer.title"), n2 + 32 + 3, n3 + 1, 16777215);
      this.mc.fontRendererObj.drawString(this.lanServer.getServerMotd(), n2 + 32 + 3, n3 + 12, 8421504);
      if (this.mc.gameSettings.hideServerAddress) {
         this.mc.fontRendererObj.drawString(I18n.format("selectServer.hiddenAddress"), n2 + 32 + 3, n3 + 12 + 11, 3158064);
      } else {
         this.mc.fontRendererObj.drawString(this.lanServer.getServerIpPort(), n2 + 32 + 3, n3 + 12 + 11, 3158064);
      }
   }
}
