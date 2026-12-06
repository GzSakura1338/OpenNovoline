package wtf.novoline.platform;

import java.util.Arrays;
import java.util.Collections;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import wtf.novoline.enums.ViaProtocol;
import wtf.novoline.platform.ViaMCP;

public class AsyncVersionSlider extends GuiButton {
   private float dragValue;
   private float sliderValue = (float)(ViaProtocol.values().length - Arrays.asList(ViaProtocol.values()).indexOf(ViaProtocol.createViaProtocol(47)))
      / ViaProtocol.values().length;
   public boolean dragging;
   private final ViaProtocol[] values = ViaProtocol.values();

   @Override
   public boolean mousePressed(Minecraft minecraft, int n, int n2) {
      if (super.mousePressed(minecraft, n, n2)) {
         this.dragValue = (float)(n - (this.doubleValue2 + 4.0)) / (this.intValue - 8);
         this.dragValue = MathHelper.clamp_float(this.dragValue, 0.0F, 1.0F);
         this.sliderValue = this.dragValue;
         this.displayString = this.values[(int)(this.dragValue * (this.values.length - 1))].getProtocolVersion().getName();
         ViaMCP.getViaMCP().setVersion(this.values[(int)(this.dragValue * (this.values.length - 1))].getProtocolVersion().getVersion());
         this.dragging = true;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void drawButton(Minecraft minecraft, int n, int n2) {
      super.drawButton(minecraft, n, n2);
   }

   @Override
   public void mouseDragged(Minecraft minecraft, int n, int n2) {
      if (this.visible) {
         if (this.dragging) {
            this.dragValue = (float)(n - (this.doubleValue2 + 4.0)) / (this.intValue - 8);
            this.dragValue = MathHelper.clamp_float(this.dragValue, 0.0F, 1.0F);
            this.sliderValue = this.dragValue;
            this.displayString = this.values[(int)(this.dragValue * (this.values.length - 1))].getProtocolVersion().getName();
            ViaMCP.getViaMCP().setVersion(this.values[(int)(this.dragValue * (this.values.length - 1))].getProtocolVersion().getVersion());
         }

         minecraft.getTextureManager().bindTexture(GuiButton.buttonTextures);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         Gui.handleAmount(this.doubleValue2 + (int)(this.dragValue * (this.intValue - 8)), this.doubleValue, 0, 66, 4, 20);
         Gui.handleAmount(this.doubleValue2 + (int)(this.dragValue * (this.intValue - 8)) + 4.0, this.doubleValue, 196, 66, 4, 20);
      }
   }

   public AsyncVersionSlider(int id, int doubleValue2, int doubleValue, int n, int yPosition) {
      super(id, doubleValue2, doubleValue, Math.max(n, 110), yPosition, "");
      Collections.reverse(Arrays.asList(this.values));
      this.dragValue = this.sliderValue;
      this.displayString = this.values[(int)(this.dragValue * (this.values.length - 1))].getProtocolVersion().getName();
   }

   @Override
   public int getHoverState(boolean flag) {
      return 0;
   }

   @Override
   public void mouseReleased(int n, int n2) {
      this.dragging = false;
   }

   public void setNumber(int n) {
      this.sliderValue = (float)(ViaProtocol.values().length - Arrays.asList(ViaProtocol.values()).indexOf(ViaProtocol.createViaProtocol(n)))
         / ViaProtocol.values().length;
      this.dragValue = this.sliderValue;
      this.displayString = this.values[(int)(this.dragValue * (this.values.length - 1))].getProtocolVersion().getName();
   }
}
