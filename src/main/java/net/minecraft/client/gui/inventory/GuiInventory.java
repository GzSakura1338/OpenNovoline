package net.minecraft.client.gui.inventory;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.gui.achievement.GuiStats;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

public class GuiInventory extends InventoryEffectRenderer {
   private float oldMouseY;
   private float oldMouseX;

   @Override
   public void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(GuiContainer.inventoryBackground);
      int n3 = this.guiLeft;
      int n4 = this.guiTop;
      this.drawTexturedModalRect(n3, n4, 0, 0, this.xSize, this.ySize);
      drawEntityOnScreen(n3 + 51, n4 + 75, 30, n3 + 51 - this.oldMouseX, n4 + 75 - 50 - this.oldMouseY, this.mc.thePlayer);
   }

   @Override
   public void drawGuiContainerForegroundLayer(int n, int n2) {
      this.fontRendererObj.drawString(I18n.format("container.crafting"), 86.0F, 16.0F, 4210752);
   }

   public GuiInventory(EntityPlayer entityPlayer) {
      super(entityPlayer.inventoryContainer);
   }

   @Override
   public void updateScreen() {
      if (this.mc.playerController.isInCreativeMode()) {
         this.mc.displayGuiScreen(new GuiContainerCreative(this.mc.thePlayer));
      }

      this.updateActivePotionEffects();
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.id == 0) {
         this.mc.displayGuiScreen(new GuiAchievements(this, this.mc.thePlayer.getStatWriter()));
      } else if (guiButton.id == 1) {
         this.mc.displayGuiScreen(new GuiStats(this, this.mc.thePlayer.getStatWriter()));
      }
   }

   public static void drawEntityOnScreen(int n, int n2, int n3, float f, float f2, EntityLivingBase entityLivingBase) {
      GlStateManager.enableColorMaterial();
      GL11.glPushMatrix();
      GL11.glTranslatef(n, n2, 50.0F);
      GL11.glScalef(-n3, n3, n3);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      float f3 = entityLivingBase.renderYawOffset;
      float f4 = entityLivingBase.rotationYaw;
      float f5 = entityLivingBase.rotationPitch;
      float f6 = entityLivingBase.prevRotationYawHead;
      float f7 = entityLivingBase.rotationYawHead;
      GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
      float f8 = (float)Math.atan(f / 40.0F);
      float f9 = -((float)Math.atan(f2 / 40.0F));
      GL11.glRotatef(f9 * 20.0F, 1.0F, 0.0F, 0.0F);
      entityLivingBase.renderYawOffset = f8 * 20.0F;
      entityLivingBase.rotationYaw = f8 * 40.0F;
      entityLivingBase.rotationPitch = f9 * 20.0F;
      entityLivingBase.rotationYawHead = entityLivingBase.rotationYaw;
      entityLivingBase.prevRotationYawHead = entityLivingBase.rotationYaw;
      GL11.glTranslatef(0.0F, 0.0F, 0.0F);
      RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();
      renderManager.setPlayerViewY(180.0F);
      renderManager.setRenderShadow(false);
      renderManager.handleEntity(entityLivingBase, 0.0, 0.0, 0.0, 0.0F, 1.0F);
      renderManager.setRenderShadow(true);
      entityLivingBase.renderYawOffset = f3;
      entityLivingBase.rotationYaw = f4;
      entityLivingBase.rotationPitch = f5;
      entityLivingBase.prevRotationYawHead = f6;
      entityLivingBase.rotationYawHead = f7;
      GL11.glPopMatrix();
      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      GlStateManager.disableRescaleNormal();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      super.drawScreen(n, n2, f);
      this.oldMouseX = n;
      this.oldMouseY = n2;
   }

   @Override
   public void initGui() {
      this.buttonList.clear();
      this.mc.thePlayer.inventory.setItemStack(null);
      if (this.mc.playerController.isInCreativeMode()) {
         this.mc.displayGuiScreen(new GuiContainerCreative(this.mc.thePlayer));
      } else {
         super.initGui();
      }
   }
}
