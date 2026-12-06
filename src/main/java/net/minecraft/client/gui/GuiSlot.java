package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.MathHelper;
import org.lwjgl.Sys;
import org.lwjgl.input.Mouse;

public abstract class GuiSlot {
   private int scrollUpButtonID;
   public long lastClicked;
   public int selectedElement;
   public boolean showSelectionBox;
   public int headerPadding;
   public int mouseX;
   public int height;
   public int top;
   private boolean enabled;
   public int initialClickY;
   public final Minecraft mc2;
   public boolean hasListHeader;
   public int mouseY;
   public int width;
   public int right;
   public boolean showListBackground = true;
   public float amountScrolled;
   public int left;
   public float scrollMultiplier;
   public int bottom;
   public boolean visible;
   public final int slotHeight;
   private int scrollDownButtonID;

   public void overlayBackground(int n, int n2, int n3, int n4) {
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      this.mc2.getTextureManager().bindTexture(Gui.optionsBackground);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      worldRenderer.pos(this.left, n2, 0.0).tex(0.0, n2 / 32.0F).color(64, 64, 64, n4).endVertex();
      worldRenderer.pos(this.left + this.width, n2, 0.0).tex(this.width / 32.0F, n2 / 32.0F).color(64, 64, 64, n4).endVertex();
      worldRenderer.pos(this.left + this.width, n, 0.0).tex(this.width / 32.0F, n / 32.0F).color(64, 64, 64, n3).endVertex();
      worldRenderer.pos(this.left, n, 0.0).tex(0.0, n / 32.0F).color(64, 64, 64, n3).endVertex();
      tessellator.draw();
   }

   public int getMaxScroll() {
      return Math.max(0, this.getContentHeight() - (this.bottom - this.top - 4));
   }

   public void registerScrollButtons(int n, int n2) {
      this.scrollUpButtonID = n;
      this.scrollDownButtonID = n2;
   }

   public int getContentHeight() {
      return this.getSize() * this.slotHeight + this.headerPadding;
   }

   public int getScrollBarX() {
      return this.width / 2 + 124;
   }

