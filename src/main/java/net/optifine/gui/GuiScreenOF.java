package net.optifine.gui;

import java.io.IOException;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;

public class GuiScreenOF extends GuiScreen {
   @Override
   public void mouseClicked(int n, int n2, int n3) throws IOException {
      super.mouseClicked(n, n2, n3);
      if (n3 == 1) {
         GuiButton guiButton = createGuiButton(this.buttonList, n, n2);
         if (guiButton != null && guiButton.enabled) {
            guiButton.playPressSound(this.mc.getSoundHandler());
            this.actionPerformedRightClick(guiButton);
         }
      }
   }

   public void actionPerformedRightClick(GuiButton guiButton) throws IOException {
   }

   public static GuiButton createGuiButton(List<GuiButton> list, int n, int n2) {
      for (int i = 0; i < list.size(); i++) {
         GuiButton guiButton = (GuiButton)list.get(i);
         if (guiButton.visible) {
            int n3 = GuiVideoSettings.calculateNumber2(guiButton);
            int n4 = GuiVideoSettings.calculateNumber(guiButton);
            if (n >= guiButton.doubleValue2 && n2 >= guiButton.doubleValue && n < guiButton.doubleValue2 + n3 && n2 < guiButton.doubleValue + n4) {
               return guiButton;
            }
         }
      }

      return null;
   }
}
