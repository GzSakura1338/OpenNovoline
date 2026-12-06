package net.minecraft.client.gui;

import net.minecraft.client.settings.GameSettings;

public class GuiOptionButton extends GuiButton {
   private final GameSettings.Options enumOptions;

   public GuiOptionButton(int id, int doubleValue2, int doubleValue, GameSettings.Options enumOptions, String displayString) {
      super(id, doubleValue2, doubleValue, 150, 20, displayString);
      this.enumOptions = enumOptions;
   }

   public GameSettings.Options returnEnumOptions() {
      return this.enumOptions;
   }

   public GuiOptionButton(int id, int doubleValue2, int doubleValue, String displayString) {
      this(id, doubleValue2, doubleValue, (GameSettings.Options)null, displayString);
   }

   public GuiOptionButton(int id, int doubleValue2, int doubleValue, int intValue, int yPosition, String displayString) {
      super(id, doubleValue2, doubleValue, intValue, yPosition, displayString);
      this.enumOptions = null;
   }
}
