package wtf.novoline.gui.alt;

public class CookieBackButton extends CookiePanelButton {
   public final CookieLoginPanel cookieLoginPanel;

   @Override
   public double getX() {
      return this.getParent().getX() - 220.3F - this.getParent().getParent().getParent().getAmount5();
   }

   @Override
   public boolean isActive() {
      return true;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2)) {
         this.getParent().setActive(false);
         this.getParent().getParent().setActive(true);
      }
   }

   public CookieBackButton(CookieLoginPanel cookieLoginPanel, CookieLoginPanel t, String text) {
      super(t, text);
      this.cookieLoginPanel = cookieLoginPanel;
   }
}
