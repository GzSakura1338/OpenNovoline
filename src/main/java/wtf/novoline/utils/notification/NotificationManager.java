package wtf.novoline.utils.notification;

import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import wtf.novoline.module.visuals.HUD;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.chat.ColorCodes;

public class NotificationManager {
   private List<Notification> notifications;
   private Minecraft minecraft = Minecraft.getMinecraft();
   public static final int CONSTANT_2000 = 2000;

   private void add(Notification notification) {
      Notification notification2 = new Notification(notification, this);
      boolean flag = false;
      this.notifications.add(notification2);
      ScaledResolution scaledResolution = new ScaledResolution(this.minecraft);
      HUD module = Modules.HUD.getModule();
      Notification notification3 = (Notification)this.notifications.get(this.notifications.indexOf(notification2));
      if (module.getNotificationStyle().checkText2("Old")) {
         notification3.doubleValue2 = scaledResolution.getNumber2() - 48 * (this.notifications.indexOf(notification2) + 1);
         notification3.doubleValue8 = scaledResolution.getNumber();
      } else if (module.getNotificationStyle().checkText2("Basic")) {
         notification3.doubleValue2 = scaledResolution.getNumber2() - 42 * (this.notifications.indexOf(notification2) + 1);
         notification3.doubleValue8 = scaledResolution.getNumber() - 12;
      } else {
         notification3.doubleValue2 = 15 * (this.notifications.indexOf(notification2) + 1);
         notification3.doubleValue8 = scaledResolution.getNumber() / 2;
      }
   }

   public NotificationManager() {
      this.notifications = new CopyOnWriteArrayList();
   }

   public void show(@NotNull String string, @NotNull String string2, @Nullable NotificationType notificationType) {
      this.show(string, string2, 2000, notificationType);
   }

   public Color getColor(NotificationType notificationType) {
      switch (notificationType) {
         case WARNING:
            return new Color(255, 182, 0);
         case SUCCESS:
            return new Color(85, 255, 53);
         case ERROR:
            return new Color(255, 72, 72);
         default:
            return new Color(0, 120, 200);
      }
   }

   public List<Notification> getNotifications() {
      return this.notifications;
   }

   public void show(@NotNull String string, @Nullable NotificationType notificationType) {
      this.show(ColorCodes.createText3(notificationType.name().toLowerCase()), string, 2000, notificationType);
   }

   public void show(@NotNull String string, int n, @Nullable NotificationType notificationType) {
      this.show(ColorCodes.createText3(notificationType.name().toLowerCase()), string, n, notificationType);
   }

   public void show(@NotNull String string, @NotNull String string2, int n, @Nullable NotificationType notificationType) {
      Notification notification = new Notification(notificationType != null ? notificationType : NotificationType.SUCCESS, string, string2, n);

      for (Notification notification2 : this.getNotifications()) {
         if (notification.getMessage().equals(notification2.getMessage()) && notification.getTitle().equals(notification2.getTitle())) {
            return;
         }
      }

      this.add(notification);
   }
}
