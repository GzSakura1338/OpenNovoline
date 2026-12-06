package wtf.novoline.module.misc;

import wtf.novoline.event.PacketEvent;
import wtf.novoline.utils.chat.ClientMessage;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.command.Waypoint;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.Modules;
import wtf.novoline.module.ModuleSettings;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.visuals.Waypoints;

public class LightningTracker extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("auto-waypoint")
   public BooleanValue autoWaypoint = BooleanValue.createBooleanValue(false);

   public LightningTracker(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      ModuleSettings.register(new ModuleSetting("LT_AUTO_WP", "Auto waypoint", SettingType.CHECKBOX, this, this.autoWaypoint));
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection().equals(PacketDirection.INCOMING) && packetEvent.getPacket() instanceof S29PacketSoundEffect) {
         S29PacketSoundEffect s29PacketSoundEffect = (S29PacketSoundEffect)packetEvent.getPacket();
         if (s29PacketSoundEffect.getSoundName().equals("ambient.weather.thunder")) {
            int n = (int)s29PacketSoundEffect.getX();
            int n2 = (int)Math.max(100.0, s29PacketSoundEffect.getY());
            int n3 = (int)s29PacketSoundEffect.getZ();
            String string = this.minecraft.isSingleplayer() ? "/tp " : ".tp ";
            String string2 = n + " " + n2 + " " + n3;
            ChatComponentText chatComponentText = new ChatComponentText(string2);
            chatComponentText.setChatStyle(chatComponentText.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(string + string2))));
            chatComponentText.setChatStyle(chatComponentText.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, string + string2)));
            ChatComponentText chatComponentText2 = new ChatComponentText(
               ClientMessage.createClientMessage(this.getDisplayName(), EnumChatFormatting.LIGHT_PURPLE).computeClientMessage(" » ", EnumChatFormatting.GRAY).getFormattedText()
                  + "detected at "
            );
            chatComponentText2.appendSibling(chatComponentText);
            this.minecraft.ingameGUI.getChatGUI().printChatMessage(chatComponentText2);
            if (this.autoWaypoint.getValue()) {
               Waypoints module = Modules.WAYPOINTS.getModule();
               module.setWaypoint(new Waypoint("Lightning", n, n2, n3));
            }
         }
      }
   }
}
