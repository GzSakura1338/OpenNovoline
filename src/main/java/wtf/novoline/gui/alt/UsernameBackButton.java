package wtf.novoline.gui.alt;

public class UsernameBackButton extends AuthPanelButton {
   public final UsernamePanel usernamePanel;

   @Override
   public boolean isActive() {
      return true;
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 225.0;
   }

   public UsernameBackButton(UsernamePanel usernamePanel, AuthTypePanel t, String text) {
      super(t, text);
      this.usernamePanel = usernamePanel;
   }

   @Override
   public double getX() {
      return this.getParent().getX() + 230.0;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         this.setActive(false);
         this.getParent().getParent().setActive(true);
      }
   }
}
