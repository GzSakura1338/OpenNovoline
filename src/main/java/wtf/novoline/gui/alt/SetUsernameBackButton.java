package wtf.novoline.gui.alt;

public class SetUsernameBackButton extends AuthPanelButton {
   public final SetUsernamePanel setUsernamePanel;

   @Override
   public double getX() {
      return this.getParent().getX() + 230.0;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         this.setActive(false);
         this.getParent().setActive(true);
      }
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 225.0;
   }

   @Override
   public boolean isActive() {
      return true;
   }

   public SetUsernameBackButton(SetUsernamePanel setUsernamePanel, AuthTypePanel t, String text) {
      super(t, text);
      this.setUsernamePanel = setUsernamePanel;
   }
}
