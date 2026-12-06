package wtf.novoline.module.misc;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.Novoline;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.task.DelayedChatTask;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.EnumChatFormatting;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.enums.RelationType;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.MultiSelectValue;
import wtf.novoline.utils.notification.NotificationType;

public class AutoHypixel extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("auto-pit-list")
   private final MultiSelectValue<String> autoPitList;
   @ConfigKey("reconnect")
   private final BooleanValue reconnect = BooleanValue.createBooleanValue(false);
   private List<Entity> list;
   @ConfigKey("delay")
   private final IntegerValue delay;
   @ConfigKey("min-bounty")
   private final IntegerValue minBounty;
   @ConfigKey("auto-play")
   private final BooleanValue autoPlay = BooleanValue.createBooleanValue(false);

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection().equals(PacketDirection.INCOMING)) {
         if (this.reconnect.getValue()) {
            this.setPacketEvent4(packetEvent);
         }

         if (this.autoPlay.getValue()) {
            this.setPacketEvent2(packetEvent);
         }

         if (this.autoPitList.contains("Quick Math")) {
            this.setPacketEvent(packetEvent);
         }
      }
   }

   private void setPacketEvent4(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof S02PacketChat) {
         S02PacketChat s02PacketChat = (S02PacketChat)packetEvent.getPacket();
         String unformattedText = s02PacketChat.getChatComponent().getUnformattedText();
         if (unformattedText.contains("Flying or related")) {
            this.sendPacketSilently(new C01PacketChatMessage("/back"));
         }
      }
   }

   public static void handleAutoHypixel(AutoHypixel autoHypixel, Packet packet) {
      autoHypixel.sendPacket(packet);
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState().equals(EventState.PRE)) {
         for (Entity entity : this.list) {
            if (!this.minecraft.theWorld.getPlayerEntities().contains(entity)) {
               this.list.remove(entity);
               this.novoline.getRelationManager().checkText3(entity.getName(), RelationType.TARGET);
            }
         }

         if (this.autoPitList.contains("Target Bounty")) {
            for (EntityPlayer entityPlayer : this.minecraft.theWorld.getPlayerEntities()) {
               if (!entityPlayer.equals(this.minecraft.thePlayer)) {
                  String unformattedText = entityPlayer.getDisplayName().getUnformattedText();
                  String string2 = entityPlayer.getName();
                  if (unformattedText.contains("§6§l")) {
                     String[] stringArray = unformattedText.split(" ");
                     if (stringArray.length > 2) {
                        int n = Integer.parseInt(stringArray[stringArray.length - 1].replace("§6§l", "").replace("g", ""));
                        if (n >= this.minBounty.getValue()
                           && !this.list.contains(entityPlayer)
                           && !this.novoline.getRelationManager().checkText2(entityPlayer.getName(), RelationType.FRIEND)) {
                           this.list.add(entityPlayer);
                           this.notify(
                              "Found a bountied player",
                              entityPlayer.getName() + " has " + EnumChatFormatting.GOLD + n + "g" + EnumChatFormatting.RESET + " on him!",
                              7000,
                              NotificationType.INFO
                           );
                        }
                     }
                  }
               }
            }

            for (Entity entity2 : this.list) {
               if (this.novoline.getRelationManager().checkText2(entity2.getName(), RelationType.FRIEND)) {
                  this.list.remove(entity2);
                  this.novoline.getRelationManager().checkText3(entity2.getName(), RelationType.TARGET);
                  break;
               }

               String string = entity2.getDisplayName().getUnformattedText();
               String name = entity2.getName();
               this.novoline.getRelationManager().checkText(entity2.getName(), RelationType.TARGET);
               if (string.contains("§6§l")) {
                  String[] stringArray2 = string.split(" ");
                  if (stringArray2.length < 3) {
                     this.list.remove(entity2);
                     this.novoline.getRelationManager().checkText3(entity2.getName(), RelationType.TARGET);
                  } else {
                     int n2 = Integer.parseInt(stringArray2[stringArray2.length - 1].replace("§6§l", "").replace("g", ""));
                     if (n2 < this.minBounty.getValue()) {
                        this.list.remove(entity2);
                        this.novoline.getRelationManager().checkText3(entity2.getName(), RelationType.TARGET);
                     }
                  }
               } else {
                  this.list.remove(entity2);
                  this.novoline.getRelationManager().checkText3(entity2.getName(), RelationType.TARGET);
               }
            }
         }
      }
   }

   private void setPacketEvent(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof S02PacketChat) {
         S02PacketChat s02PacketChat = (S02PacketChat)packetEvent.getPacket();
         String unformattedText = s02PacketChat.getChatComponent().getUnformattedText();
         if (unformattedText.split(":").length > 1) {
            return;
         }

         if (unformattedText.contains("QUICK MATHS! Solve:")) {
            String[] stringArray = unformattedText.split("Solve: ");
            ScriptEngineManager scriptEngineManager = new ScriptEngineManager();
            ScriptEngine scriptEngine = scriptEngineManager.getEngineByName("JavaScript");

            try {
               this.sendPacketSilently(new C01PacketChatMessage(scriptEngine.eval(stringArray[1].replace("x", "*")).toString()));
            } catch (ScriptException scriptException) {
               scriptException.printStackTrace();
            }
         }
      }
   }

   public AutoHypixel(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.delay = IntegerValue.createIntegerValue(3).minimum(1).maximum(10);
      this.autoPitList = MultiSelectValue.of("Quick Math").withAcceptableValues("Quick Math", "Target Bounty");
      this.minBounty = IntegerValue.createIntegerValue(500).minimum(50).maximum(5000);
      this.list = new CopyOnWriteArrayList();
      ModuleSettings.register(new ModuleSetting("AH_AUTO_PIT", "Auto Pit", SettingType.SELECTBOX, this, this.autoPitList));
      ModuleSettings.register(
         new ModuleSetting(
            "AH_BOUNTY",
            "Minimal Bounty",
            SettingType.SLIDER,
            this,
            this.minBounty,
            50.0,
            (Supplier<Boolean>)(() -> this.autoPitList.contains("Target Bounty"))
         )
      );
      ModuleSettings.register(new ModuleSetting("AH_AUTO_REC", "Reconnect", SettingType.CHECKBOX, this, this.reconnect));
      ModuleSettings.register(new ModuleSetting("AH_AUTO_AP", "Auto Play", SettingType.CHECKBOX, this, this.autoPlay));
      ModuleSettings.register(new ModuleSetting("AH_AP_DELAY", "Delay (Seconds)", SettingType.SLIDER, this, this.delay, 1.0, this.autoPlay::getValue));
   }

   @Override
   public void onDisable() {
      if (!this.list.isEmpty()) {
         this.list.clear();
      }
   }

   private void setPacketEvent2(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof S02PacketChat) {
         S02PacketChat s02PacketChat = (S02PacketChat)packetEvent.getPacket();
         String string = s02PacketChat.getChatComponent().toString().split("action=RUN_COMMAND, value='")[1];
         if (string.startsWith("/play ")) {
            String string2 = string.split("'}")[0];
            Novoline.getInstance()
               .getNotificationManager()
               .show("Sending you to the next game in ", this.delay.getValue() * 1000, NotificationType.INFO);
            Novoline.getInstance()
               .getTaskScheduler()
               .schedule(new DelayedChatTask(this, this.delay.getValue() * 1000, TaskTiming.TICK, string2));
         }
      }
   }
}
