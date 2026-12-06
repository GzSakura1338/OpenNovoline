package cc.novoline.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.MathHelper;

public class GuiSlotSub3 extends GuiSlot {
   private final GuiSlotSub3Holder guiSlotSub3Holder;

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
   }

   @Override
   public int getContentHeight() {
      return this.guiSlotSub3Holder.getNumber4();
   }

   @Override
   public void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
      this.guiSlotSub3Holder.handleNumber(n, n2, n3, n4, n5, n6);
   }

   @Override
   public int getSize() {
      return this.guiSlotSub3Holder.getNumber();
   }

   public GuiSlotSub3(GuiSlotSub3Holder guiSlotSub3Holder, int n, int height, int top, int bottom, int slotHeight) {
      super(Minecraft.getMinecraft(), n, height, top, bottom, slotHeight);
      this.guiSlotSub3Holder = guiSlotSub3Holder;
   }

   @Override
   public void drawBackground() {
      this.guiSlotSub3Holder.run();
   }

   @Override
   public void elementClicked(int n, boolean flag, int n2, int n3) {
      this.guiSlotSub3Holder.handleNumber(n, flag, n2, n3);
   }

   public int getNumber() {
      return super.mouseX;
   }

   @Override
   public boolean isSelected(int n) {
      return this.guiSlotSub3Holder.checkNumber(n);
   }

   public int getNumber2() {
      return super.mouseY;
   }

   @Override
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
         int n5 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
         int n6 = this.top + 4 - (int)this.amountScrolled;
         if (this.hasListHeader) {
            this.drawListHeader(n5, n6, tessellator);
         }

         this.drawSelectionBox(n5, n6, n, n2);
         GlStateManager.disableDepth();
         this.overlayBackground(0, this.top, 255, 255);
         this.overlayBackground(this.bottom, this.height, 255, 255);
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

   @Override
   public int getScrollBarX() {
      return this.guiSlotSub3Holder.getNumber6();
   }

   public int getNumber3() {
      return super.width;
   }
}
