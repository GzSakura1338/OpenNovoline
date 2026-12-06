package wtf.novoline.auth;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MicrosoftLoginWindowListener extends WindowAdapter {
   public final MicrosoftLoginWindow microsoftLoginWindow;

   public void windowClosing(WindowEvent windowEvent) {
   }

   public MicrosoftLoginWindowListener(MicrosoftLoginWindow microsoftLoginWindow) {
      this.microsoftLoginWindow = microsoftLoginWindow;
   }
}
