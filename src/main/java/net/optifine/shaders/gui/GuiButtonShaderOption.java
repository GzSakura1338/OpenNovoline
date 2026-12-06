package net.optifine.shaders.gui;

import net.minecraft.client.gui.GuiButton;
import net.optifine.shaders.config.ShaderOption;

public class GuiButtonShaderOption extends GuiButton {
   private ShaderOption shaderOption = null;

   public ShaderOption getShaderOption() {
      return this.shaderOption;
   }

   public GuiButtonShaderOption(int id, int doubleValue2, int doubleValue, int intValue, int yPosition, ShaderOption shaderOption, String displayString) {
      super(id, doubleValue2, doubleValue, intValue, yPosition, displayString);
      this.shaderOption = shaderOption;
   }
}
