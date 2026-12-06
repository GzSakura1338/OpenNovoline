package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import org.lwjgl.Sys;

public class ServerListEntryLanScan implements GuiListExtended.IGuiListEntry {
   private final Minecraft mc = Minecraft.getMinecraft();

   @Override
   public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
      return false;
   }

   @Override
   public void setSelected(int n, int n2, int n3) {
   }

   @Override
   public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      int n8 = n3 + n5 / 2 - this.mc.fontRendererObj.getHeight() / 2;
      this.mc
         .fontRendererObj
         .drawString(
            I18n.format("lanServer.scanning"),
            this.mc.currentScreen.width / 2 - this.mc.fontRendererObj.calculateNumber(I18n.format("lanServer.scanning")) / 2,
            n8,
            16777215
         );
      String string;
      switch ((int)(Sys.getTime() * 1000L / Sys.getTimerResolution() / 300L % 4L)) {
         case 0:
         default:
            string = "O o o";
            break;
         case 1:
         case 3:
            string = "o O o";
            break;
         case 2:
            string = "o o O";
      }

      this.mc
         .fontRendererObj
         .drawString(
            string, this.mc.currentScreen.width / 2 - this.mc.fontRendererObj.calculateNumber(string) / 2, n8 + this.mc.fontRendererObj.getHeight(), 8421504
         );
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }
}
