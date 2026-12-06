package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.spectator.ISpectatorMenuObject;
import net.minecraft.client.gui.spectator.ISpectatorMenuRecipient;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.gui.spectator.categories.SpectatorDetails;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;

public class GuiSpectator extends Gui implements ISpectatorMenuRecipient {
   private static final ResourceLocation WIDGETS_TEX_PATH = new ResourceLocation("textures/gui/widgets.png");
   public static final ResourceLocation SPECTATOR_WIDGETS = new ResourceLocation("textures/gui/spectator_widgets.png");
   private SpectatorMenu menu;
   private long lastSelectionTime;
   private final Minecraft mc;

   private float getHotbarAlpha() {
      long l = this.lastSelectionTime - Sys.getTime() * 1000L / Sys.getTimerResolution() + 5000L;
      return MathHelper.clamp_float((float)l / 2000.0F, 0.0F, 1.0F);
   }

   public void onHotbarSelected(int n) {
      this.lastSelectionTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      if (this.menu != null) {
         this.menu.selectSlot(n);
      } else {
         this.menu = new SpectatorMenu(this);
      }
   }

   private void renderSlot(int n, int n2, float f, float f2, ISpectatorMenuObject iSpectatorMenuObject) {
      this.mc.getTextureManager().bindTexture(SPECTATOR_WIDGETS);
      if (iSpectatorMenuObject != SpectatorMenu.EMPTY_SLOT) {
         int n3 = (int)(f2 * 255.0F);
         GL11.glPushMatrix();
         GL11.glTranslatef(n2, f, 0.0F);
         float f3 = iSpectatorMenuObject.isEnabled() ? 1.0F : 0.25F;
         GlStateManager.color(f3, f3, f3, f2);
         iSpectatorMenuObject.renderIcon(f3, n3);
         GL11.glPopMatrix();
         String string = String.valueOf(GameSettings.getKeyDisplayString(this.mc.gameSettings.keyBindsHotbar[n].getKeyCode()));
         if (n3 > 3 && iSpectatorMenuObject.isEnabled()) {
            this.mc
               .fontRendererObj
               .drawStringWithShadow(string, n2 + 19 - 2 - this.mc.fontRendererObj.calculateNumber(string), f + 6.0F + 3.0F, 16777215 + (n3 << 24));
         }
      }
   }

   public void onMiddleClick() {
      this.lastSelectionTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      if (this.isMenuActive()) {
         int selectedSlot = this.menu.getSelectedSlot();
         if (selectedSlot != -1) {
            this.menu.selectSlot(selectedSlot);
         }
      } else {
         this.menu = new SpectatorMenu(this);
      }
   }

   public void renderSelectedItem(ScaledResolution scaledResolution) {
      int n = (int)(this.getHotbarAlpha() * 255.0F);
      if (n > 3 && this.menu != null) {
         ISpectatorMenuObject selectedItem = this.menu.getSelectedItem();
         String string = selectedItem != SpectatorMenu.EMPTY_SLOT
            ? selectedItem.getSpectatorName().getFormattedText()
            : this.menu.getCurrentGroup().getPrompt().getFormattedText();
         if (string != null) {
            int n2 = (scaledResolution.getScaledWidth() - this.mc.fontRendererObj.calculateNumber(string)) / 2;
            int n3 = scaledResolution.getScaledHeight() - 35;
            GL11.glPushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            this.mc.fontRendererObj.drawStringWithShadow(string, n2, n3, 16777215 + (n << 24));
            GlStateManager.disableBlend();
            GL11.glPopMatrix();
         }
      }
   }

   public void renderPage(ScaledResolution scaledResolution, float f, int n, float f2, SpectatorDetails spectatorDetails) {
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(1.0F, 1.0F, 1.0F, f);
      this.mc.getTextureManager().bindTexture(WIDGETS_TEX_PATH);
      this.drawTexturedModalRect(n - 91, f2, 0, 0, 182, 22);
      if (spectatorDetails.getSelectedSlot() >= 0) {
         this.drawTexturedModalRect(n - 91 - 1 + spectatorDetails.getSelectedSlot() * 20, f2 - 1.0F, 0, 22, 24, 22);
      }

      GL11.glPushMatrix();
      GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GL11.glPopMatrix();

      for (int i = 0; i < 9; i++) {
         this.renderSlot(i, scaledResolution.getScaledWidth() / 2 - 90 + i * 20 + 2, f2 + 3.0F, f, spectatorDetails.getObject(i));
      }

      GlStateManager.disableLighting();
      GlStateManager.matrixMode(0);
      GlStateManager.matrixMode(1);
      GlStateManager.disableColorMaterial();
      GlStateManager.disableRescaleNormal();
      GlStateManager.disableBlend();
   }

   public boolean isMenuActive() {
      return this.menu != null;
   }

   public GuiSpectator(Minecraft mc) {
      this.mc = mc;
   }

   public void renderTooltip(ScaledResolution scaledResolution, float f) {
      if (this.menu != null) {
         float hotbarAlpha = this.getHotbarAlpha();
         if (hotbarAlpha <= 0.0F) {
            this.menu.exit();
         } else {
            int n = scaledResolution.getScaledWidth() / 2;
            float f3 = Gui.zLevel;
            Gui.zLevel = -90.0F;
            float f4 = scaledResolution.getScaledHeight() - 22.0F * hotbarAlpha;
            SpectatorDetails currentDetails = this.menu.getCurrentDetails();
            this.renderPage(scaledResolution, hotbarAlpha, n, f4, currentDetails);
            Gui.zLevel = f3;
         }
      }
   }

   public void scroll(int n) {
      int n2 = this.menu.getSelectedSlot() + n;

      while (n2 >= 0 && n2 <= 8 && (this.menu.getItem(n2) == SpectatorMenu.EMPTY_SLOT || !this.menu.getItem(n2).isEnabled())) {
         n2 += n;
      }

      if (n2 >= 0 && n2 <= 8) {
         this.menu.selectSlot(n2);
         this.lastSelectionTime = Sys.getTime() * 1000L / Sys.getTimerResolution();
      }
   }

   @Override
   public void onSpectatorMenuClosed(SpectatorMenu spectatorMenu) {
      this.menu = null;
      this.lastSelectionTime = 0L;
   }
}
