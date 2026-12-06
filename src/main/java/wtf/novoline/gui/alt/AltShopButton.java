package wtf.novoline.gui.alt;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.ProfileIconsFont;

public class AltShopButton extends AltListButton {
   public final AltListPanel altListPanel;

   @Override
   public double getX() {
      return this.getParent().getX()
         - this.getParent().getParent().getAmount5()
         + 165.0
         - ProfileIconsFont.FAMILY.ofSize(47).getStringWidth("F") / 2;
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 232.0;
   }

   public AltShopButton(AltListPanel altListPanel, AltListPanel t, CustomFontRenderer customFontRenderer, String text) {
      super(t, customFontRenderer, text);
      this.altListPanel = altListPanel;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         try {
            Desktop.getDesktop().browse(URI.create("https://alts.novoline.lol/"));
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }
      }
   }
}
