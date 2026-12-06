package wtf.novoline.command;

import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.utils.Timer;
import wtf.novoline.Novoline;
import wtf.novoline.event.EventState;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.task.OrbSoundTask;
import wtf.novoline.event.EventBus;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.command.CommandException;
import net.minecraft.entity.Entity;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.EnumChatFormatting;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.enums.RelationType;
import wtf.novoline.utils.notification.NotificationType;

public class FbCommand extends Command {
   private Timer timer = new Timer();
   private int intValue;
   private Minecraft minecraft = Minecraft.getMinecraft();
   private boolean flag;
   private int intValue2;

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE && this.timer.hasElapsed(1000L)) {
         this.timer.reset();
         this.minecraft.getNetHandler().addToSendQueueUnregistered(new C01PacketChatMessage("/play pit"));
         this.isEnabled();
      }
   }

   private boolean isEnabled() {
      for (NetworkPlayerInfo networkPlayerInfo : this.minecraft.ingameGUI.getTabList().getList()) {
         if (networkPlayerInfo != null) {
            String string = ScorePlayerTeam.formatPlayerName(networkPlayerInfo.getPlayerTeam(), networkPlayerInfo.getGameProfile().getName());
            String[] stringArray = string.split(" ");
            String string2 = stringArray[stringArray.length - 1];
            if (string2.endsWith("g") && string2.contains("§")) {
               String string3 = string2.replace("g", "");
               long l = string3.chars().filter(n -> n == 167).count();
               string3 = string3.substring((int)(l * 2L));
               int n2 = Integer.parseInt(string3);
               if (n2 >= this.intValue && n2 <= this.intValue2) {
                  if (!this.checkNetworkPlayerInfo2(networkPlayerInfo) || this.checkNetworkPlayerInfo(networkPlayerInfo)) {
                     this.notify(
                        "Found a bountied player!",
                        "Found " + EnumChatFormatting.GOLD + n2 + "g" + EnumChatFormatting.RESET + " on " + networkPlayerInfo.getGameProfile().getName() + "!",
                        5000,
                        NotificationType.INFO
                     );
                     this.novoline.getRelationManager().checkText(networkPlayerInfo.getGameProfile().getName(), RelationType.TARGET);
                     this.notifyInfo("Added " + networkPlayerInfo.getGameProfile().getName() + " to targets!");

                     for (int i = 0; i < 20; i++) {
                        this.novoline.getTaskScheduler().schedule(new OrbSoundTask(this, 100 * i, TaskTiming.TICK));
                     }

                     EventBus.unregister(this);
                  }

                  return true;
               }
            }
         }
      }

      return false;
   }

   private boolean checkNetworkPlayerInfo(NetworkPlayerInfo networkPlayerInfo) {
      Iterator iterator = this.minecraft.theWorld.getLoadedEntityList().iterator();
      boolean flag = false;

      while (iterator.hasNext()) {
         Entity entity = (Entity)iterator.next();
         if (entity.getUUID() == networkPlayerInfo.getGameProfile().getId()) {
            return Math.abs(this.minecraft.thePlayer.posY - entity.posY) > 5.0;
         }
      }

      return false;
   }

   public FbCommand(@NotNull Novoline novoline, String text3, String text2, List<String> list) {
      super(novoline, text3, text2, list);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) throws CommandException, IOException {
      if (stringArray.length == 0) {
         this.printDetail("Find Bounty", ".fb <amountMin>-<amountMax>");
      } else if (stringArray.length != 1) {
         this.printDetail("Find Bounty", ".fb <amountMin>-<amountMax>");
      } else if (stringArray[0].equalsIgnoreCase("stop")) {
         EventBus.unregister(this);
      } else {
         String[] stringArray2 = stringArray[0].split("-");
         this.intValue = Integer.parseInt(stringArray2[0]);
         this.intValue2 = Integer.parseInt(stringArray2[1]);
         if (this.intValue > this.intValue2) {
            this.printDetail("Find Bounty", "The minimum amount is greater than the maximum amount!");
         } else {
            this.notifyInfo("Trying to find the bounty.");
            this.timer.reset();
            if (!this.isEnabled()) {
               this.notifyInfo("Swapping servers...");
               EventBus.register(this);
            }
         }
      }
   }

   private boolean checkNetworkPlayerInfo2(NetworkPlayerInfo networkPlayerInfo) {
      Iterator iterator = this.minecraft.theWorld.getLoadedEntityList().iterator();
      boolean flag = true;

      while (iterator.hasNext()) {
         Entity entity = (Entity)iterator.next();
         if (entity.getUUID() == networkPlayerInfo.getGameProfile().getId()) {
            return true;
         }
      }

      return false;
   }
}
