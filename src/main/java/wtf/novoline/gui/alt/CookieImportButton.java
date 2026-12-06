package wtf.novoline.gui.alt;

import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.ProfileIconsFont;

public class CookieImportButton extends AltListButton {
   public final AltListPanel altListPanel;

   @Override
   public double getX() {
      return this.getParent().getX()
         - this.getParent().getParent().getAmount5()
         + 192.0
         - ProfileIconsFont.FAMILY.ofSize(40).getStringWidth("B") / 2;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         this.getParent().setActive(false);
         CookieLoginPanel cookieLoginPanel = new CookieLoginPanel(this.getParent());
         cookieLoginPanel.setActive(true);
         this.getParent().getParent().getComponents().add(cookieLoginPanel);
      }
   }

   public CookieImportButton(AltListPanel altListPanel, AltListPanel t, CustomFontRenderer customFontRenderer, String text) {
      super(t, customFontRenderer, text);
      this.altListPanel = altListPanel;
   }
}
