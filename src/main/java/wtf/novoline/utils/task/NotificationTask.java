package wtf.novoline.utils.task;

import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;
import wtf.novoline.auth.MicrosoftLogin;
import wtf.novoline.utils.ScheduledTask;
import wtf.novoline.utils.TaskTiming;

public class NotificationTask extends ScheduledTask {
   public final NotificationType notificationType;
   public final String text;
   public final String text2;
   public final MicrosoftLogin microsoftLogin;

   public NotificationTask(MicrosoftLogin microsoftLogin, int delay, TaskTiming timing, String text2, String text, NotificationType notificationType) {
      super(delay, timing);
      this.microsoftLogin = microsoftLogin;
      this.text2 = text2;
      this.text = text;
      this.notificationType = notificationType;
   }

   @Override
   public void execute() {
      Novoline.getInstance().getNotificationManager().show(this.text2, this.text, this.notificationType);
   }

   @Override
   public void tick() {
   }
}
