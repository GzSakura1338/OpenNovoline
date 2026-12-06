package wtf.novoline.gui.test;

import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;
import wtf.novoline.font.SfBold16;
import wtf.novoline.gui.component.RoundedGroupWithTitle;
import wtf.novoline.gui.component.TextButton;
import wtf.novoline.gui.component.TextLabel;

public class TestLabelScreen extends TestScreen {
   @Override
   public void run2() {
      this.setDrawable(
         new TextButton(
            new TextLabel("Test label", -16711936, SfBold16.FONT),
            10,
            10,
            integer -> Novoline.getInstance().getNotificationManager().show("Clicked " + integer, NotificationType.SUCCESS)
         )
      );
      this.setDrawable(new RoundedGroupWithTitle(new TextLabel("", -16711936, SfBold16.FONT), 8, 10, 40, 400, 200));
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      super.drawScreen(n, n2, f);
   }
}
