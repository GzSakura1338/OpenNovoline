package wtf.novoline.command;

import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.Novoline;
import wtf.novoline.module.Modules;
import java.io.IOException;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.visuals.Waypoints;
import wtf.novoline.utils.notification.NotificationType;

public final class WaypointsCommand extends Command {
   public WaypointsCommand(@NonNull Novoline novoline, String text3, String text2, List<String> list) {
      super(novoline, text3, text2, list);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) {
      Waypoints module = Modules.WAYPOINTS.getModule();
      if (stringArray.length == 0) {
         this.run2();
      } else {
         String string = stringArray[0];
         String string2 = string.toLowerCase();
         switch (string2) {
            case "add":
               if (stringArray.length != 5) {
                  this.run2();
                  return;
               }

               module.setWaypoint(Waypoint.createWaypoint(stringArray[4], Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2]), Integer.parseInt(stringArray[3])));

               try {
                  module.getConfigFile().save();
                  this.notifyInfo("Waypoint " + stringArray[4] + " was added successfully!", 5000);
               } catch (IOException ioException) {
                  this.notifyError("Can't save to file");
                  module.getLogger().warn("An error occurred while saving waypoints list", ioException);
               }
               break;
            case "remove":
            case "delete":
            case "del":
               if (stringArray.length != 2) {
                  this.run2();
                  return;
               }

               if (module.checkText(stringArray[1])) {
                  this.notifyInfo("Removed " + stringArray[1] + " waypoint!", 5000);

                  try {
                     module.getConfigFile().save();
                  } catch (IOException ioException2) {
                     Novoline.getInstance().getNotificationManager().show("Can't save to file", NotificationType.ERROR);
                     module.getLogger().warn("An error occurred while saving waypoints list", ioException2);
                  }
               } else {
                  this.notifyError("Waypoint doesn't exist!", 5000);
               }
               break;
            case "clear":
               if (stringArray.length != 1) {
                  this.run2();
                  return;
               }

               if (!module.getList2().isEmpty()) {
                  module.getList2().clear();
               }
               break;
            case "list":
               if (stringArray.length != 1) {
                  this.run2();
                  return;
               }

               this.printChat("Waypoints:");

               for (Waypoint waypoint : module.getList2()) {
                  this.printChat(
                     " - name: §3"
                        + waypoint.getName()
                        + "§r, coordinates: §8X:§r "
                        + waypoint.getX()
                        + " §8Y:§r "
                        + waypoint.getY()
                        + " §8Z:§r "
                        + waypoint.getZ()
                  );
               }
         }
      }
   }

   private void run2() {
      this.printUsage(
         "Waypoints help:",
         ".waypoint",
         DetailLine.createDetailLine("add (x) (y) (z) (name)", "add waypoint"),
         DetailLine.createDetailLine("remove (name)", "removes waypoint"),
         DetailLine.createDetailLine("clear", "remove all waypoints"),
         DetailLine.createDetailLine("list", "show waypoints list")
      );
   }
}
