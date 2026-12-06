package net.minecraft.client.renderer.tileentity;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;

public class TileEntityEndPortalRenderer extends TileEntitySpecialRenderer<TileEntityEndPortal> {
   private static final ResourceLocation END_SKY_TEXTURE = new ResourceLocation("textures/environment/end_sky.png");
   private static final ResourceLocation END_PORTAL_TEXTURE = new ResourceLocation("textures/entity/end_portal.png");
   private static final Random RANDOM = new Random(31100L);
   public FloatBuffer buffer = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();

   public void renderTileEntityAt(TileEntityEndPortal tileEntityEndPortal, double d, double d2, double d3, float f, int n) {
      float f2 = (float)this.rendererDispatcher.entityX;
      float f3 = (float)this.rendererDispatcher.entityY;
      float f4 = (float)this.rendererDispatcher.entityZ;
      GlStateManager.disableLighting();
      RANDOM.setSeed(31100L);
      float f5 = 0.75F;

      for (int i = 0; i < 16; i++) {
         GL11.glPushMatrix();
         float f6 = 16 - i;
         float f7 = 0.0625F;
         float f8 = 1.0F / (f6 + 1.0F);
         if (i == 0) {
            this.bindTexture(END_SKY_TEXTURE);
            f8 = 0.1F;
            f6 = 65.0F;
            f7 = 0.125F;
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
         }

         if (i >= 1) {
            this.bindTexture(END_PORTAL_TEXTURE);
         }

         if (i == 1) {
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(1, 1);
            f7 = 0.5F;
         }

         float f9 = (float)(-(d2 + f5));
         float f10 = f9 + (float)ActiveRenderInfo.getPosition().doubleValue3;
         float f11 = f9 + f6 + (float)ActiveRenderInfo.getPosition().doubleValue3;
         float f12 = f10 / f11;
         f12 = (float)(d2 + f5) + f12;
         GL11.glTranslatef(f2, f12, f4);
         GlStateManager.texGen(GlStateManager.TexGen.S, 9217);
         GlStateManager.texGen(GlStateManager.TexGen.T, 9217);
         GlStateManager.texGen(GlStateManager.TexGen.R, 9217);
         GlStateManager.texGen(GlStateManager.TexGen.Q, 9216);
         GlStateManager.texGen(GlStateManager.TexGen.S, 9473, this.getFloatBuffer(1.0F, 0.0F, 0.0F, 0.0F));
         GlStateManager.texGen(GlStateManager.TexGen.T, 9473, this.getFloatBuffer(0.0F, 0.0F, 1.0F, 0.0F));
         GlStateManager.texGen(GlStateManager.TexGen.R, 9473, this.getFloatBuffer(0.0F, 0.0F, 0.0F, 1.0F));
         GlStateManager.texGen(GlStateManager.TexGen.Q, 9474, this.getFloatBuffer(0.0F, 1.0F, 0.0F, 0.0F));
         GlStateManager.enableTexGenCoord(GlStateManager.TexGen.S);
         GlStateManager.enableTexGenCoord(GlStateManager.TexGen.T);
         GlStateManager.enableTexGenCoord(GlStateManager.TexGen.R);
         GlStateManager.enableTexGenCoord(GlStateManager.TexGen.Q);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5890);
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glTranslatef(0.0F, (float)(Sys.getTime() * 1000L / Sys.getTimerResolution() % 700000L) / 700000.0F, 0.0F);
         GL11.glScalef(f7, f7, f7);
         GL11.glTranslatef(0.5F, 0.5F, 0.0F);
         GL11.glRotatef((i * i * 4321 + i * 9) * 2.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
         GL11.glTranslatef(-f2, -f4, -f3);
         f10 = f9 + (float)ActiveRenderInfo.getPosition().doubleValue3;
         GL11.glTranslatef(
            (float)ActiveRenderInfo.getPosition().doubleValue * f6 / f10, (float)ActiveRenderInfo.getPosition().doubleValue2 * f6 / f10, -f3
         );
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         worldRenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
         float f13 = (RANDOM.nextFloat() * 0.5F + 0.1F) * f8;
         float f14 = (RANDOM.nextFloat() * 0.5F + 0.4F) * f8;
         float f15 = (RANDOM.nextFloat() * 0.5F + 0.5F) * f8;
         if (i == 0) {
            f13 = f14 = f15 = 1.0F * f8;
         }

         worldRenderer.pos(d, d2 + f5, d3).color(f13, f14, f15, 1.0F).endVertex();
         worldRenderer.pos(d, d2 + f5, d3 + 1.0).color(f13, f14, f15, 1.0F).endVertex();
         worldRenderer.pos(d + 1.0, d2 + f5, d3 + 1.0).color(f13, f14, f15, 1.0F).endVertex();
         worldRenderer.pos(d + 1.0, d2 + f5, d3).color(f13, f14, f15, 1.0F).endVertex();
         tessellator.draw();
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         this.bindTexture(END_SKY_TEXTURE);
      }

      GlStateManager.disableBlend();
      GlStateManager.disableTexGenCoord(GlStateManager.TexGen.S);
      GlStateManager.disableTexGenCoord(GlStateManager.TexGen.T);
      GlStateManager.disableTexGenCoord(GlStateManager.TexGen.R);
      GlStateManager.disableTexGenCoord(GlStateManager.TexGen.Q);
      GlStateManager.enableLighting();
   }

   private FloatBuffer getFloatBuffer(float f, float f2, float f3, float f4) {
      this.buffer.clear();
      this.buffer.put(f).put(f2).put(f3).put(f4);
      this.buffer.flip();
      return this.buffer;
   }
}
