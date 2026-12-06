package net.minecraft.util;

import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.command.EntityNotFoundException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerSelector;
import net.minecraft.entity.Entity;

public class ChatComponentProcessor {
   public static IChatComponent processComponent(ICommandSender iCommandSender, IChatComponent iChatComponent, Entity entity) throws CommandException {
      Object object;
      if (iChatComponent instanceof ChatComponentScore) {
         ChatComponentScore chatComponentScore = (ChatComponentScore)iChatComponent;
         String name = chatComponentScore.getName();
         if (PlayerSelector.hasArguments(name)) {
            List list = PlayerSelector.matchEntities(iCommandSender, name, Entity.class);
            if (list.size() != 1) {
               throw new EntityNotFoundException();
            }

            name = ((Entity)list.get(0)).getName();
         }

         object = entity != null && name.equals("*")
            ? new ChatComponentScore(entity.getName(), chatComponentScore.getObjective())
            : new ChatComponentScore(name, chatComponentScore.getObjective());
         ((ChatComponentScore)object).setValue(chatComponentScore.getUnformattedTextForChat());
      } else if (iChatComponent instanceof ChatComponentSelector) {
         String selector = ((ChatComponentSelector)iChatComponent).getSelector();
         object = PlayerSelector.matchEntitiesToChatComponent(iCommandSender, selector);
         if (object == null) {
            object = new ChatComponentText("");
         }
      } else if (iChatComponent instanceof ChatComponentText) {
         object = new ChatComponentText(((ChatComponentText)iChatComponent).getText2());
      } else {
         if (!(iChatComponent instanceof ChatComponentTranslation)) {
            return iChatComponent;
         }

         Object[] formatArgs = ((ChatComponentTranslation)iChatComponent).getFormatArgs();

         for (int i = 0; i < formatArgs.length; i++) {
            Object object2 = formatArgs[i];
            if (object2 instanceof IChatComponent) {
               formatArgs[i] = processComponent(iCommandSender, (IChatComponent)object2, entity);
            }
         }

         object = new ChatComponentTranslation(((ChatComponentTranslation)iChatComponent).getKey(), formatArgs);
      }

      ChatStyle chatStyle = iChatComponent.getChatStyle();
      if (chatStyle != null) {
         ((IChatComponent)object).setChatStyle(chatStyle.createShallowCopy());
      }

      for (IChatComponent iChatComponent2 : iChatComponent.getSiblings()) {
         ((IChatComponent)object).appendSibling(processComponent(iCommandSender, iChatComponent2, entity));
      }

      return (IChatComponent)object;
   }
}
