package wtf.novoline.utils.render;

import net.minecraft.client.Minecraft;

public class ScreenShader {
   private double doubleValue3;
   private int intValue2;
   private double doubleValue4;
   public Minecraft minecraft = Minecraft.getMinecraft();

   public void updateIfResized(Minecraft minecraft) {
      if (this.intValue2 != minecraft.gameSettings.guiScale || this.doubleValue3 != minecraft.displayWidth || this.doubleValue4 != minecraft.displayHeight) {
         this.onResize();
      }

      this.doubleValue3 = minecraft.displayWidth;
      this.doubleValue4 = minecraft.displayHeight;
      this.intValue2 = minecraft.gameSettings.guiScale;
   }

   public void onResize() {
   }
}
