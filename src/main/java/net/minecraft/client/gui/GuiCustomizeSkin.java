package net.minecraft.client.gui;

import cc.novoline.synthetic.GuiCustomizeSkinAccess;
import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EnumPlayerModelParts;

public class GuiCustomizeSkin extends GuiScreen {
   private final GuiScreen parentScreen;
   private String title;

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 20, 16777215);
      super.drawScreen(n, n2, f);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (guiButton instanceof GuiCustomizeSkin.ButtonPart) {
            EnumPlayerModelParts enumPlayerModelParts = ((GuiCustomizeSkin.ButtonPart)guiButton).playerModelParts;
            this.mc.gameSettings.switchModelPartEnabled(enumPlayerModelParts);
            guiButton.displayString = this.getMessage(enumPlayerModelParts);
         }
      }
   }

   public GuiCustomizeSkin(GuiScreen parentScreen) {
      this.parentScreen = parentScreen;
   }

   private String getMessage(EnumPlayerModelParts enumPlayerModelParts) {
      String string;
      if (this.mc.gameSettings.getModelParts().contains(enumPlayerModelParts)) {
         string = I18n.format("options.on");
      } else {
         string = I18n.format("options.off");
      }

      return enumPlayerModelParts.getNameComponent().getFormattedText() + ": " + string;
   }

   public static String createText(GuiCustomizeSkin guiCustomizeSkin, EnumPlayerModelParts enumPlayerModelParts) {
      return guiCustomizeSkin.getMessage(enumPlayerModelParts);
   }

   @Override
   public void initGui() {
      int n = 0;
      this.title = I18n.format("options.skinCustomisation.title");

      for (EnumPlayerModelParts enumPlayerModelParts : EnumPlayerModelParts.values()) {
         this.buttonList
            .add(
               new GuiCustomizeSkin.ButtonPart(enumPlayerModelParts.getPartId(), this.width / 2 - 155 + n % 2 * 160, this.height / 6 + 24 * (n >> 1), 150, 20, enumPlayerModelParts, null)
            );
         n++;
      }

      if (n % 2 == 1) {
         n++;
      }

      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 24 * (n >> 1), I18n.format("gui.done")));
   }

   public class ButtonPart extends GuiButton {
      private final EnumPlayerModelParts playerModelParts;

      public ButtonPart(int id, int doubleValue2, int doubleValue, int intValue, int yPosition, EnumPlayerModelParts enumPlayerModelParts, GuiCustomizeSkinAccess guiCustomizeSkinAccess) {
         this(id, doubleValue2, doubleValue, intValue, yPosition, enumPlayerModelParts);
      }

      private ButtonPart(int id, int doubleValue2, int doubleValue, int intValue, int yPosition, EnumPlayerModelParts enumPlayerModelParts) {
         super(id, doubleValue2, doubleValue, intValue, yPosition, GuiCustomizeSkin.createText(GuiCustomizeSkin.this, enumPlayerModelParts));
         this.playerModelParts = enumPlayerModelParts;
      }
   }
}
