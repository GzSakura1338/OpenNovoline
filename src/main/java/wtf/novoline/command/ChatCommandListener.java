package wtf.novoline.command;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.server.S02PacketChat;
import wtf.novoline.event.UpdateEvent;
import wtf.novoline.event.EventTarget;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.utils.Timer;
import wtf.novoline.utils.chat.ColorCodes;
import wtf.novoline.utils.hypixel.ServerUtils;

public class ChatCommandListener {
   private Timer timer;
   private Timer timer2;
   private long longValue;
   private Minecraft minecraft;
   private boolean flag;
   private Timer timer3 = new Timer();

   public long getNumber() {
      long l = 0L;
      if (this.minecraft.getCurrentServerData() == null) {
         l = 0L;
      } else if (this.longValue > 0L) {
         l = this.longValue;
      } else if (this.minecraft.getCurrentServerData().getHelper70().getNumber() != -1L) {
         l = this.minecraft.getCurrentServerData().getHelper70().getNumber();
      }

      return l;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING) {
         if (packetEvent.getPacket() instanceof S02PacketChat && this.minecraft.getIntegratedServer() == null && ServerUtils.isOnHypixel()) {
            S02PacketChat s02PacketChat = (S02PacketChat)packetEvent.getPacket();
            String formattedText = s02PacketChat.getChatComponent().getFormattedText();
            String string = "§rUnknown command. Type \"help\" for help.§r";
            String string3 = "§rUnknown command. Type \"/help\" for help.§r";
            String string4 = "§r§cYou are not allowed to use commands as a spectator!§r";
            if ((formattedText.equals(string) || formattedText.equals(string3) || formattedText.equals(string4)) && this.flag) {
               this.longValue = this.timer2.getElapsed();
               this.flag = false;
               packetEvent.setCancelled(true);
            }
         }

         this.timer.reset();
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (this.minecraft.getIntegratedServer() == null && ServerUtils.isOnHypixel() && this.timer3.hasElapsed(3030L) && !this.timer.hasElapsed(100L)) {
         this.minecraft.getNetHandler().addToSendQueueUnregistered(new C01PacketChatMessage("/" + (String)ColorCodes.createList("", 1, 6).get(0)));
         this.flag = true;
         this.timer2.reset();
         this.timer3.reset();
      }
   }

   public ChatCommandListener(Minecraft minecraft) {
      this.timer = new Timer();
      this.timer2 = new Timer();
      this.minecraft = minecraft;
   }
}
