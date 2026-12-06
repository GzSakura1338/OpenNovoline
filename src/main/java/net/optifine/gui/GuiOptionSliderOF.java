package net.optifine.gui;

import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.settings.GameSettings;

public class GuiOptionSliderOF extends GuiOptionSlider implements IOptionControl {
   private GameSettings.Options option = null;

   public GuiOptionSliderOF(int id, int doubleValue2, int doubleValue, GameSettings.Options options) {
      super(id, doubleValue2, doubleValue, options);
      this.option = options;
   }

   @Override
   public GameSettings.Options getOption() {
      return this.option;
   }
}
