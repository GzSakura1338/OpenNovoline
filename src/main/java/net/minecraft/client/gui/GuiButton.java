package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class GuiButton extends Gui {
   public static final ResourceLocation buttonTextures = new ResourceLocation("textures/gui/widgets.png");
   public String displayString;
   public int intValue;
   public boolean enabled = true;
   public int yPosition;
   public double doubleValue;
   public int id;
   public double doubleValue2;
   public boolean hovered;
   public boolean visible = true;

   public int getYPosition2() {
      return this.yPosition;
   }

   public GuiButton(int id, double doubleValue2, double doubleValue, String displayString) {
      this(id, doubleValue2, doubleValue, 200, 20, displayString);
   }

   public GuiButton(int id, int doubleValue2, int doubleValue, int intValue, int yPosition, String displayString) {
      this.id = id;
      this.doubleValue2 = doubleValue2;
      this.doubleValue = doubleValue;
      this.intValue = intValue;
      this.yPosition = yPosition;
      this.displayString = displayString;
   }

   public boolean mousePressed(Minecraft minecraft, int n, int n2) {
      return this.enabled
         && this.visible
         && n >= this.doubleValue2
         && n2 >= this.doubleValue
         && n < this.doubleValue2 + this.intValue
         && n2 < this.doubleValue + this.yPosition;
   }

   public String getDisplayString() {
      return this.displayString;
   }

   public void drawButton(Minecraft minecraft, int n, int n2) {
      if (this.visible) {
         FontRenderer fontRenderer = minecraft.fontRendererObj;
         minecraft.getTextureManager().bindTexture(buttonTextures);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.hovered = n >= this.doubleValue2
            && n2 >= this.doubleValue
            && n < this.doubleValue2 + this.intValue
            && n2 < this.doubleValue + this.yPosition;
         int n3 = this.getHoverState(this.hovered);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.blendFunc(770, 771);
         Gui.handleAmount(this.doubleValue2, this.doubleValue, 0, 46 + n3 * 20, this.intValue / 2, this.yPosition);
         Gui.handleAmount(this.doubleValue2 + this.intValue / 2, this.doubleValue, 200 - this.intValue / 2, 46 + n3 * 20, this.intValue / 2, this.yPosition);
         this.mouseDragged(minecraft, n, n2);
         int n4 = 14737632;
         if (!this.enabled) {
            n4 = 10526880;
         } else if (this.hovered) {
            n4 = 16777120;
         }

         this.drawCenteredString(
            fontRenderer, this.displayString, (int)(this.doubleValue2 + this.intValue / 2), (int)(this.doubleValue + (this.yPosition - 8) / 2), n4
         );
      }
   }

   public void setHeight(int n) {
      this.yPosition = n;
   }

   public void drawButtonForegroundLayer(int n, int n2) {
   }

   public void playPressSound(@NotNull SoundHandler soundHandler) {
      soundHandler.playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
   }

   public void mouseDragged(Minecraft minecraft, int n, int n2) {
   }

   public void mouseReleased(int n, int n2) {
   }

   public void setDisplayString2(String string) {
      this.displayString = string;
   }

   public GuiButton(int id, double doubleValue2, double doubleValue, int intValue, int yPosition, String displayString) {
      this.id = id;
      this.doubleValue2 = doubleValue2;
      this.doubleValue = doubleValue;
      this.intValue = intValue;
      this.yPosition = yPosition;
      this.displayString = displayString;
   }

   public boolean isMouseOver() {
      return this.hovered;
   }

   public int getHoverState(boolean flag) {
      int n = 1;
      if (!this.enabled) {
         n = 0;
      } else if (flag) {
         n = 2;
      }

      return n;
   }

   public void setWidth(int n) {
      this.intValue = n;
   }

   public GuiButton(int id, int doubleValue2, int doubleValue, String displayString) {
      this(id, doubleValue2, doubleValue, 200, 20, displayString);
   }

   public void setAmount(double d) {
      this.doubleValue = d;
   }

   public int getButtonWidth() {
      return this.intValue;
   }
}
