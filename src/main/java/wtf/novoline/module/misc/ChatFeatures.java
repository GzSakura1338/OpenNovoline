package wtf.novoline.module.misc;

import wtf.novoline.utils.ChatChannel;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.server.S45PacketTitle;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.BooleanValue;
import wtf.novoline.module.value.IntegerValue;
import wtf.novoline.module.value.StringValue;

public final class ChatFeatures extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("mode")
   private final StringValue mode;
   private Timer timer = new Timer();
   @ConfigKey("filter-bypass")
   private final BooleanValue filterBypass;
   private Timer timer2 = new Timer();
   @ConfigKey("auto-gg-message")
   private StringValue autoGgMessage;
   @ConfigKey("delay")
   private final IntegerValue delay;
   @ConfigKey("text")
   private final StringValue text;
   @ConfigKey("auto-gg")
   private BooleanValue autoGg;
   @ConfigKey("spammer")
   private final BooleanValue spammer;

   private void setPacketEvent2(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof S45PacketTitle) {
         S45PacketTitle s45PacketTitle = (S45PacketTitle)packetEvent.getPacket();
         if (s45PacketTitle.getMessage().getUnformattedText().equals("§6§lVICTORY!") && this.timer2.hasElapsed(this.getNumber())) {
            if (this.autoGgMessage.getValue().startsWith("/")) {
               this.sendPacketSilently(new C01PacketChatMessage(this.autoGgMessage.getValue()));
            } else {
               String string = "";
               if (ServerUtils.isOnHypixel() && !ServerUtils.isChatChannel(ChatChannel.ALL)) {
                  string = "/achat ";
               }

               string = string + this.autoGgMessage.getValue();
               if (string.toLowerCase().startsWith("gg")) {
                  this.sendPacketSilently(new C01PacketChatMessage(string));
               } else {
                  this.sendPacket(new C01PacketChatMessage(string));
               }
            }
         }
      }
   }

   public ChatFeatures(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String name, String displayName) {
      super(moduleManager, moduleCategory, name, displayName);
      this.filterBypass = BooleanValue.createBooleanValue(false);
      this.spammer = BooleanValue.createBooleanValue(false);
      this.mode = StringValue.createStringValue("Cyrillic").computeStringValue("Cyrillic", "Dots");
      this.text = StringValue.createStringValue("Buy novoline");
      this.delay = IntegerValue.createIntegerValue(3000).minimum(100).maximum(15000);
      this.autoGg = BooleanValue.createBooleanValue(true);
      this.autoGgMessage = StringValue.createStringValue("GG");
      ModuleSettings.register(new ModuleSetting("CF_FILTER_BYPASS", "Filter Bypass", SettingType.CHECKBOX, this, this.filterBypass));
      ModuleSettings.register(
         new ModuleSetting("CF_FILTER_BYPASS_MODE", "Bypass Mode", SettingType.COMBOBOX, this, this.mode, this.filterBypass::getValue)
      );
      ModuleSettings.register(new ModuleSetting("CF_SPAMMER", "Spammer", SettingType.CHECKBOX, this, this.spammer));
      ModuleSettings.register(new ModuleSetting("CF_SPAMMER_TEXT", "Text", SettingType.TEXTBOX, this, "Spam text", this.text, this.spammer::getValue));
      ModuleSettings.register(new ModuleSetting("CF_SPAMMER_DELAY", "Delay", SettingType.SLIDER, this, this.delay, 100.0, "ms", this.spammer::getValue));
      ModuleSettings.register(new ModuleSetting("CF_AUTO_GG", "AutoGG", SettingType.CHECKBOX, this, this.autoGg));
      ModuleSettings.register(
         new ModuleSetting("CF_AUTO_GG_MESSAGE", "Message", SettingType.TEXTBOX, this, "Message Text", this.autoGgMessage, this.autoGg::getValue)
      );
   }

   private int getNumber() {
      String formattedText = this.minecraft.thePlayer.getDisplayName().getFormattedText();
      boolean flag = false;
      return !formattedText.contains("VIP") && !formattedText.contains("MVP") ? 3050 : 1050;
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState().equals(EventState.PRE) && this.spammer.getValue() && this.timer.hasElapsed(this.delay.getValue().intValue())) {
         if (!this.text.getValue().startsWith("/") && !this.text.getValue().startsWith(".")) {
            this.sendPacket(new C01PacketChatMessage((ServerUtils.isOnHypixel() && !this.minecraft.isSingleplayer() ? "/achat " : "") + this.text.getValue()));
         } else {
            this.sendPacketSilently(new C01PacketChatMessage(this.text.getValue()));
         }

         this.timer.reset();
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection().equals(PacketDirection.OUTGOING)) {
         if (packetEvent.getPacket() instanceof C01PacketChatMessage) {
            if (this.filterBypass.getValue()) {
               C01PacketChatMessage c01PacketChatMessage = (C01PacketChatMessage)packetEvent.getPacket();
               String message = c01PacketChatMessage.getMessage();
               if (!message.startsWith("/") && !message.startsWith(".")) {
                  StringBuilder stringBuilder = new StringBuilder();
                  if (this.mode.checkText2("Cyrillic")) {
                     message = message.replace("e", "е");
                     message = message.replace("a", "а");
                     message = message.replace("y", "у");
                     message = message.replace("o", "о");
                     message = message.replace("c", "с");
                     message = message.replace("B", "В");
                     message = message.replace("E", "Е");
                     message = message.replace("A", "А");
                     message = message.replace("Y", "У");
                     message = message.replace("O", "О");
                     message = message.replace("C", "С");
                     message = message.replace("k", "К");
                     message = message.replace("K", "К");
                     c01PacketChatMessage.setMessage(message);
                  } else {
                     for (char c : message.toCharArray()) {
                        stringBuilder.append(c).append("·");
                     }

                     c01PacketChatMessage.setMessage(stringBuilder.toString());
                  }
               }
            }

            this.timer2.reset();
         }
      } else if (this.autoGg.getValue()) {
         this.setPacketEvent2(packetEvent);
      }
   }
}
