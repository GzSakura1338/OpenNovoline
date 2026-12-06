package net.optifine.shaders.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;

public class GuiButtonDownloadShaders extends GuiButton {
   @Override
   public void drawButton(Minecraft minecraft, int n, int n2) {
      if (this.visible) {
         minecraft.getTextureManager().bindTexture(GuiButton.buttonTextures);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         boolean flag = n >= this.doubleValue2
            && n2 >= this.doubleValue
            && n < this.doubleValue2 + this.intValue
            && n2 < this.doubleValue + this.yPosition;
         int n3 = 106;
         if (flag) {
            n3 += this.yPosition;
         }

         this.drawTexturedModalRect((int)this.doubleValue2, (int)this.doubleValue, 0, n3, this.intValue, this.yPosition);
      }
   }

   public GuiButtonDownloadShaders(int id, int doubleValue2, int doubleValue) {
      super(id, doubleValue2, doubleValue, 20, 20, "");
   }
}
