package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.stream.IStream;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

public class GuiTwitchUserMode extends GuiScreen {
   private static final EnumChatFormatting enumChatFormatting = EnumChatFormatting.DARK_GREEN;
   private static final EnumChatFormatting enumChatFormatting2 = EnumChatFormatting.RED;
   private static final EnumChatFormatting enumChatFormatting3 = EnumChatFormatting.DARK_PURPLE;
   private final ChatUserInfo chatUserInfo;
   private final List<IChatComponent> list = Lists.<IChatComponent>newArrayList();
   private int intValue;
   private final IStream iStream;
   private final IChatComponent iChatComponent;

   public static List<IChatComponent> createList(Set<ChatUserMode> set, Set<ChatUserSubscription> set2, IStream iStream) {
      String string = iStream == null ? null : iStream.getString();
      boolean flag = iStream != null && iStream.isActive10();
      ArrayList arrayList = Lists.newArrayList();

      for (ChatUserMode chatUserMode : set) {
         IChatComponent iChatComponent = createIChatComponent2(chatUserMode, string, flag);
         if (iChatComponent != null) {
            ChatComponentText chatComponentText = new ChatComponentText("- ");
            chatComponentText.appendSibling(iChatComponent);
            arrayList.add(chatComponentText);
         }
      }

      for (ChatUserSubscription chatUserSubscription : set2) {
         IChatComponent iChatComponent3 = createIChatComponent(chatUserSubscription, string, flag);
         if (iChatComponent3 != null) {
            ChatComponentText chatComponentText2 = new ChatComponentText("- ");
            chatComponentText2.appendSibling(iChatComponent3);
            arrayList.add(chatComponentText2);
         }
      }

      return arrayList;
   }

   @Override
   public void initGui() {
      int n = this.width / 3;
      int n2 = n - 130;
      this.buttonList.add(new GuiButton(1, n * 0 + n2 / 2, this.height - 70, 130, 20, I18n.format("stream.userinfo.timeout")));
      this.buttonList.add(new GuiButton(0, n * 1 + n2 / 2, this.height - 70, 130, 20, I18n.format("stream.userinfo.ban")));
      this.buttonList.add(new GuiButton(2, n * 2 + n2 / 2, this.height - 70, 130, 20, I18n.format("stream.userinfo.mod")));
      this.buttonList.add(new GuiButton(5, n * 0 + n2 / 2, this.height - 45, 130, 20, I18n.format("gui.cancel")));
      this.buttonList.add(new GuiButton(3, n * 1 + n2 / 2, this.height - 45, 130, 20, I18n.format("stream.userinfo.unban")));
      this.buttonList.add(new GuiButton(4, n * 2 + n2 / 2, this.height - 45, 130, 20, I18n.format("stream.userinfo.unmod")));
      int n3 = 0;

      for (IChatComponent iChatComponent : this.list) {
         n3 = Math.max(n3, this.fontRendererObj.calculateNumber(iChatComponent.getFormattedText()));
      }

      this.intValue = this.width / 2 - n3 / 2;
   }

   public static IChatComponent createIChatComponent2(ChatUserMode chatUserMode, String string, boolean flag) {
      ChatComponentTranslation chatComponentTranslation = null;
      if (chatUserMode == ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR) {
         chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.administrator");
         chatComponentTranslation.getChatStyle().setColor(enumChatFormatting3);
      } else if (chatUserMode == ChatUserMode.TTV_CHAT_USERMODE_BANNED) {
         if (string == null) {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.banned");
         } else if (flag) {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.banned.self");
         } else {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.banned.other", string);
         }

         chatComponentTranslation.getChatStyle().setColor(enumChatFormatting2);
      } else if (chatUserMode == ChatUserMode.TTV_CHAT_USERMODE_BROADCASTER) {
         if (string == null) {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.broadcaster");
         } else if (flag) {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.broadcaster.self");
         } else {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.broadcaster.other");
         }

         chatComponentTranslation.getChatStyle().setColor(enumChatFormatting);
      } else if (chatUserMode == ChatUserMode.TTV_CHAT_USERMODE_MODERATOR) {
         if (string == null) {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.moderator");
         } else if (flag) {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.moderator.self");
         } else {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.moderator.other", string);
         }

         chatComponentTranslation.getChatStyle().setColor(enumChatFormatting);
      } else if (chatUserMode == ChatUserMode.TTV_CHAT_USERMODE_STAFF) {
         chatComponentTranslation = new ChatComponentTranslation("stream.user.mode.staff");
         chatComponentTranslation.getChatStyle().setColor(enumChatFormatting3);
      }

      return chatComponentTranslation;
   }

   public static IChatComponent createIChatComponent(ChatUserSubscription chatUserSubscription, String string, boolean flag) {
      ChatComponentTranslation chatComponentTranslation = null;
      if (chatUserSubscription == ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER) {
         if (string == null) {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.subscription.subscriber");
         } else if (flag) {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.subscription.subscriber.self");
         } else {
            chatComponentTranslation = new ChatComponentTranslation("stream.user.subscription.subscriber.other", string);
         }

         chatComponentTranslation.getChatStyle().setColor(enumChatFormatting);
      } else if (chatUserSubscription == ChatUserSubscription.TTV_CHAT_USERSUB_TURBO) {
         chatComponentTranslation = new ChatComponentTranslation("stream.user.subscription.turbo");
         chatComponentTranslation.getChatStyle().setColor(enumChatFormatting3);
      }

      return chatComponentTranslation;
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.iChatComponent.getUnformattedText(), this.width / 2, 70, 16777215);
      int n3 = 80;

      for (IChatComponent iChatComponent : this.list) {
         this.drawString(this.fontRendererObj, iChatComponent.getFormattedText(), this.intValue, n3, 16777215);
         n3 += this.fontRendererObj.getHeight();
      }

      super.drawScreen(n, n2, f);
   }

   @Override
   public void actionPerformed(GuiButton guiButton) throws IOException {
      if (guiButton.enabled) {
         if (guiButton.id == 0) {
            this.iStream.handleString2("/ban " + this.chatUserInfo.displayName);
         } else if (guiButton.id == 3) {
            this.iStream.handleString2("/unban " + this.chatUserInfo.displayName);
         } else if (guiButton.id == 2) {
            this.iStream.handleString2("/mod " + this.chatUserInfo.displayName);
         } else if (guiButton.id == 4) {
            this.iStream.handleString2("/unmod " + this.chatUserInfo.displayName);
         } else if (guiButton.id == 1) {
            this.iStream.handleString2("/timeout " + this.chatUserInfo.displayName);
         }

         this.mc.displayGuiScreen(null);
      }
   }

   public GuiTwitchUserMode(IStream iStream, ChatUserInfo chatUserInfo) {
      this.iStream = iStream;
      this.chatUserInfo = chatUserInfo;
      this.iChatComponent = new ChatComponentText(chatUserInfo.displayName);
      this.list.addAll(createList(chatUserInfo.modes, chatUserInfo.subscriptions, iStream));
   }
}
