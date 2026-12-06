package wtf.novoline.gui.alt;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;

public class CrackedLoginButton extends AuthPanelButton {
   public final UsernamePanel usernamePanel;

   @Override
   public double getX() {
      return this.getParent().getX() + 230.0;
   }

   public CrackedLoginButton(UsernamePanel usernamePanel, AuthTypePanel t, String text) {
      super(t, text);
      this.usernamePanel = usernamePanel;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (this.checkNumber(n, n2) && n3 == 0) {
         this.setActive(false);
         this.getParent().getParent().setActive(true);
         String string = this.usernamePanel.getUsernameField2().getValue();
         String string2 = string.substring(0, Math.min(16, string.length()));
         Minecraft.getMinecraft().session = new Session(string2, UUID.randomUUID().toString(), "pidor", "minecraft");
         Novoline.getInstance().getNotificationManager().show("Cracked Login", "Now using username " + string2, NotificationType.INFO);
      }
   }

   @Override
   public boolean isActive() {
      return true;
   }

   @Override
   public double getY() {
      return this.getParent().getY() + 200.0;
   }
}
