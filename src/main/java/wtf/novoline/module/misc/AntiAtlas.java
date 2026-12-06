package wtf.novoline.module.misc;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.server.S02PacketChat;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;

public class AntiAtlas extends Module {
   private static final Map MAP = new HashMap(13);
   private List<UUID> list = new CopyOnWriteArrayList();
   @ConfigKey("report-bot")
   private BooleanValue reportBot;
   private Timer timer = new Timer();

   public AntiAtlas(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.reportBot = BooleanValue.createBooleanValue(false);
      ModuleSettings.register(new ModuleSetting("AA_REPORT_BOT", "Report Bot", SettingType.CHECKBOX, this, this.reportBot));
   }

   @EventTarget
   public void onLoadWorld(LoadWorldEvent loadWorldEvent) {
      this.list.clear();
      this.timer.reset();
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection().equals(PacketDirection.INCOMING) && packetEvent.getPacket() instanceof S02PacketChat) {
         S02PacketChat s02PacketChat = (S02PacketChat)packetEvent.getPacket();
         if (s02PacketChat.getChatComponent().getFormattedText().startsWith("§cThere is no player named")) {
            packetEvent.setCancelled(true);
         }
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      Iterator iterator = this.minecraft.getNetHandler().getPlayerInfoMap().iterator();
      boolean flag = false;

      while (iterator.hasNext()) {
         NetworkPlayerInfo networkPlayerInfo = (NetworkPlayerInfo)iterator.next();
         UUID id = networkPlayerInfo.getGameProfile().getId();
         String name = networkPlayerInfo.getGameProfile().getName();
         if (this.timer.hasElapsed(1000L) && !this.list.contains(id) && !id.equals(this.minecraft.thePlayer.getUniqueID())) {
            String string = "/report " + name + " killaura fly speed";
            this.sendPacket(new C01PacketChatMessage(string));
            if (this.reportBot.getValue()) {
            }

            this.list.add(id);
            this.timer.reset();
         }
      }
   }
}
