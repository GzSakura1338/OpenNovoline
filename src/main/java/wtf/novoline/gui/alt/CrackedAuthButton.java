package wtf.novoline.gui.alt;

import java.awt.Color;
import wtf.novoline.font.CustomFontRenderer;
import wtf.novoline.font.PosteramaFont;
import wtf.novoline.font.ProfileIconsFont;

public class CrackedAuthButton extends AuthTypeButton {
   public final AuthTypePanel authTypePanel;

   public CrackedAuthButton(AuthTypePanel authTypePanel, AuthTypePanel t) {
      super(t);
      this.authTypePanel = authTypePanel;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         this.getParent().setActive(false);
         UsernamePanel usernamePanel = new UsernamePanel(this.getParent());
         usernamePanel.setActive(true);
         this.getParent().getParent().getParent().getComponents().add(usernamePanel);
      }
   }

   @Override
   public void draw(int n, int n2) {
      CustomFontRenderer customFontRenderer = ProfileIconsFont.FAMILY.ofSize(80);
      customFontRenderer.drawString(
         "D",
         this.getX() + 105.0 - customFontRenderer.getStringWidth("D") / 2,
         this.getY() + 28.0 - customFontRenderer.getHeight() / 2 - 8.0,
         new Color(172, 82, 220).darker().getRGB(),
         true
      );
      CustomFontRenderer customFontRenderer2 = PosteramaFont.FAMILY.ofSize(25);
      customFontRenderer2.drawString(
         "Cracked", this.getX() + 105.0 - customFontRenderer2.getStringWidth("Cracked") / 2, this.getY() + 28.0 - customFontRenderer2.getHeight() / 2 + 18.0, -1, true
      );
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 35.0;
   }
}
