package net.minecraft.client.gui;

import wtf.novoline.font.CustomFontRenderer;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public class GuiUtilRenderComponents {
   public static List createList(IChatComponent iChatComponent, int n, CustomFontRenderer customFontRenderer, boolean flag) {
      int n2 = 0;
      ChatComponentText chatComponentText = new ChatComponentText("");
      ArrayList arrayList = Lists.newArrayList();
      ArrayList arrayList2 = Lists.newArrayList(iChatComponent);

      for (int i = 0; i < arrayList2.size(); i++) {
         IChatComponent iChatComponent2 = (IChatComponent)arrayList2.get(i);
         String unformattedTextForChat = iChatComponent2.getUnformattedTextForChat();
         boolean flag2 = false;
         if (unformattedTextForChat.contains("\n")) {
            int n3 = unformattedTextForChat.indexOf(10);
            String string2 = unformattedTextForChat.substring(n3 + 1);
            unformattedTextForChat = unformattedTextForChat.substring(0, n3 + 1);
            ChatComponentText chatComponentText2 = new ChatComponentText(string2);
            chatComponentText2.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
            arrayList2.add(i + 1, chatComponentText2);
            flag2 = true;
         }

         String string3 = removeFormattingIfDisabled(iChatComponent2.getChatStyle().getFormattingCode() + unformattedTextForChat, flag);
         String string4 = string3.endsWith("\n") ? string3.substring(0, string3.length() - 1) : string3;
         int n4 = customFontRenderer.getStringWidth(string4);
         ChatComponentText chatComponentText3 = new ChatComponentText(string4);
         chatComponentText3.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
         if (n2 + n4 > n) {
            String string5 = customFontRenderer.trimToWidth(string3, n - n2, false);
            String string = string5.length() < string3.length() ? string3.substring(string5.length()) : null;
            if (string != null && !string.isEmpty()) {
               int n5 = string5.lastIndexOf(" ");
               if (n5 >= 0 && customFontRenderer.getStringWidth(string3.substring(0, n5)) > 0) {
                  string5 = string3.substring(0, n5);
                  string = string3.substring(n5);
               } else if (n2 > 0 && !string3.contains(" ")) {
                  string5 = "";
                  string = string3;
               }

               ChatComponentText chatComponentText4 = new ChatComponentText(string);
               chatComponentText4.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
               arrayList2.add(i + 1, chatComponentText4);
            }

            n4 = customFontRenderer.getStringWidth(string5);
            chatComponentText3 = new ChatComponentText(string5);
            chatComponentText3.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
            flag2 = true;
         }

         if (n2 + n4 <= n) {
            n2 += n4;
            chatComponentText.appendSibling(chatComponentText3);
         } else {
            flag2 = true;
         }

         if (flag2) {
            arrayList.add(chatComponentText);
            n2 = 0;
            chatComponentText = new ChatComponentText("");
         }
      }

      arrayList.add(chatComponentText);
      return arrayList;
   }

   public static String removeFormattingIfDisabled(String string, boolean flag) {
      return !flag && !Minecraft.getMinecraft().gameSettings.chatColours ? EnumChatFormatting.getTextWithoutFormattingCodes(string) : string;
   }

   public static List<IChatComponent> splitText(IChatComponent iChatComponent, int n, FontRenderer fontRenderer, boolean flag, boolean flag2) {
      int n2 = 0;
      ChatComponentText chatComponentText = new ChatComponentText("");
      ArrayList arrayList = Lists.newArrayList();
      ArrayList arrayList2 = Lists.newArrayList(iChatComponent);

      for (int i = 0; i < arrayList2.size(); i++) {
         IChatComponent iChatComponent2 = (IChatComponent)arrayList2.get(i);
         String unformattedTextForChat = iChatComponent2.getUnformattedTextForChat();
         boolean flag3 = false;
         if (unformattedTextForChat.contains("\n")) {
            int n3 = unformattedTextForChat.indexOf(10);
            String string = unformattedTextForChat.substring(n3 + 1);
            unformattedTextForChat = unformattedTextForChat.substring(0, n3 + 1);
            ChatComponentText chatComponentText2 = new ChatComponentText(string);
            chatComponentText2.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
            arrayList2.add(i + 1, chatComponentText2);
            flag3 = true;
         }

         String string3 = removeFormattingIfDisabled(iChatComponent2.getChatStyle().getFormattingCode() + unformattedTextForChat, flag2);
         String string4 = string3.endsWith("\n") ? string3.substring(0, string3.length() - 1) : string3;
         int n4 = fontRenderer.calculateNumber(string4);
         ChatComponentText chatComponentText3 = new ChatComponentText(string4);
         chatComponentText3.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
         if (n2 + n4 > n) {
            String string5 = fontRenderer.trimStringToWidth(string3, n - n2, false);
            String string6 = string5.length() < string3.length() ? string3.substring(string5.length()) : null;
            if (string6 != null && !string6.isEmpty()) {
               int n5 = string5.lastIndexOf(" ");
               if (n5 >= 0 && fontRenderer.calculateNumber(string3.substring(0, n5)) > 0) {
                  string5 = string3.substring(0, n5);
                  if (flag) {
                     n5++;
                  }

                  string6 = string3.substring(n5);
               } else if (n2 > 0 && !string3.contains(" ")) {
                  string5 = "";
                  string6 = string3;
               }

               ChatComponentText chatComponentText4 = new ChatComponentText(string6);
               chatComponentText4.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
               arrayList2.add(i + 1, chatComponentText4);
            }

            n4 = fontRenderer.calculateNumber(string5);
            chatComponentText3 = new ChatComponentText(string5);
            chatComponentText3.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
            flag3 = true;
         }

         if (n2 + n4 <= n) {
            n2 += n4;
            chatComponentText.appendSibling(chatComponentText3);
         } else {
            flag3 = true;
         }

         if (flag3) {
            arrayList.add(chatComponentText);
            n2 = 0;
            chatComponentText = new ChatComponentText("");
         }
      }

      arrayList.add(chatComponentText);
      return arrayList;
   }
}
