package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class LayerCape implements LayerRenderer<AbstractClientPlayer> {
   private final RenderPlayer playerRenderer;

   public LayerCape(RenderPlayer playerRenderer) {
      this.playerRenderer = playerRenderer;
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

   public void doRenderLayer(AbstractClientPlayer abstractClientPlayer, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if (abstractClientPlayer.hasPlayerInfo() && !abstractClientPlayer.isInvisible() && abstractClientPlayer.getLocationCape() != null) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.playerRenderer.bindTexture(abstractClientPlayer.getLocationCape());
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.0F, 0.125F);
         double d = abstractClientPlayer.prevChasingPosX + (abstractClientPlayer.chasingPosX - abstractClientPlayer.prevChasingPosX) * f3 - (abstractClientPlayer.prevPosX + (abstractClientPlayer.posX - abstractClientPlayer.prevPosX) * f3);
         double d2 = abstractClientPlayer.prevChasingPosY + (abstractClientPlayer.chasingPosY - abstractClientPlayer.prevChasingPosY) * f3 - (abstractClientPlayer.prevPosY + (abstractClientPlayer.posY - abstractClientPlayer.prevPosY) * f3);
         double d3 = abstractClientPlayer.prevChasingPosZ + (abstractClientPlayer.chasingPosZ - abstractClientPlayer.prevChasingPosZ) * f3 - (abstractClientPlayer.prevPosZ + (abstractClientPlayer.posZ - abstractClientPlayer.prevPosZ) * f3);
         float f8 = abstractClientPlayer.prevRenderYawOffset + (abstractClientPlayer.renderYawOffset - abstractClientPlayer.prevRenderYawOffset) * f3;
         double d4 = MathHelper.sin(f8 * (float) Math.PI / 180.0F);
         double d5 = -MathHelper.cos(f8 * (float) Math.PI / 180.0F);
         float f9 = (float)d2 * 10.0F;
         f9 = MathHelper.clamp_float(f9, -6.0F, 32.0F);
         float f10 = (float)(d * d4 + d3 * d5) * 100.0F;
         float f11 = (float)(d * d5 - d3 * d4) * 100.0F;
         if (f10 < 0.0F) {
            f10 = 0.0F;
         }

         if (f10 > 165.0F) {
            f10 = 165.0F;
         }

         float f12 = abstractClientPlayer.prevCameraYaw + (abstractClientPlayer.cameraYaw - abstractClientPlayer.prevCameraYaw) * f3;
         f9 += MathHelper.sin((abstractClientPlayer.prevDistanceWalkedModified + (abstractClientPlayer.distanceWalkedModified - abstractClientPlayer.prevDistanceWalkedModified) * f3) * 6.0F)
            * 32.0F
            * f12;
         if (abstractClientPlayer.isSneaking()) {
            f9 += 25.0F;
            GL11.glTranslatef(0.0F, 0.142F, -0.0178F);
         }

         GL11.glRotatef(6.0F + f10 / 2.0F + f9, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(f11 / 2.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-f11 / 2.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         this.playerRenderer.getMainModel().renderCape(0.0625F);
         GL11.glPopMatrix();
      }
   }
}
