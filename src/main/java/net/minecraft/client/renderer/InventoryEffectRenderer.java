package net.minecraft.client.renderer;

import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public abstract class InventoryEffectRenderer extends GuiContainer {
   private boolean hasActivePotionEffects;

   private void drawActivePotionEffects() {
      int n = this.guiLeft - 124;
      int n2 = this.guiTop;
      Collection activePotionEffects = this.mc.thePlayer.getActivePotionEffects();
      if (!activePotionEffects.isEmpty()) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableLighting();
         int n3 = 33;
         if (activePotionEffects.size() > 5) {
            n3 = 132 / (activePotionEffects.size() - 1);
         }

         for (PotionEffect potionEffect : this.mc.thePlayer.getActivePotionEffects()) {
            Potion potion = Potion.potionTypes[potionEffect.getPotionID()];
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(GuiContainer.inventoryBackground);
            this.drawTexturedModalRect(n, n2, 0, 166, 140, 32);
            if (potion.hasStatusIcon()) {
               int statusIconIndex = potion.getStatusIconIndex();
               this.drawTexturedModalRect(n + 6, n2 + 7, statusIconIndex % 8 * 18, 198 + statusIconIndex / 8 * 18, 18, 18);
            }

            String string = I18n.format(potion.getName());
            if (potionEffect.getAmplifier() == 1) {
               string = string + " " + I18n.format("enchantment.level.2");
            } else if (potionEffect.getAmplifier() == 2) {
               string = string + " " + I18n.format("enchantment.level.3");
            } else if (potionEffect.getAmplifier() == 3) {
               string = string + " " + I18n.format("enchantment.level.4");
            }

            this.fontRendererObj.drawStringWithShadow(string, n + 10 + 18, n2 + 6, 16777215);
            String string2 = Potion.getDurationString(potionEffect);
            this.fontRendererObj.drawStringWithShadow(string2, n + 10 + 18, n2 + 6 + 10, 8355711);
            n2 += n3;
         }
      }
   }

   @Override
   public void initGui() {
      super.initGui();
      this.updateActivePotionEffects();
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      super.drawScreen(n, n2, f);
      this.drawActivePotionEffects();
   }

   public static void handleNumber(int n, int n2) {
      int n3 = n - 124;
      int n4 = n2;
      Collection activePotionEffects = Minecraft.getMinecraft().thePlayer.getActivePotionEffects();
      if (!activePotionEffects.isEmpty()) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableLighting();
         int n5 = 33;
         if (activePotionEffects.size() > 5) {
            n5 = 132 / (activePotionEffects.size() - 1);
         }

         for (PotionEffect potionEffect : Minecraft.getMinecraft().thePlayer.getActivePotionEffects()) {
            Potion potion = Potion.potionTypes[potionEffect.getPotionID()];
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            Minecraft.getMinecraft().getTextureManager().bindTexture(GuiContainer.inventoryBackground);
            Gui.handleNumber2(n3, n4, 0, 166, 140, 32);
            if (potion.hasStatusIcon()) {
               int statusIconIndex = potion.getStatusIconIndex();
               Gui.handleNumber2(n3 + 6, n4 + 7, statusIconIndex % 8 * 18, 198 + statusIconIndex / 8 * 18, 18, 18);
            }

            String string = I18n.format(potion.getName());
            if (potionEffect.getAmplifier() == 1) {
               string = string + " " + I18n.format("enchantment.level.2");
            } else if (potionEffect.getAmplifier() == 2) {
               string = string + " " + I18n.format("enchantment.level.3");
            } else if (potionEffect.getAmplifier() == 3) {
               string = string + " " + I18n.format("enchantment.level.4");
            }

            Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(string, n3 + 10 + 18, n4 + 6, 16777215);
            String string2 = Potion.getDurationString(potionEffect);
            Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(string2, n3 + 10 + 18, n4 + 6 + 10, 8355711);
            n4 += n5;
         }
      }
   }

   public InventoryEffectRenderer(Container inventorySlots) {
      super(inventorySlots);
   }

   public void updateActivePotionEffects() {
      this.guiLeft = (this.width - this.xSize) / 2;
      this.hasActivePotionEffects = false;
   }
}
