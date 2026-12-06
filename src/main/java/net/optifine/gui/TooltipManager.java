package net.optifine.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.settings.GameSettings;
import net.optifine.Lang;

public class TooltipManager {
   private GuiScreen guiScreen = null;
   private int lastMouseX = 0;
   private int lastMouseY = 0;
   private long mouseStillTime = 0L;

   public TooltipManager(GuiScreen guiScreen) {
      this.guiScreen = guiScreen;
   }

   private static String[] createTextArray(GameSettings.Options options) {
      return createTextArray(options.getEnumString());
   }

   public void drawTooltips(int n, int n2, List list) {
      if (Math.abs(n - this.lastMouseX) <= 5 && Math.abs(n2 - this.lastMouseY) <= 5) {
         int n3 = 700;
         if (System.currentTimeMillis() >= this.mouseStillTime + n3) {
            int n4 = this.guiScreen.width / 2 - 150;
            int n5 = this.guiScreen.height / 6 - 7;
            if (n2 <= n5 + 98) {
               n5 += 105;
            }

            int n6 = n4 + 150 + 150;
            int n7 = n5 + 84 + 10;
            GuiButton guiButton = this.computeGuiButton(n, n2, list);
            if (guiButton instanceof IOptionControl) {
               IOptionControl iOptionControl = (IOptionControl)guiButton;
               GameSettings.Options option = iOptionControl.getOption();
               String[] stringArray = createTextArray(option);
               if (stringArray == null) {
                  return;
               }

               GuiVideoSettings.drawGradientRect(this.guiScreen, n4, n5, n6, n7, -536870912, -536870912);

               for (int i = 0; i < stringArray.length; i++) {
                  String string = stringArray[i];
                  int n8 = 14540253;
                  if (string.endsWith("!")) {
                     n8 = 16719904;
                  }

                  FontRenderer fontRenderer = Minecraft.getMinecraft().fontRendererObj;
                  fontRenderer.drawStringWithShadow(string, n4 + 5, n5 + 5 + i * 11, n8);
               }
            }
         }
      } else {
         this.lastMouseX = n;
         this.lastMouseY = n2;
         this.mouseStillTime = System.currentTimeMillis();
      }
   }

   private static String[] createTextArray(String string) {
      ArrayList arrayList = new ArrayList();

      for (int i = 0; i < 10; i++) {
         String string2 = string + ".tooltip." + (i + 1);
         String string3 = Lang.get(string2, (String)null);
         if (string3 == null) {
            break;
         }

         arrayList.add(string3);
      }

      return arrayList.size() <= 0 ? null : (String[])arrayList.toArray(new String[arrayList.size()]);
   }

   private GuiButton computeGuiButton(int n, int n2, List list) {
      for (int i = 0; i < list.size(); i++) {
         GuiButton guiButton = (GuiButton)list.get(i);
         int n3 = GuiVideoSettings.calculateNumber2(guiButton);
         int n4 = GuiVideoSettings.calculateNumber(guiButton);
         boolean flag = n >= guiButton.doubleValue2 && n2 >= guiButton.doubleValue && n < guiButton.doubleValue2 + n3 && n2 < guiButton.doubleValue + n4;
         if (flag) {
            return guiButton;
         }
      }

      return null;
   }
}