   public void drawSelectionBox(int n, int n2, int n3, int n4) {
      int size = this.getSize();
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();

      for (int i = 0; i < size; i++) {
         int n6 = n2 + i * this.slotHeight + this.headerPadding;
         int n7 = this.slotHeight - 4;
         if (n6 > this.bottom || n6 + n7 < this.top) {
            this.setSelected(i, n, n6);
         }

         if (this.showSelectionBox && this.isSelected(i)) {
            int n8 = this.left + this.width / 2 - this.getListWidth() / 2;
            int n9 = this.left + this.width / 2 + this.getListWidth() / 2;
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableTexture2D();
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(n8, n6 + n7 + 2, 0.0).tex(0.0, 1.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(n9, n6 + n7 + 2, 0.0).tex(1.0, 1.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(n9, n6 - 2, 0.0).tex(1.0, 0.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(n8, n6 - 2, 0.0).tex(0.0, 0.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(n8 + 1, n6 + n7 + 1, 0.0).tex(0.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(n9 - 1, n6 + n7 + 1, 0.0).tex(1.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(n9 - 1, n6 - 1, 0.0).tex(1.0, 0.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(n8 + 1, n6 - 1, 0.0).tex(0.0, 0.0).color(0, 0, 0, 255).endVertex();
            tessellator.draw();
            GlStateManager.enableTexture2D();
         }

         this.drawSlot(i, n, n6, n7, n3, n4);
      }
   }

   public boolean getEnabled() {
      return this.enabled;
   }

   public void setHasListHeader(boolean flag, int n) {
      this.hasListHeader = flag;
      this.headerPadding = n;
      if (!flag) {
         this.headerPadding = 0;
      }
   }

   public int getListWidth() {
      return 220;
   }

   public void drawScreen(int n, int n2, float f) {
      if (this.visible) {
         this.mouseX = n;
         this.mouseY = n2;
         this.drawBackground();
         int scrollBarX = this.getScrollBarX();
         int n4 = scrollBarX + 6;
         this.bindAmountScrolled();
         GlStateManager.disableLighting();
         GlStateManager.disableFog();
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         this.mc2.getTextureManager().bindTexture(Gui.optionsBackground);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         float f2 = 32.0F;
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         worldRenderer.pos(this.left, this.bottom, 0.0).tex(this.left / f2, (this.bottom + (int)this.amountScrolled) / f2).color(32, 32, 32, 255).endVertex();
         worldRenderer.pos(this.right, this.bottom, 0.0).tex(this.right / f2, (this.bottom + (int)this.amountScrolled) / f2).color(32, 32, 32, 255).endVertex();
         worldRenderer.pos(this.right, this.top, 0.0).tex(this.right / f2, (this.top + (int)this.amountScrolled) / f2).color(32, 32, 32, 255).endVertex();
         worldRenderer.pos(this.left, this.top, 0.0).tex(this.left / f2, (this.top + (int)this.amountScrolled) / f2).color(32, 32, 32, 255).endVertex();
         tessellator.draw();
         int n5 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
         int n6 = this.top + 4 - (int)this.amountScrolled;
         if (this.hasListHeader) {
            this.drawListHeader(n5, n6, tessellator);
         }

         this.drawSelectionBox(n5, n6, n, n2);
         GlStateManager.disableDepth();
         int n7 = 4;
         this.overlayBackground(0, this.top, 255, 255);
         this.overlayBackground(this.bottom, this.height, 255, 255);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
         GlStateManager.disableAlpha();
         GlStateManager.shadeModel(7425);
         GlStateManager.disableTexture2D();
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         worldRenderer.pos(this.left, this.top + n7, 0.0).tex(0.0, 1.0).color(0, 0, 0, 0).endVertex();
         worldRenderer.pos(this.right, this.top + n7, 0.0).tex(1.0, 1.0).color(0, 0, 0, 0).endVertex();
         worldRenderer.pos(this.right, this.top, 0.0).tex(1.0, 0.0).color(0, 0, 0, 255).endVertex();
         worldRenderer.pos(this.left, this.top, 0.0).tex(0.0, 0.0).color(0, 0, 0, 255).endVertex();
         tessellator.draw();
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         worldRenderer.pos(this.left, this.bottom, 0.0).tex(0.0, 1.0).color(0, 0, 0, 255).endVertex();
         worldRenderer.pos(this.right, this.bottom, 0.0).tex(1.0, 1.0).color(0, 0, 0, 255).endVertex();
         worldRenderer.pos(this.right, this.bottom - n7, 0.0).tex(1.0, 0.0).color(0, 0, 0, 0).endVertex();
         worldRenderer.pos(this.left, this.bottom - n7, 0.0).tex(0.0, 0.0).color(0, 0, 0, 0).endVertex();
         tessellator.draw();
         int maxScroll = this.getMaxScroll();
         if (maxScroll > 0) {
            int n9 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
            n9 = MathHelper.clamp_int(n9, 32, this.bottom - this.top - 8);
            int n10 = (int)this.amountScrolled * (this.bottom - this.top - n9) / maxScroll + this.top;
            if (n10 < this.top) {
               n10 = this.top;
            }

            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(scrollBarX, this.bottom, 0.0).tex(0.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(n4, this.bottom, 0.0).tex(1.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(n4, this.top, 0.0).tex(1.0, 0.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(scrollBarX, this.top, 0.0).tex(0.0, 0.0).color(0, 0, 0, 255).endVertex();
            tessellator.draw();
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(scrollBarX, n10 + n9, 0.0).tex(0.0, 1.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(n4, n10 + n9, 0.0).tex(1.0, 1.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(n4, n10, 0.0).tex(1.0, 0.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(scrollBarX, n10, 0.0).tex(0.0, 0.0).color(128, 128, 128, 255).endVertex();
            tessellator.draw();
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(scrollBarX, n10 + n9 - 1, 0.0).tex(0.0, 1.0).color(192, 192, 192, 255).endVertex();
            worldRenderer.pos(n4 - 1, n10 + n9 - 1, 0.0).tex(1.0, 1.0).color(192, 192, 192, 255).endVertex();
            worldRenderer.pos(n4 - 1, n10, 0.0).tex(1.0, 0.0).color(192, 192, 192, 255).endVertex();
            worldRenderer.pos(scrollBarX, n10, 0.0).tex(0.0, 0.0).color(192, 192, 192, 255).endVertex();
            tessellator.draw();
         }

         this.drawHoverTooltip(n, n2);
         GlStateManager.enableTexture2D();
         GlStateManager.shadeModel(7424);
         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
      }
   }

   public abstract void drawBackground();

   public void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         if (guiButton.id == this.scrollUpButtonID) {
            this.amountScrolled = this.amountScrolled - this.slotHeight * 2 / 3;
            this.initialClickY = -2;
            this.bindAmountScrolled();
         } else if (guiButton.id == this.scrollDownButtonID) {
            this.amountScrolled = this.amountScrolled + this.slotHeight * 2 / 3;
            this.initialClickY = -2;
            this.bindAmountScrolled();
         }
      }
   }

   public void setDimensions(int n, int n2, int n3, int n4) {
      this.width = n;
      this.height = n2;
      this.top = n3;
      this.bottom = n4;
      this.left = 0;
      this.right = n;
   }

   public void drawHoverTooltip(int n, int n2) {
   }

   public int getSlotHeight() {
      return this.slotHeight;
   }

   public void bindAmountScrolled() {
      this.amountScrolled = MathHelper.clamp_float(this.amountScrolled, 0.0F, this.getMaxScroll());
   }

   public void setSlotXBoundsFromLeft(int n) {
      this.left = n;
      this.right = n + this.width;
   }

   public void setEnabled(boolean flag) {
      this.enabled = flag;
   }

   public int getAmountScrolled() {
      return (int)this.amountScrolled;
   }

   public abstract boolean isSelected(int n);

   public void scrollBy(int n) {
      this.amountScrolled += n;
      this.bindAmountScrolled();
      this.initialClickY = -2;
   }

   public abstract void drawSlot(int n, int n2, int n3, int n4, int n5, int n6);

   public void handleMouseInput() {
      if (this.isMouseYWithinSlotBounds(this.mouseY)) {
         if (Mouse.getEventButton() == 0 && Mouse.getEventButtonState() && this.mouseY >= this.top && this.mouseY <= this.bottom) {
            int n = (this.width - this.getListWidth()) / 2;
            int n2 = (this.width + this.getListWidth()) / 2;
            int n3 = this.mouseY - this.top - this.headerPadding + (int)this.amountScrolled - 4;
            int n4 = n3 / this.slotHeight;
            if (n4 < this.getSize() && this.mouseX >= n && this.mouseX <= n2 && n4 >= 0 && n3 >= 0) {
               this.elementClicked(n4, false, this.mouseX, this.mouseY);
               this.selectedElement = n4;
            } else if (this.mouseX >= n && this.mouseX <= n2 && n3 < 0) {
               this.handleHeaderClick(this.mouseX - n, this.mouseY - this.top + (int)this.amountScrolled - 4);
            }
         }

         if (!Mouse.isButtonDown(0) || !this.getEnabled()) {
            this.initialClickY = -1;
         } else if (this.initialClickY == -1) {
            boolean flag = true;
            if (this.mouseY >= this.top && this.mouseY <= this.bottom) {
               int n5 = (this.width - this.getListWidth()) / 2;
               int n6 = (this.width + this.getListWidth()) / 2;
               int n7 = this.mouseY - this.top - this.headerPadding + (int)this.amountScrolled - 4;
               int n8 = n7 / this.slotHeight;
               if (n8 < this.getSize() && this.mouseX >= n5 && this.mouseX <= n6 && n8 >= 0 && n7 >= 0) {
                  boolean flag2 = n8 == this.selectedElement && Sys.getTime() * 1000L / Sys.getTimerResolution() - this.lastClicked < 250L;
                  this.elementClicked(n8, flag2, this.mouseX, this.mouseY);
                  this.selectedElement = n8;
                  this.lastClicked = Sys.getTime() * 1000L / Sys.getTimerResolution();
               } else if (this.mouseX >= n5 && this.mouseX <= n6 && n7 < 0) {
                  this.handleHeaderClick(this.mouseX - n5, this.mouseY - this.top + (int)this.amountScrolled - 4);
                  flag = false;
               }

               int scrollBarX = this.getScrollBarX();
               int n10 = scrollBarX + 6;
               if (this.mouseX >= scrollBarX && this.mouseX <= n10) {
                  this.scrollMultiplier = -1.0F;
                  int maxScroll = this.getMaxScroll();
                  if (maxScroll < 1) {
                     maxScroll = 1;
                  }

                  int n12 = (int)((float)((this.bottom - this.top) * (this.bottom - this.top)) / this.getContentHeight());
                  n12 = MathHelper.clamp_int(n12, 32, this.bottom - this.top - 8);
                  this.scrollMultiplier = this.scrollMultiplier / ((float)(this.bottom - this.top - n12) / maxScroll);
               } else {
                  this.scrollMultiplier = 1.0F;
               }

               if (flag) {
                  this.initialClickY = this.mouseY;
               } else {
                  this.initialClickY = -2;
               }
            } else {
               this.initialClickY = -2;
            }
         } else if (this.initialClickY >= 0) {
            this.amountScrolled = this.amountScrolled - (this.mouseY - this.initialClickY) * this.scrollMultiplier;
            this.initialClickY = this.mouseY;
         }

         int eventDWheel = Mouse.getEventDWheel();
         if (eventDWheel != 0) {
            if (eventDWheel > 0) {
               eventDWheel = -1;
            } else if (eventDWheel < 0) {
               eventDWheel = 1;
            }

            this.amountScrolled = this.amountScrolled + eventDWheel * this.slotHeight / 2;
         }
      }
   }

   public void setShowSelectionBox(boolean flag) {
      this.showSelectionBox = flag;
   }

   public int getSlotIndexFromScreenCoords(int n, int n2) {
      int n3 = this.left + this.width / 2 - this.getListWidth() / 2;
      int n4 = this.left + this.width / 2 + this.getListWidth() / 2;
      int n5 = n2 - this.top - this.headerPadding + (int)this.amountScrolled - 4;
      int n6 = n5 / this.slotHeight;
      return n < this.getScrollBarX() && n >= n3 && n <= n4 && n6 >= 0 && n5 >= 0 && n6 < this.getSize() ? n6 : -1;
   }

   public void drawListHeader(int n, int n2, Tessellator tessellator) {
   }

   public void handleNumber(int n, int n2, float f) {
      if (this.visible) {
         this.mouseX = n;
         this.mouseY = n2;
         int scrollBarX = this.getScrollBarX();
         int n4 = scrollBarX + 6;
         this.bindAmountScrolled();
         GlStateManager.disableLighting();
         GlStateManager.disableFog();
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         int n5 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
         int n6 = this.top + 4 - (int)this.amountScrolled;
         if (this.hasListHeader) {
            this.drawListHeader(n5, n6, tessellator);
         }

         this.drawSelectionBox(n5, n6, n, n2);
         GlStateManager.disableDepth();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
         GlStateManager.disableAlpha();
         GlStateManager.shadeModel(7425);
         GlStateManager.disableTexture2D();
         int maxScroll = this.getMaxScroll();
         if (maxScroll > 0) {
            int n8 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
            n8 = MathHelper.clamp_int(n8, 32, this.bottom - this.top - 8);
            int n9 = (int)this.amountScrolled * (this.bottom - this.top - n8) / maxScroll + this.top;
            if (n9 < this.top) {
               n9 = this.top;
            }

            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(scrollBarX, this.bottom, 0.0).tex(0.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(n4, this.bottom, 0.0).tex(1.0, 1.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(n4, this.top, 0.0).tex(1.0, 0.0).color(0, 0, 0, 255).endVertex();
            worldRenderer.pos(scrollBarX, this.top, 0.0).tex(0.0, 0.0).color(0, 0, 0, 255).endVertex();
            tessellator.draw();
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(scrollBarX, n9 + n8, 0.0).tex(0.0, 1.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(n4, n9 + n8, 0.0).tex(1.0, 1.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(n4, n9, 0.0).tex(1.0, 0.0).color(128, 128, 128, 255).endVertex();
            worldRenderer.pos(scrollBarX, n9, 0.0).tex(0.0, 0.0).color(128, 128, 128, 255).endVertex();
            tessellator.draw();
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            worldRenderer.pos(scrollBarX, n9 + n8 - 1, 0.0).tex(0.0, 1.0).color(192, 192, 192, 255).endVertex();
            worldRenderer.pos(n4 - 1, n9 + n8 - 1, 0.0).tex(1.0, 1.0).color(192, 192, 192, 255).endVertex();
            worldRenderer.pos(n4 - 1, n9, 0.0).tex(1.0, 0.0).color(192, 192, 192, 255).endVertex();
            worldRenderer.pos(scrollBarX, n9, 0.0).tex(0.0, 0.0).color(192, 192, 192, 255).endVertex();
            tessellator.draw();
         }

         this.drawHoverTooltip(n, n2);
         GlStateManager.enableTexture2D();
         GlStateManager.shadeModel(7424);
         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
      }
   }

   public abstract void elementClicked(int n, boolean flag, int n2, int n3);

   public void handleHeaderClick(int n, int n2) {
   }

   public void setSelected(int n, int n2, int n3) {
   }

   public GuiSlot(Minecraft mc2, int n, int height, int top, int bottom, int slotHeight) {
      this.initialClickY = -2;
      this.selectedElement = -1;
      this.visible = true;
      this.showSelectionBox = true;
      this.enabled = true;
      this.mc2 = mc2;
      this.width = n;
      this.height = height;
      this.top = top;
      this.bottom = bottom;
      this.slotHeight = slotHeight;
      this.left = 0;
      this.right = n;
   }

   public abstract int getSize();

   public boolean isMouseYWithinSlotBounds(int n) {
      return n >= this.top && n <= this.bottom && this.mouseX >= this.left && this.mouseX <= this.right;
   }
}
