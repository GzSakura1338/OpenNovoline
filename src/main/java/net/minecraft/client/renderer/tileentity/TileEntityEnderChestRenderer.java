package net.minecraft.client.renderer.tileentity;

import wtf.novoline.module.Modules;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.ChestESP;

public class TileEntityEnderChestRenderer extends TileEntitySpecialRenderer<TileEntityEnderChest> {
   private static final ResourceLocation ENDER_CHEST_TEXTURE = new ResourceLocation("textures/entity/chest/ender.png");
   private final ModelChest chestModel = new ModelChest();

   public void renderTileEntityAt(TileEntityEnderChest tileEntityEnderChest, double d, double d2, double d3, float f, int n) {
      int n2 = 0;
      if (tileEntityEnderChest.hasWorldObj()) {
         n2 = tileEntityEnderChest.getBlockMetadata();
      }

      if (n >= 0) {
         this.bindTexture(TileEntitySpecialRenderer.DESTROY_STAGES[n]);
         GL11.glMatrixMode(5890);
         GL11.glPushMatrix();
         GL11.glScalef(4.0F, 4.0F, 1.0F);
         GL11.glTranslatef(0.0625F, 0.0625F, 0.0625F);
         GL11.glMatrixMode(5888);
      } else {
         this.bindTexture(ENDER_CHEST_TEXTURE);
      }

      GL11.glPushMatrix();
      GlStateManager.enableRescaleNormal();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glTranslatef((float)d, (float)d2 + 1.0F, (float)d3 + 1.0F);
      GL11.glScalef(1.0F, -1.0F, -1.0F);
      GL11.glTranslatef(0.5F, 0.5F, 0.5F);
      int n3 = 0;
      if (n2 == 2) {
         n3 = 180;
      }

      if (n2 == 3) {
         n3 = 0;
      }

      if (n2 == 4) {
         n3 = 90;
      }

      if (n2 == 5) {
         n3 = -90;
      }

      GL11.glRotatef(n3, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      float f2 = tileEntityEnderChest.prevLidAngle + (tileEntityEnderChest.lidAngle - tileEntityEnderChest.prevLidAngle) * f;
      f2 = 1.0F - f2;
      f2 = 1.0F - f2 * f2 * f2;
      this.chestModel.chestLid.rotateAngleX = -(f2 * (float) Math.PI / 2.0F);
      ChestESP module = Modules.CHESTESP.getModule();
      if (module.isEnabled() && tileEntityEnderChest.hasWorldObj()) {
         if (module.getMode().checkText3("Outline")) {
            float[] fArray = module.toRgbWithAlpha200(module.getColorEnder().getColor());
            int n4 = module.toArgb(fArray[0] / 255.0F, fArray[1] / 255.0F, fArray[2] / 255.0F, 1.0F);
            this.chestModel.renderAll();
            module.renderOne();
            this.chestModel.renderAll();
            module.renderTwo();
            this.chestModel.renderAll();
            module.renderThreeDuplicate();
            module.renderFour(n4);
            this.chestModel.renderAll();
            module.renderFive();
         } else if (module.getMode().checkText3("Chams")) {
            int rgb = module.getColorHidden().getColor().getRGB();
            GL11.glPushMatrix();
            GL11.glDisable(3553);
            GL11.glEnable(3042);
            GL11.glDisable(2896);
            GL11.glBlendFunc(770, 771);
            GlStateManager.disableDepth();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GL11.glColor4f((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, 255.0F);
            this.chestModel.renderAll();
            GlStateManager.enableDepth();
            rgb = module.getColorVisible().getColor().getRGB();
            GL11.glColor4f((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, 255.0F);
            this.chestModel.renderAll();
            GL11.glEnable(2896);
            GL11.glDisable(3042);
            GL11.glEnable(3553);
            GL11.glPopMatrix();
         } else {
            this.chestModel.renderAll();
         }
      } else {
         this.chestModel.renderAll();
      }

      GlStateManager.disableRescaleNormal();
      GL11.glPopMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      if (n >= 0) {
         GL11.glMatrixMode(5890);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
      }
   }
}
