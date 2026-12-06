package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.lwjgl.opengl.GL11;

public class LayerDeadmau5Head implements LayerRenderer<AbstractClientPlayer> {
   private final RenderPlayer playerRenderer;

   public void doRenderLayer(AbstractClientPlayer abstractClientPlayer, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if (abstractClientPlayer.getName().equals("deadmau5") && abstractClientPlayer.hasSkin() && !abstractClientPlayer.isInvisible()) {
         this.playerRenderer.bindTexture(abstractClientPlayer.getLocationSkin());

         for (int i = 0; i < 2; i++) {
            float f8 = abstractClientPlayer.prevRotationYaw
               + (abstractClientPlayer.rotationYaw - abstractClientPlayer.prevRotationYaw) * f3
               - (abstractClientPlayer.prevRenderYawOffset + (abstractClientPlayer.renderYawOffset - abstractClientPlayer.prevRenderYawOffset) * f3);
            float f9 = abstractClientPlayer.prevRotationPitch + (abstractClientPlayer.rotationPitch - abstractClientPlayer.prevRotationPitch) * f3;
            GL11.glPushMatrix();
            GL11.glRotatef(f8, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(f9, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.375F * (i * 2 - 1), 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.375F, 0.0F);
            GL11.glRotatef(-f9, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-f8, 0.0F, 1.0F, 0.0F);
            float f10 = 1.3333334F;
            GL11.glScalef(f10, f10, f10);
            this.playerRenderer.getMainModel().renderDeadmau5Head(0.0625F);
            GL11.glPopMatrix();
         }
      }
   }

   @Override
   public boolean shouldCombineTextures() {
      return true;
   }

   public LayerDeadmau5Head(RenderPlayer playerRenderer) {
      this.playerRenderer = playerRenderer;
   }
}
