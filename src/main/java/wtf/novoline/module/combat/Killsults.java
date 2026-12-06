package wtf.novoline.module.combat;

import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.module.ConfigKey;
import wtf.novoline.utils.Timer;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.module.ModuleSettings;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.utils.chat.ColorCodes;
import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.server.S02PacketChat;
import org.checkerframework.checker.nullness.qual.NonNull;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.module.Module;
import wtf.novoline.module.ModuleCategory;
import wtf.novoline.module.ModuleManager;
import wtf.novoline.module.setting.ModuleSetting;
import wtf.novoline.module.setting.SettingType;
import wtf.novoline.module.value.StringValue;

public class Killsults extends Module {
   private static final Map MAP = new HashMap(13);
   @ConfigKey("sult-order")
   private StringValue sultOrder = StringValue.createStringValue("Queue").computeStringValue("Queue", "Random");
   private List<String> list;
   private List<String> list2;
   private Path path = Paths.get(this.novoline.getDataDirectoryPath() + "Killsults.novo");
   private int intValue;
   private Timer timer;

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      for (String string : this.list) {
         if (this.timer.hasElapsed(this.getChatCooldown())) {
            int n = this.sultOrder.checkText2("Random") ? ThreadLocalRandom.current().nextInt(0, this.list2.size()) : this.intValue;
            String string2 = ((String)this.list2.get(n)).replace("%s", string);
            StringBuilder stringBuilder = new StringBuilder();

            for (char c : string2.toCharArray()) {
               stringBuilder.append(c);
               stringBuilder.append("܂");
            }

            this.minecraft.thePlayer.handleChatInput(stringBuilder.toString());
            this.list.remove(string);
            this.timer.reset();
            this.intValue++;
            if (this.intValue > this.list2.size() - 1) {
               this.intValue = 0;
            }
         }
      }
   }

   public Killsults(@NonNull ModuleManager moduleManager, ModuleCategory moduleCategory, String displayName) {
      super(moduleManager, moduleCategory, displayName);
      this.list = new ArrayList();
      this.timer = new Timer();
      this.intValue = 0;
      this.list2 = Lists.<String>newArrayList(
         "%s aren't u fucking tired of losing? You might as well check out novoline․lol",
         "novoline․lol! novoline․lol! novoline․lol!",
         "%s how did you click the install button with an aim that bad?",
         "%s just got enslaved by novoline․lol",
         "Uh-oh, that was kinda fast. see us @ novoline․lol",
         "oops mate I was afk sorry for killing you though",
         "%s seems like you never checked out novoline․lol, consider doing that",
         "%s got beamed by novoline․lol",
         "%s wait sorry I didn't notice you there"
      );
      ModuleSettings.register(new ModuleSetting("KS_SULT_ORDER", "Sult Order", SettingType.COMBOBOX, this, this.sultOrder));
      this.loadMessages();
   }

   private List<String> getList() {
      File file = new File(this.path.toString());
      FileReader fileReader = null;

      try {
         fileReader = new FileReader(file);
      } catch (FileNotFoundException fileNotFoundException) {
         fileNotFoundException.printStackTrace();
      }

      BufferedReader bufferedReader = new BufferedReader(fileReader);
      return (List<String>)bufferedReader.lines().collect(Collectors.toList());
   }

   private void saveMessages() {
      File file = new File(this.path.toString());
      FileWriter fileWriter = null;

      try {
         fileWriter = new FileWriter(file);
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }

      BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

      try {
         bufferedWriter.flush();

         for (String string : this.list2) {
            bufferedWriter.write(string + "\n");
         }

         bufferedWriter.close();
      } catch (IOException ioException2) {
         ioException2.printStackTrace();
      }
   }

   private boolean isKillMessage(String string, String[] stringArray) {
      return string.contains("KILL!") && stringArray.length < 3;
   }

   private void loadMessages() {
      if (!Files.exists(this.path, new LinkOption[0])) {
         try {
            Files.createFile(this.path);
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }
      } else if (this.getList().isEmpty()) {
         this.saveMessages();
      } else {
         this.list2 = this.getList();
      }
   }

   @Override
   public void onEnable() {
      this.loadMessages();
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING) {
         if (packetEvent.getPacket() instanceof S02PacketChat) {
            S02PacketChat s02PacketChat = (S02PacketChat)packetEvent.getPacket();
            String formattedText = s02PacketChat.getChatComponent().getFormattedText();
            String string = ColorCodes.createText(s02PacketChat.getChatComponent().getUnformattedText());
            String[] stringArray = string.split(" ");
            if (formattedText.contains("§")) {
               if (ServerUtils.isPlaying(HypixelGame.PIT) && this.isKillMessage(formattedText, stringArray)) {
                  this.list.add(stringArray[0]);
               } else if (ServerUtils.isPlaying(HypixelGame.SW) && this.isKilledByPlayer(formattedText, stringArray)) {
                  this.list.add(stringArray[0]);
               }
            }
         }
      } else if (packetEvent.getPacket() instanceof C01PacketChatMessage) {
         this.timer.reset();
      }
   }

   private boolean isKilledByPlayer(String string, String[] stringArray) {
      return string.contains(this.minecraft.thePlayer.getName())
         && !stringArray[0].equals(this.minecraft.thePlayer.getName())
         && (string.contains("was killed by") || string.contains("was thrown into the void by"));
   }

   @Override
   public void onDisable() {
      this.list.clear();
      this.intValue = 0;
   }

   @EventTarget
   public void onLoadWorld(LoadWorldEvent loadWorldEvent) {
      this.list.clear();
      this.intValue = 0;
   }

   private int getChatCooldown() {
      String formattedText = this.minecraft.thePlayer.getDisplayName().getFormattedText();
      return !formattedText.contains("VIP") && !formattedText.contains("MVP") ? 3050 : 1050;
   }
}
