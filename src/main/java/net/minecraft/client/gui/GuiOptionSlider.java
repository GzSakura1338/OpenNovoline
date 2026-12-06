package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MathHelper;

public class GuiOptionSlider extends GuiButton {
   private final float valueMax;
   private float sliderValue = 1.0F;
   private GameSettings.Options options;
   private final float valueMin;
   public boolean dragging;

   @Override
   public boolean mousePressed(Minecraft minecraft, int n, int n2) {
      if (super.mousePressed(minecraft, n, n2)) {
         this.sliderValue = (float)(n - (this.doubleValue2 + 4.0)) / (this.intValue - 8);
         this.sliderValue = MathHelper.clamp_float(this.sliderValue, 0.0F, 1.0F);
         minecraft.gameSettings.setOptionFloatValue(this.options, this.options.denormalizeValue(this.sliderValue));
         this.displayString = minecraft.gameSettings.getKeyBinding(this.options);
         this.dragging = true;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public int getHoverState(boolean flag) {
      return 0;
   }

   public GuiOptionSlider(int id, int doubleValue2, int doubleValue, GameSettings.Options options, float valueMin, float valueMax) {
      super(id, doubleValue2, doubleValue, 150, 20, "");
      this.options = options;
      this.valueMin = valueMin;
      this.valueMax = valueMax;
      Minecraft minecraft = Minecraft.getMinecraft();
      this.sliderValue = options.normalizeValue(minecraft.gameSettings.getOptionFloatValue(options));
      this.displayString = minecraft.gameSettings.getKeyBinding(options);
   }

   @Override
   public void mouseDragged(Minecraft minecraft, int n, int n2) {
      if (this.visible) {
         if (this.dragging) {
            this.sliderValue = (float)(n - (this.doubleValue2 + 4.0)) / (this.intValue - 8);
            this.sliderValue = MathHelper.clamp_float(this.sliderValue, 0.0F, 1.0F);
            float f = this.options.denormalizeValue(this.sliderValue);
            minecraft.gameSettings.setOptionFloatValue(this.options, f);
            this.sliderValue = this.options.normalizeValue(f);
            this.displayString = minecraft.gameSettings.getKeyBinding(this.options);
         }

         minecraft.getTextureManager().bindTexture(GuiButton.buttonTextures);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect((int)this.doubleValue2 + (int)(this.sliderValue * (this.intValue - 8)), (int)this.doubleValue, 0, 66, 4, 20);
         this.drawTexturedModalRect((int)this.doubleValue2 + (int)(this.sliderValue * (this.intValue - 8)) + 4, (int)this.doubleValue, 196, 66, 4, 20);
      }
   }

   public GuiOptionSlider(int id, int doubleValue2, int doubleValue, GameSettings.Options options) {
      this(id, doubleValue2, doubleValue, options, 0.0F, 1.0F);
   }

   @Override
   public void mouseReleased(int n, int n2) {
      this.dragging = false;
   }
}
