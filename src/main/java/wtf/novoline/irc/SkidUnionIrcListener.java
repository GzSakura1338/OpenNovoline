package wtf.novoline.irc;

import net.minecraft.client.Minecraft;
import net.skidunion.PrivateMessageEvent;
import org.jetbrains.annotations.NotNull;
import wtf.novoline.utils.notification.NotificationType;
import wtf.novoline.Novoline;
import wtf.novoline.utils.chat.IrcChatMessage;
import wtf.novoline.utils.chat.IrcMessage;
import wtf.novoline.utils.chat.IrcUserMessage;

public class SkidUnionIrcListener extends net.skidunion.IrcEventAdapter {
   private String text;

   @Override
   public void setDisconnectEvent(@NotNull net.skidunion.DisconnectEvent disconnectEvent) {
      if (disconnectEvent.getNumber() == 4004 && Minecraft.getMinecraft().thePlayer != null) {
         Novoline.getInstance()
            .getNotificationManager()
            .show("Could not connect to IRC", "The authorization token was invalid, please restart the client", 2000, NotificationType.ERROR);
      }
   }

   @Override
   public void setPrivateMessageEvent(@NotNull PrivateMessageEvent privateMessageEvent) {
      if (Minecraft.getMinecraft().thePlayer != null) {
         this.text = privateMessageEvent.getChatEntity().getFrom2().getUsername();
         Minecraft.getMinecraft()
            .thePlayer
            .printChatMessage(IrcUserMessage.createIrcUserMessage(privateMessageEvent.getChatEntity().getFrom2(), privateMessageEvent.getChatEntity().getMessage()));
      }
   }

   public String getText() {
      return this.text;
   }

   @Override
   public void setServerMessageEvent(@NotNull net.skidunion.ServerMessageEvent serverMessageEvent) {
      if (Minecraft.getMinecraft().thePlayer != null && !serverMessageEvent.isEnabled()) {
         Minecraft.getMinecraft().thePlayer.printChatMessage(IrcMessage.createIrcMessage(serverMessageEvent.getText()));
      }
   }

   @Override
   public void setChatEvent(@NotNull net.skidunion.ChatEvent chatEvent) {
      if (Minecraft.getMinecraft().thePlayer != null) {
         Minecraft.getMinecraft().thePlayer.printChatMessage(IrcChatMessage.createIrcChatMessage(chatEvent.getChatEntity()));
      }
   }

   @Override
   public void setLoggedInEvent(@NotNull net.skidunion.LoggedInEvent loggedInEvent) {
   }

   @Override
   public void setOpcode11Event(@NotNull net.skidunion.Opcode11Event opcode11Event) {
      System.out.println("Kicked by an administrator.");
      System.exit(0);
   }

   public void setText(String string) {
      this.text = string;
   }
}
