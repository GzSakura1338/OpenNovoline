package net.minecraft.realms;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;

public class RealmsSliderButton extends RealmsButton {
   private final float floatValue2;
   public boolean flag;
   public float floatValue = 1.0F;
   private int intValue;
   private final float floatValue3;

   public void noop(float f) {
   }

   public float calculateAmount(float f) {
      return MathHelper.clamp_float((this.getFloat4(f) - this.floatValue3) / (this.floatValue2 - this.floatValue3), 0.0F, 1.0F);
   }

   @Override
   public void handleNumber2(int n, int n2) {
      this.floatValue = (float)(n - (this.getGuiButtonRealmsProxy().doubleValue2 + 4.0)) / (this.getGuiButtonRealmsProxy().getButtonWidth() - 8);
      this.floatValue = MathHelper.clamp_float(this.floatValue, 0.0F, 1.0F);
      this.noop(this.calculateAmount2(this.floatValue));
      this.getGuiButtonRealmsProxy().displayString = this.getString();
      this.flag = true;
   }

   public float getFloat4(float f) {
      f = this.getFloat(f);
      return MathHelper.clamp_float(f, this.floatValue3, this.floatValue2);
   }

   @Override
   public void handleNumber3(int n, int n2) {
      if (this.getGuiButtonRealmsProxy().visible) {
         if (this.flag) {
            this.floatValue = (float)(n - (this.getGuiButtonRealmsProxy().doubleValue2 + 4.0)) / (this.getGuiButtonRealmsProxy().getButtonWidth() - 8);
            this.floatValue = MathHelper.clamp_float(this.floatValue, 0.0F, 1.0F);
            float f = this.calculateAmount2(this.floatValue);
            this.noop(f);
            this.floatValue = this.calculateAmount(f);
            this.getGuiButtonRealmsProxy().displayString = this.getString();
         }

         Minecraft.getMinecraft().getTextureManager().bindTexture(RealmsButton.resourceLocation);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect(
            (int)this.getGuiButtonRealmsProxy().doubleValue2 + (int)(this.floatValue * (this.getGuiButtonRealmsProxy().getButtonWidth() - 8)),
            (int)this.getGuiButtonRealmsProxy().doubleValue,
            0,
            66,
            4,
            20
         );
         this.drawTexturedModalRect(
            (int)this.getGuiButtonRealmsProxy().doubleValue2 + (int)(this.floatValue * (this.getGuiButtonRealmsProxy().getButtonWidth() - 8)) + 4,
            (int)this.getGuiButtonRealmsProxy().doubleValue,
            196,
            66,
            4,
            20
         );
      }
   }

   public float calculateAmount2(float f) {
      return this.getFloat4(this.floatValue3 + (this.floatValue2 - this.floatValue3) * MathHelper.clamp_float(f, 0.0F, 1.0F));
   }

   @Override
   public int getInt(boolean flag) {
      return 0;
   }

   public float getFloat(float f) {
      if (this.intValue > 0) {
         f = this.intValue * Math.round(f / this.intValue);
      }

      return f;
   }

   public String getString() {
      return "";
   }

   @Override
   public void handleNumber(int n, int n2) {
      this.flag = false;
   }

   public RealmsSliderButton(int n, int n2, int n3, int n4, int floatValue2) {
      this(n, n2, n3, n4, 0, 1.0F, floatValue2);
   }

   public RealmsSliderButton(int n, int n2, int n3, int n4, int n5, float floatValue3, float floatValue2) {
      super(n, n2, n3, n4, 20, "");
      this.floatValue3 = floatValue3;
      this.floatValue2 = floatValue2;
      this.floatValue = this.calculateAmount(n5);
      this.getGuiButtonRealmsProxy().displayString = this.getString();
   }
}
