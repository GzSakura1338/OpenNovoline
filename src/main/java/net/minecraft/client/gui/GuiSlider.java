package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

public class GuiSlider extends GuiButton {
   private String name;
   private GuiSliderFormatHelper formatHelper;
   private float sliderPosition = 1.0F;
   private final float min;
   public boolean isMouseDown;
   private final float max;
   private final GuiPageButtonList.GuiResponder responder;

   public GuiSlider(GuiPageButtonList.GuiResponder responder, int id, int doubleValue2, int doubleValue, String name, float f, float f2, float f3, GuiSliderFormatHelper hasText5) {
      super(id, doubleValue2, doubleValue, 150, 20, "");
      this.name = name;
      this.min = f;
      this.max = f2;
      this.sliderPosition = (f3 - f) / (f2 - f);
      this.formatHelper = hasText5;
      this.responder = responder;
      this.displayString = this.getDisplayString();
   }

   @Override
   public void mouseDragged(Minecraft minecraft, int n, int n2) {
      if (this.visible) {
         if (this.isMouseDown) {
            this.sliderPosition = (float)(n - (this.doubleValue2 + 4.0)) / (this.intValue - 8);
            if (this.sliderPosition < 0.0F) {
               this.sliderPosition = 0.0F;
            }

            if (this.sliderPosition > 1.0F) {
               this.sliderPosition = 1.0F;
            }

            this.displayString = this.getDisplayString();
            this.responder.setEntryValue(this.id, this.getValue());
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect((int)this.doubleValue2 + (int)(this.sliderPosition * (this.intValue - 8)), (int)this.doubleValue, 0, 66, 4, 20);
         this.drawTexturedModalRect((int)this.doubleValue2 + (int)(this.sliderPosition * (this.intValue - 8)) + 4, (int)this.doubleValue, 196, 66, 4, 20);
      }
   }

   public void setSliderValue(float f, boolean flag) {
      this.sliderPosition = (f - this.min) / (this.max - this.min);
      this.displayString = this.getDisplayString();
      if (flag) {
         this.responder.setEntryValue(this.id, this.getValue());
      }
   }

   @Override
   public void mouseReleased(int n, int n2) {
      this.isMouseDown = false;
   }

   @Override
   public int getHoverState(boolean flag) {
      return 0;
   }

   public float getValue() {
      return this.min + (this.max - this.min) * this.sliderPosition;
   }

   @Override
   public String getDisplayString() {
      return this.formatHelper == null
         ? I18n.format(this.name) + ": " + this.getValue()
         : this.formatHelper.getText(this.id, I18n.format(this.name), this.getValue());
   }

   @Override
   public boolean mousePressed(Minecraft minecraft, int n, int n2) {
      if (super.mousePressed(minecraft, n, n2)) {
         this.sliderPosition = (float)(n - (this.doubleValue2 + 4.0)) / (this.intValue - 8);
         if (this.sliderPosition < 0.0F) {
            this.sliderPosition = 0.0F;
         }

         if (this.sliderPosition > 1.0F) {
            this.sliderPosition = 1.0F;
         }

         this.displayString = this.getDisplayString();
         this.responder.setEntryValue(this.id, this.getValue());
         this.isMouseDown = true;
         return true;
      } else {
         return false;
      }
   }

   public void setSliderPosition(float f) {
      this.sliderPosition = f;
      this.displayString = this.getDisplayString();
      this.responder.setEntryValue(this.id, this.getValue());
   }

   public float getSliderPosition() {
      return this.sliderPosition;
   }
}
