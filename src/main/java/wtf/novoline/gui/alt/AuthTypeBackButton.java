package wtf.novoline.gui.alt;

public class AuthTypeBackButton extends AuthPanelButton {
   public final AuthTypePanel authTypePanel;

   @Override
   public boolean isActive() {
      return true;
   }

   @Override
   public double getX() {
      return this.getParent().getX();
   }

   public AuthTypeBackButton(AuthTypePanel authTypePanel, AuthTypePanel t, String text) {
      super(t, text);
      this.authTypePanel = authTypePanel;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2)) {
         this.getParent().setActive(false);
         this.getParent().getParent().setActive(true);
      }
   }
}
