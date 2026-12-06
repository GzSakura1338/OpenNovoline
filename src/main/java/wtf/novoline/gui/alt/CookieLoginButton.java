package wtf.novoline.gui.alt;

public class CookieLoginButton extends CookiePanelButton {
   public final CookieLoginPanel cookieLoginPanel;

   @Override
   public double getX() {
      return this.getParent().getX() - 220.3F + 107.5 - this.getParent().getParent().getParent().getAmount5();
   }

   @Override
   public boolean isActive() {
      return CookieLoginPanel.altAccountOf(this.cookieLoginPanel) != null;
   }

   public CookieLoginButton(CookieLoginPanel cookieLoginPanel, CookieLoginPanel t, String text) {
      super(t, text);
      this.cookieLoginPanel = cookieLoginPanel;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.isActive() && this.checkNumber(n, n2)) {
         ProfileManagerPanel parent = this.getParent().getParent().getParent();
         AltAccount altAccount = this.getParent().getAltAccount().computeAltAccount3(CookieLoginPanel.cookieFileFieldOf(this.cookieLoginPanel).getText());
         parent.getAccounts().setValue(altAccount);
         parent.saveAccounts();
         this.getParent().setActive(false);
         this.getParent().getParent().setActive(true);
      }
   }
}
