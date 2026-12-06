package wtf.novoline.gui;

import java.awt.Color;
import net.minecraft.client.gui.inventory.GuiContainer;
import wtf.novoline.module.Module;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.SfBoldFont;
import wtf.novoline.utils.animation.ScaleAnimation;
import wtf.novoline.utils.render.Colors;
import wtf.novoline.utils.render.MaskedRoundedRectShaderHolder;
import wtf.novoline.utils.render.RenderUtils;

public class ContainerModuleButton {
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private Module module;
   private int intValue;
   public final GuiContainer guiContainer;
   private CustomFontRenderer customFontRenderer;
   private double doubleValue4;
   private ScaleAnimation scaleAnimation;

   public void handleNumber(int n, int n2) {
      if (this.checkNumber(n, n2) && this.module.isEnabled()) {
         this.module.toggle();
      }
   }

   public static double calculateAmount(ContainerModuleButton containerModuleButton) {
      return containerModuleButton.doubleValue2;
   }

   public static int calculateNumber(ContainerModuleButton containerModuleButton, int n) {
      return containerModuleButton.intValue = n;
   }

   public void run() {
      MaskedRoundedRectShaderHolder.get(MaskedRoundedRectShaderHolder.INSTANCE)
         .draw(this.doubleValue, this.doubleValue4, this.doubleValue3, this.doubleValue2, 0.0, 4.0, new Color(0, 0, 0, 130), false);
      this.customFontRenderer
         .drawCenteredString(
            "Disable " + this.module.getName(),
            this.doubleValue + this.doubleValue3 / 2.0,
            this.doubleValue4 + this.doubleValue2 / 2.0 - this.customFontRenderer.getHeight() / 2,
            this.intValue,
            true
         );
      RenderUtils.drawRect(
         this.doubleValue - 1.0,
         this.doubleValue4 + this.doubleValue2,
         this.doubleValue + this.doubleValue3 + 1.0,
         this.doubleValue4 + this.doubleValue2 + 1.0,
         Colors.getHudColor(0L)
      );
   }

   public static double calculateAmount4(ContainerModuleButton containerModuleButton) {
      return containerModuleButton.doubleValue3;
   }

   public static ScaleAnimation scaleAnimationOf(ContainerModuleButton containerModuleButton) {
      return containerModuleButton.scaleAnimation;
   }

   public ContainerModuleButton(GuiContainer guiContainer, Module module) {
      this.guiContainer = guiContainer;
      this.scaleAnimation = new ScaleAnimation();
      this.customFontRenderer = SfBoldFont.FAMILY.ofSize(19);
      this.module = module;
      this.intValue = 16777215;
   }

   public boolean checkNumber(int n, int n2) {
      return n > this.doubleValue
         && n <= this.doubleValue + this.doubleValue3
         && n2 > this.doubleValue4
         && n2 <= this.doubleValue4 + this.doubleValue2;
   }

   public ContainerModuleButton(GuiContainer guiContainer, Module module, double doubleValue, double doubleValue4, double doubleValue3, double doubleValue2) {
      this.guiContainer = guiContainer;
      this.scaleAnimation = new ScaleAnimation();
      this.customFontRenderer = SfBoldFont.FAMILY.ofSize(19);
      this.module = module;
      this.intValue = 16777215;
      this.doubleValue = doubleValue;
      this.doubleValue4 = doubleValue4;
      this.doubleValue3 = doubleValue3;
      this.doubleValue2 = doubleValue2;
   }

   public static double calculateAmount3(ContainerModuleButton containerModuleButton) {
      return containerModuleButton.doubleValue4;
   }

   public static double calculateAmount2(ContainerModuleButton containerModuleButton) {
      return containerModuleButton.doubleValue;
   }
}
