package net.optifine.gui;

import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.settings.GameSettings;

public class GuiOptionButtonOF extends GuiOptionButton implements IOptionControl {
   private GameSettings.Options option = null;

   public GuiOptionButtonOF(int id, int doubleValue2, int doubleValue, GameSettings.Options enumOptions, String displayString) {
      super(id, doubleValue2, doubleValue, enumOptions, displayString);
      this.option = enumOptions;
   }

   @Override
   public GameSettings.Options getOption() {
      return this.option;
   }
}
