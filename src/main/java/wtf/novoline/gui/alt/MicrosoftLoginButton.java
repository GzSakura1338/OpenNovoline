package wtf.novoline.gui.alt;

import fr.litarvan.openauth.microsoft.MicrosoftAuthenticator;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;

public class MicrosoftLoginButton extends AuthPanelButton {
   public final SetUsernamePanel setUsernamePanel;

   @Override
   public boolean isActive() {
      return true;
   }

   @Override
   public double getX() {
      return this.getParent().getX() + 230.0;
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 200.0;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         this.setActive(false);
         this.getParent().setActive(true);
         MicrosoftAuthenticator microsoftAuthenticator = new MicrosoftAuthenticator();
         microsoftAuthenticator.loginWithAsyncWebview(SetUsernamePanel.usernameFieldOf(this.setUsernamePanel).getValue()).whenComplete((microsoftAuthResult, throwable) -> {
            Minecraft.getMinecraft().session = new Session(microsoftAuthResult.getProfile().getName(), microsoftAuthResult.getProfile().getId(), microsoftAuthResult.getAccessToken(), "minecraft");
            this.getParent().setState2(true);
         });
      }
   }

   public MicrosoftLoginButton(SetUsernamePanel setUsernamePanel, AuthTypePanel t, String text) {
      super(t, text);
      this.setUsernamePanel = setUsernamePanel;
   }
}
