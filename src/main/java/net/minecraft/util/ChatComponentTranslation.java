package net.minecraft.util;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.IllegalFormatException;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatComponentTranslation extends ChatComponentStyle {
   public static final Pattern stringVariablePattern = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");
   private final String key;
   private final Object syncLock = new Object();
   private long lastTranslationUpdateTimeInMilliseconds = -1L;
   private final Object[] formatArgs;
   public List<IChatComponent> children = Lists.<IChatComponent>newArrayList();

   public ChatComponentTranslation(String key, Object... objectArray) {
      this.key = key;
      this.formatArgs = objectArray;

      for (Object object : objectArray) {
         if (object instanceof IChatComponent) {
            ((IChatComponent)object).getChatStyle().setParentStyle(this.getChatStyle());
         }
      }
   }

   public String getKey() {
      return this.key;
   }

   public void initializeFromFormat(String string) {
      Matcher matcher = stringVariablePattern.matcher(string);
      int n = 0;
      int n2 = 0;

      try {
         while (matcher.find(n2)) {
            int n3 = matcher.start();
            int n4 = matcher.end();
            if (n3 > n2) {
               ChatComponentText chatComponentText = new ChatComponentText(String.format(string.substring(n2, n3)));
               chatComponentText.getChatStyle().setParentStyle(this.getChatStyle());
               this.children.add(chatComponentText);
            }

            String string2 = matcher.group(2);
            String string3 = string.substring(n3, n4);
            if ("%".equals(string2) && "%%".equals(string3)) {
               ChatComponentText chatComponentText2 = new ChatComponentText("%");
               chatComponentText2.getChatStyle().setParentStyle(this.getChatStyle());
               this.children.add(chatComponentText2);
            } else {
               if (!"s".equals(string2)) {
                  throw new ChatComponentTranslationFormatException(this, "Unsupported format: '" + string3 + "'");
               }

               String string4 = matcher.group(1);
               int n5 = string4 != null ? Integer.parseInt(string4) - 1 : n++;
               if (n5 < this.formatArgs.length) {
                  this.children.add(this.getFormatArgumentAsComponent(n5));
               }
            }

            n2 = n4;
         }

         if (n2 < string.length()) {
            ChatComponentText chatComponentText3 = new ChatComponentText(String.format(string.substring(n2)));
            chatComponentText3.getChatStyle().setParentStyle(this.getChatStyle());
            this.children.add(chatComponentText3);
         }
      } catch (IllegalFormatException illegalFormatException) {
         throw new ChatComponentTranslationFormatException(this, illegalFormatException);
      }
   }

   public synchronized void ensureInitialized() {
      synchronized (this.syncLock) {
         long lastTranslationUpdateTimeInMilliseconds = StatCollector.getLastTranslationUpdateTimeInMilliseconds();
         if (lastTranslationUpdateTimeInMilliseconds == this.lastTranslationUpdateTimeInMilliseconds) {
            return;
         }

         this.lastTranslationUpdateTimeInMilliseconds = lastTranslationUpdateTimeInMilliseconds;
         this.children.clear();
      }

      try {
         this.initializeFromFormat(StatCollector.translateToLocal(this.key));
      } catch (ChatComponentTranslationFormatException chatComponentTranslationFormatException) {
         this.children.clear();

         try {
            this.initializeFromFormat(StatCollector.translateToFallback(this.key));
         } catch (ChatComponentTranslationFormatException chatComponentTranslationFormatException2) {
            throw chatComponentTranslationFormatException;
         }
      }
   }

   @Override
   public int hashCode() {
      int n = super.hashCode();
      n = 31 * n + this.key.hashCode();
      return 31 * n + Arrays.hashCode(this.formatArgs);
   }

   @Override
   public Iterator<IChatComponent> iterator() {
      this.ensureInitialized();
      return Iterators.concat(ChatComponentStyle.createDeepCopyIterator(this.children), ChatComponentStyle.createDeepCopyIterator(this.siblings));
   }

   public ChatComponentTranslation createCopy() {
      Object[] objectArray = new Object[this.formatArgs.length];

      for (int i = 0; i < this.formatArgs.length; i++) {
         if (this.formatArgs[i] instanceof IChatComponent) {
            objectArray[i] = ((IChatComponent)this.formatArgs[i]).createCopy();
         } else {
            objectArray[i] = this.formatArgs[i];
         }
      }

      ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(this.key, objectArray);
      chatComponentTranslation.setChatStyle(this.getChatStyle().createShallowCopy());

      for (IChatComponent iChatComponent : this.getSiblings()) {
         chatComponentTranslation.appendSibling(iChatComponent.createCopy());
      }

      return chatComponentTranslation;
   }

   @Override
   public String getUnformattedTextForChat() {
      this.ensureInitialized();
      StringBuilder stringBuilder = new StringBuilder();

      for (IChatComponent iChatComponent : this.children) {
         stringBuilder.append(iChatComponent.getUnformattedTextForChat());
      }

      return stringBuilder.toString();
   }

   @Override
   public IChatComponent setChatStyle(ChatStyle chatStyle) {
      super.setChatStyle(chatStyle);

      for (Object object : this.formatArgs) {
         if (object instanceof IChatComponent) {
            ((IChatComponent)object).getChatStyle().setParentStyle(this.getChatStyle());
         }
      }

      if (this.lastTranslationUpdateTimeInMilliseconds > -1L) {
         for (IChatComponent iChatComponent : this.children) {
            iChatComponent.getChatStyle().setParentStyle(chatStyle);
         }
      }

      return this;
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof ChatComponentTranslation)) {
         return false;
      } else {
         ChatComponentTranslation chatComponentTranslation = (ChatComponentTranslation)object;
         return Arrays.equals(this.formatArgs, chatComponentTranslation.formatArgs) && this.key.equals(chatComponentTranslation.key) && super.equals(object);
      }
   }

   @Override
   public String toString() {
      return "TranslatableComponent{key='"
         + this.key
         + '\''
         + ", args="
         + Arrays.toString(this.formatArgs)
         + ", siblings="
         + this.siblings
         + ", style="
         + this.getChatStyle()
         + '}';
   }

   private IChatComponent getFormatArgumentAsComponent(int n) {
      if (n >= this.formatArgs.length) {
         throw new ChatComponentTranslationFormatException(this, n);
      } else {
         Object object = this.formatArgs[n];
         Object object2;
         if (object instanceof IChatComponent) {
            object2 = (IChatComponent)object;
         } else {
            object2 = new ChatComponentText(object == null ? "null" : object.toString());
            ((IChatComponent)object2).getChatStyle().setParentStyle(this.getChatStyle());
         }

         return (IChatComponent)object2;
      }
   }

   public Object[] getFormatArgs() {
      return this.formatArgs;
   }
}
