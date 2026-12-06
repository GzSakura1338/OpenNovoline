package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

public class GuiLabel extends Gui {
   public int height;
   private FontRenderer fontRenderer;
   private int topBorderColor;
   public int yPosition;
   public int width = 200;
   public int id;
   private int backgroundColor;
   private boolean centered;
   public boolean visible;
   private int padding;
   private boolean labelBgEnabled;
   private int textColor;
   private List<String> lines;
   public int xPosition;
   private int bottomBorderColor;

   public GuiLabel setCentered() {
      this.centered = true;
      return this;
   }

   public GuiLabel(FontRenderer fontRenderer, int id, int xPosition, int yPosition, int width, int height, int textColor) {
      this.height = 20;
      this.visible = true;
      this.fontRenderer = fontRenderer;
      this.id = id;
      this.xPosition = xPosition;
      this.yPosition = yPosition;
      this.width = width;
      this.height = height;
      this.lines = Lists.<String>newArrayList();
      this.centered = false;
      this.labelBgEnabled = false;
      this.textColor = textColor;
      this.backgroundColor = -1;
      this.topBorderColor = -1;
      this.bottomBorderColor = -1;
      this.padding = 0;
   }

   public void drawLabel(Minecraft minecraft, int n, int n2) {
      if (this.visible) {
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         this.drawLabelBackground(minecraft, n, n2);
         int n3 = this.yPosition + this.height / 2 + this.padding / 2;
         int n4 = n3 - this.lines.size() * 10 / 2;

         for (int i = 0; i < this.lines.size(); i++) {
            if (this.centered) {
               this.drawCenteredString(this.fontRenderer, (String)this.lines.get(i), this.xPosition + this.width / 2, n4 + i * 10, this.textColor);
            } else {
               this.drawString(this.fontRenderer, (String)this.lines.get(i), this.xPosition, n4 + i * 10, this.textColor);
            }
         }
      }
   }

   public void drawLabelBackground(Minecraft minecraft, int n, int n2) {
      if (this.labelBgEnabled) {
         int n3 = this.width + this.padding * 2;
         int n4 = this.height + this.padding * 2;
         int n5 = this.xPosition - this.padding;
         int n6 = this.yPosition - this.padding;
         this.handleNumber(n5, n6, n5 + n3, n6 + n4, this.backgroundColor);
         this.drawHorizontalLine(n5, n5 + n3, n6, this.topBorderColor);
         this.drawHorizontalLine(n5, n5 + n3, n6 + n4, this.bottomBorderColor);
         this.drawVerticalLine(n5, n6, n6 + n4, this.topBorderColor);
         this.drawVerticalLine(n5 + n3, n6, n6 + n4, this.bottomBorderColor);
      }
   }

   public void addLine(String string) {
      this.lines.add(I18n.format(string));
   }
}
