package wtf.novoline.command;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.event.PacketEvent;
import wtf.novoline.event.MotionUpdateEvent;
import wtf.novoline.utils.chat.DetailLine;
import wtf.novoline.event.EventTarget;
import wtf.novoline.utils.Timer;
import wtf.novoline.Novoline;
import wtf.novoline.event.LoadWorldEvent;
import wtf.novoline.event.PacketDirection;
import wtf.novoline.event.EventState;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.event.EventBus;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.MathHelper;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.event.PlayerMoveEvent;
import wtf.novoline.utils.notification.NotificationType;

public class TeleportCommand extends Command {
   private String text;
   private double doubleValue;
   private Timer timer;
   private double doubleValue2;
   private int intValue;
   private double doubleValue3;
   private TeleportStage teleportStage = TeleportStage.WAIT;

   public TeleportCommand(@NotNull Novoline novoline, String text3, String text2, String string) {
      super(novoline, text3, text2, string);
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacketDirection() == PacketDirection.INCOMING) {
         if (packetEvent.getPacket() instanceof S02PacketChat) {
            S02PacketChat s02PacketChat = (S02PacketChat)packetEvent.getPacket();
            String formattedText = s02PacketChat.getChatComponent().getFormattedText();
            switch (formattedText) {
               case "§cWoah there, slow down!§r":
                  this.setPacket(new C01PacketChatMessage("§"));
                  break;
               case "§cA kick occurred in your connection, so you were put in the UHC Champions lobby!§r":
                  packetEvent.setCancelled(true);
                  break;
               case "§rIllegal characters in chat§r":
                  packetEvent.setCancelled(true);
            }
         } else if (packetEvent.getPacket() instanceof S08PacketPlayerPosLook && ServerUtils.isPlaying(HypixelGame.UHC) && this.teleportStage == TeleportStage.TP) {
            S08PacketPlayerPosLook s08PacketPlayerPosLook = (S08PacketPlayerPosLook)packetEvent.getPacket();
            if (MathHelper.floor_double(s08PacketPlayerPosLook.getX()) == MathHelper.floor_double(this.doubleValue2)
               && MathHelper.floor_double(s08PacketPlayerPosLook.getZ()) == MathHelper.floor_double(this.doubleValue3)) {
               this.setPacket(
                  new C03PacketPlayer.C06PacketPlayerPosLook(this.doubleValue2, this.doubleValue, this.doubleValue3, s08PacketPlayerPosLook.getYaw(), s08PacketPlayerPosLook.getYaw(), false)
               );
            } else {
               this.setPacket(new C03PacketPlayer.C06PacketPlayerPosLook(s08PacketPlayerPosLook.getX(), s08PacketPlayerPosLook.getY(), s08PacketPlayerPosLook.getZ(), s08PacketPlayerPosLook.getYaw(), s08PacketPlayerPosLook.getYaw(), false));
            }

            packetEvent.setCancelled(true);
            this.intValue++;
         }
      }
   }

   @EventTarget
   public void onLoadWorld(LoadWorldEvent loadWorldEvent) {
   }

   @EventTarget
   public void onMotionUpdate(MotionUpdateEvent motionUpdateEvent) {
      if (motionUpdateEvent.getEventState() == EventState.PRE) {
         EntityPlayerSP entityPlayerSP = this.lazy.get().thePlayer;
         if (this.teleportStage == TeleportStage.WAIT) {
            entityPlayerSP.handleChatInput("/hub");
            this.teleportStage = TeleportStage.RECONNECT;
         } else if (this.teleportStage == TeleportStage.RECONNECT && entityPlayerSP.ticksExisted == 1) {
            entityPlayerSP.handleChatInput("/rejoin");
            this.teleportStage = TeleportStage.TP;
            this.timer.reset();
         } else if (this.teleportStage == TeleportStage.TP && ServerUtils.isPlaying(HypixelGame.UHC)) {
            if (this.intValue != 0) {
               this.timer.reset();
            }

            if (this.timer.hasElapsed(800L)) {
               this.lazy.get().renderGlobal.loadRenderers();
               EventBus.unregister(this);
            } else {
               WorldClient worldClient = this.lazy.get().theWorld;
               if (this.text != null && worldClient.computeEntityPlayer(this.text) != null) {
                  EntityPlayer entityPlayer = worldClient.computeEntityPlayer(this.text);
                  this.doubleValue2 = entityPlayer.posX;
                  this.doubleValue3 = entityPlayer.posZ;
               }

               if (entityPlayerSP.ticksExisted == 1) {
                  this.setPacket(
                     new C03PacketPlayer.C06PacketPlayerPosLook(
                        this.doubleValue2, this.doubleValue, this.doubleValue3, entityPlayerSP.rotationYaw, entityPlayerSP.rotationPitch, false
                     )
                  );
                  this.setPacket(new C03PacketPlayer(false));
               }

               motionUpdateEvent.setCancelled(true);
            }

            if (this.lazy.get().gameSettings.keyBindUseItem.isKeyDown()) {
               EventBus.unregister(this);
            }
         }

         entityPlayerSP.cameraPitch = 0.0F;
         entityPlayerSP.cameraYaw = 0.0F;
         this.intValue = 0;
      }
   }

   @EventTarget
   public void onPlayerMove(PlayerMoveEvent playerMoveEvent) {
      playerMoveEvent.setMoveSpeed(0.0);
      playerMoveEvent.setSpeed(0.0);
   }

   @Override
   public void execute(char c, long l, String[] stringArray) {
      if (stringArray.length < 1 || stringArray.length > 3) {
         this.printUsage("Teleport help:", ".tp", DetailLine.createDetailLine("<x y z>, <x z>, <player name>", "Hypixel UHC Teleport"));
      } else if (ServerUtils.isOnHypixel() && ServerUtils.isPlaying(HypixelGame.UHC)) {
         this.text = null;
         switch (stringArray.length) {
            case 1:
               EntityPlayer entityPlayer = this.lazy.get().theWorld.computeEntityPlayer(stringArray[0]);
               if (entityPlayer == null || entityPlayer == this.lazy.get().thePlayer) {
                  this.novoline.getNotificationManager().show("UHC Teleport", "Player " + stringArray[0] + " not found!", 2500, NotificationType.ERROR);
                  return;
               }

               this.text = entityPlayer.getName();
               this.doubleValue2 = entityPlayer.posX;
               this.doubleValue3 = entityPlayer.posZ;
               this.doubleValue = 100.0;
               break;
            case 2:
               this.doubleValue2 = stringArray[0].equals("~") ? this.lazy.get().thePlayer.posX : Double.parseDouble(stringArray[0]);
               this.doubleValue = 100.0;
               this.doubleValue3 = stringArray[1].equals("~") ? this.lazy.get().thePlayer.posZ : Double.parseDouble(stringArray[1]);
               break;
            case 3:
               this.doubleValue2 = stringArray[0].equals("~") ? this.lazy.get().thePlayer.posX : Double.parseDouble(stringArray[0]);
               this.doubleValue = stringArray[1].equals("~") ? this.lazy.get().thePlayer.posY : Double.parseDouble(stringArray[1]);
               this.doubleValue3 = stringArray[2].equals("~") ? this.lazy.get().thePlayer.posZ : Double.parseDouble(stringArray[2]);
         }

         this.novoline
            .getNotificationManager()
            .show(
               "UHC Teleport",
               String.format("Try To Teleport to %.0f,%.0f,%.0f", this.doubleValue2, this.doubleValue, this.doubleValue3),
               6500,
               NotificationType.INFO
            );
         EventBus.register(this);
         this.timer = new Timer();
         this.teleportStage = TeleportStage.WAIT;
      } else {
         this.novoline.getNotificationManager().show("UHC Teleport", "You have to be in Hypixel UHC", 3500, NotificationType.ERROR);
      }
   }
}
