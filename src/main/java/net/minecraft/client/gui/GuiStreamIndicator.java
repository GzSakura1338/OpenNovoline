package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class GuiStreamIndicator {
   private static final ResourceLocation resourceLocation = new ResourceLocation("textures/gui/stream_indicator.png");
   private final Minecraft minecraft;
   private float floatValue = 1.0F;
   private int intValue = 1;

   public void update() {
      if (this.minecraft.getIStream().isActive()) {
         this.floatValue = this.floatValue + 0.025F * this.intValue;
         if (this.floatValue < 0.0F) {
            this.intValue *= -1;
            this.floatValue = 0.0F;
         } else if (this.floatValue > 1.0F) {
            this.intValue *= -1;
            this.floatValue = 1.0F;
         }
      } else {
         this.floatValue = 1.0F;
         this.intValue = 1;
      }
   }

   public GuiStreamIndicator(Minecraft minecraft) {
      this.minecraft = minecraft;
   }

   private int getInt2() {
      return this.minecraft.getIStream().isActive5() ? 16 : 0;
   }

   private void handleNumber(int n, int n2, int n3, int n4) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 0.65F + 0.35000002F * this.floatValue);
      this.minecraft.getTextureManager().bindTexture(resourceLocation);
      float f = 150.0F;
      float f2 = 0.0F;
      float f3 = n3 * 0.015625F;
      float f4 = 1.0F;
      float f5 = (n3 + 16) * 0.015625F;
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer worldRenderer = tessellator.getWorldRenderer();
      worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX);
      worldRenderer.pos(n - 16 - n4, n2 + 16, f).tex(f2, f5).endVertex();
      worldRenderer.pos(n - n4, n2 + 16, f).tex(f4, f5).endVertex();
      worldRenderer.pos(n - n4, n2 + 0, f).tex(f4, f3).endVertex();
      worldRenderer.pos(n - 16 - n4, n2 + 0, f).tex(f2, f3).endVertex();
      tessellator.draw();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private int getInt() {
      return this.minecraft.getIStream().isActive2() ? 48 : 32;
   }

   public void handleNumber(int n, int n2) {
      if (this.minecraft.getIStream().isActive()) {
         GlStateManager.enableBlend();
         int n3 = this.minecraft.getIStream().getInt();
         if (n3 > 0) {
            String string = "" + n3;
            int n4 = this.minecraft.fontRendererObj.calculateNumber(string);
            int n5 = n - n4 - 1;
            int n6 = n2 + 20 - 1;
            int n7 = n2 + 20 + this.minecraft.fontRendererObj.getHeight() - 1;
            GlStateManager.disableTexture2D();
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            GlStateManager.color(0.0F, 0.0F, 0.0F, (0.65F + 0.35000002F * this.floatValue) / 2.0F);
            worldRenderer.begin(7, DefaultVertexFormats.POSITION);
            worldRenderer.pos(n5, n7, 0.0).endVertex();
            worldRenderer.pos(n, n7, 0.0).endVertex();
            worldRenderer.pos(n, n6, 0.0).endVertex();
            worldRenderer.pos(n5, n6, 0.0).endVertex();
            tessellator.draw();
            GlStateManager.enableTexture2D();
            this.minecraft.fontRendererObj.drawString(string, n - n4, n2 + 20, 16777215);
         }

         this.handleNumber(n, n2, this.getInt2(), 0);
         this.handleNumber(n, n2, this.getInt(), 17);
      }
   }
}
