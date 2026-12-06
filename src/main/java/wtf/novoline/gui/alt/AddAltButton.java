package wtf.novoline.gui.alt;

import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.ProfileIconsFont;

public class AddAltButton extends AltListButton {
   public final AltListPanel altListPanel;

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         this.getParent().setActive(false);
         AuthTypePanel authTypePanel = new AuthTypePanel(this.getParent());
         authTypePanel.setActive(true);
         this.getParent().getParent().getComponents().add(authTypePanel);
      }
   }

   @Override
   public double getX() {
      return this.getParent().getX()
         - this.getParent().getParent().getAmount5()
         + 215.0
         - ProfileIconsFont.FAMILY.ofSize(45).getStringWidth("E") / 2;
   }

   public AddAltButton(AltListPanel altListPanel, AltListPanel t, CustomFontRenderer customFontRenderer, String text) {
      super(t, customFontRenderer, text);
      this.altListPanel = altListPanel;
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 231.0;
   }
}
