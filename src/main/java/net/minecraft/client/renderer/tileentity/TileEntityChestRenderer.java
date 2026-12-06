package net.minecraft.client.renderer.tileentity;

import wtf.novoline.module.Modules;
import java.util.Calendar;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.model.ModelLargeChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import wtf.novoline.module.visuals.ChestESP;

public class TileEntityChestRenderer extends TileEntitySpecialRenderer<TileEntityChest> {
   private static final ResourceLocation textureTrappedDouble = new ResourceLocation("textures/entity/chest/trapped_double.png");
   private static final ResourceLocation textureChristmasDouble = new ResourceLocation("textures/entity/chest/christmas_double.png");
   private static final ResourceLocation textureNormalDouble = new ResourceLocation("textures/entity/chest/normal_double.png");
   private static final ResourceLocation textureTrapped = new ResourceLocation("textures/entity/chest/trapped.png");
   private static final ResourceLocation textureChristmas = new ResourceLocation("textures/entity/chest/christmas.png");
   private static final ResourceLocation textureNormal = new ResourceLocation("textures/entity/chest/normal.png");
   private final ModelChest largeChest;
   private final ModelChest simpleChest = new ModelChest();
   private boolean isChristmas;

   public TileEntityChestRenderer() {
      this.largeChest = new ModelLargeChest();
      Calendar calendar = Calendar.getInstance();
      if (calendar.get(2) + 1 == 12 && calendar.get(5) >= 24 && calendar.get(5) <= 26) {
         this.isChristmas = true;
      }
   }

   public void renderTileEntityAt(TileEntityChest tileEntityChest, double d, double d2, double d3, float f, int n) {
      GlStateManager.enableDepth();
      GlStateManager.depthFunc(515);
      GlStateManager.depthMask(true);
      int n2;
      if (!tileEntityChest.hasWorldObj()) {
         n2 = 0;
      } else {
         Block blockType = tileEntityChest.getBlockType();
         n2 = tileEntityChest.getBlockMetadata();
         if (blockType instanceof BlockChest && n2 == 0) {
            ((BlockChest)blockType).checkForSurroundingChests(tileEntityChest.getWorld(), tileEntityChest.getPos(), tileEntityChest.getWorld().getBlockState(tileEntityChest.getPos()));
            n2 = tileEntityChest.getBlockMetadata();
         }

         tileEntityChest.checkForAdjacentChests();
      }

      if (tileEntityChest.adjacentChestZNeg == null && tileEntityChest.adjacentChestXNeg == null) {
         ModelChest modelChest;
         if (tileEntityChest.adjacentChestXPos == null && tileEntityChest.adjacentChestZPos == null) {
            modelChest = this.simpleChest;
            if (n >= 0) {
               this.bindTexture(TileEntitySpecialRenderer.DESTROY_STAGES[n]);
               GL11.glMatrixMode(5890);
               GL11.glPushMatrix();
               GL11.glScalef(4.0F, 4.0F, 1.0F);
               GL11.glTranslatef(0.0625F, 0.0625F, 0.0625F);
               GL11.glMatrixMode(5888);
            } else if (tileEntityChest.getChestType() == 1) {
               this.bindTexture(textureTrapped);
            } else if (this.isChristmas) {
               this.bindTexture(textureChristmas);
            } else {
               this.bindTexture(textureNormal);
            }
         } else {
            modelChest = this.largeChest;
            if (n >= 0) {
               this.bindTexture(TileEntitySpecialRenderer.DESTROY_STAGES[n]);
               GL11.glMatrixMode(5890);
               GL11.glPushMatrix();
               GL11.glScalef(8.0F, 4.0F, 1.0F);
               GL11.glTranslatef(0.0625F, 0.0625F, 0.0625F);
               GL11.glMatrixMode(5888);
            } else if (tileEntityChest.getChestType() == 1) {
               this.bindTexture(textureTrappedDouble);
            } else if (this.isChristmas) {
               this.bindTexture(textureChristmasDouble);
            } else {
               this.bindTexture(textureNormalDouble);
            }
         }

         GL11.glPushMatrix();
         GlStateManager.enableRescaleNormal();
         if (n < 0) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         }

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

         if (n2 == 2 && tileEntityChest.adjacentChestXPos != null) {
            GL11.glTranslatef(1.0F, 0.0F, 0.0F);
         }

         if (n2 == 5 && tileEntityChest.adjacentChestZPos != null) {
            GL11.glTranslatef(0.0F, 0.0F, -1.0F);
         }

         GL11.glRotatef(n3, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
         float f2 = tileEntityChest.prevLidAngle + (tileEntityChest.lidAngle - tileEntityChest.prevLidAngle) * f;
         if (tileEntityChest.adjacentChestZNeg != null) {
            float f3 = tileEntityChest.adjacentChestZNeg.prevLidAngle + (tileEntityChest.adjacentChestZNeg.lidAngle - tileEntityChest.adjacentChestZNeg.prevLidAngle) * f;
            if (f3 > f2) {
               f2 = f3;
            }
         }

         if (tileEntityChest.adjacentChestXNeg != null) {
            float f4 = tileEntityChest.adjacentChestXNeg.prevLidAngle + (tileEntityChest.adjacentChestXNeg.lidAngle - tileEntityChest.adjacentChestXNeg.prevLidAngle) * f;
            if (f4 > f2) {
               f2 = f4;
            }
         }

         f2 = 1.0F - f2;
         f2 = 1.0F - f2 * f2 * f2;
         modelChest.chestLid.rotateAngleX = -(f2 * (float) Math.PI / 2.0F);
         ChestESP module = Modules.CHESTESP.getModule();
         if (module.isEnabled() && tileEntityChest.hasWorldObj()) {
            if (module.getMode().checkText3("Outline") || module.getMode().checkText3("Combined")) {
               float[] fArray = module.toRgbWithAlpha200(module.getColor().getColor());
               int n4 = module.toArgb(fArray[0] / 255.0F, fArray[1] / 255.0F, fArray[2] / 255.0F, 1.0F);
               modelChest.renderAll();
               module.renderOne();
               modelChest.renderAll();
               module.renderTwoDuplicate();
               modelChest.renderAll();
               modelChest.renderAll();
               module.renderThree();
               module.renderFour(n4);
               modelChest.renderAll();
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
               modelChest.renderAll();
               GlStateManager.enableDepth();
               rgb = module.getColorVisible().getColor().getRGB();
               GL11.glColor4f((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, 255.0F);
               modelChest.renderAll();
               GL11.glEnable(2896);
               GL11.glDisable(3042);
               GL11.glEnable(3553);
               GL11.glPopMatrix();
            } else {
               modelChest.renderAll();
            }
         } else {
            modelChest.renderAll();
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
}
