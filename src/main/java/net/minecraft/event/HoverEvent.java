package net.minecraft.event;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.util.IChatComponent;

public class HoverEvent {
   private final IChatComponent value;
   private final HoverEvent.Action action;

   public HoverEvent(HoverEvent.Action action, IChatComponent value) {
      this.action = action;
      this.value = value;
   }

   public String toString() {
      return "HoverEvent{action=" + this.action + ", value='" + this.value + '\'' + '}';
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         HoverEvent hoverEvent = (HoverEvent)object;
         if (this.action != hoverEvent.action) {
            return false;
         } else {
            return this.value != null ? this.value.equals(hoverEvent.value) : hoverEvent.value == null;
         }
      } else {
         return false;
      }
   }

   public int hashCode() {
      int n = this.action.hashCode();
      return 31 * n + (this.value != null ? this.value.hashCode() : 0);
   }

   public IChatComponent getValue() {
      return this.value;
   }

   public HoverEvent.Action getAction() {
      return this.action;
   }

   public static enum Action {
      SHOW_TEXT("show_text", true),
      SHOW_ACHIEVEMENT("show_achievement", true),
      SHOW_ITEM("show_item", true),
      SHOW_ENTITY("show_entity", true);

      private static final Map<String, HoverEvent.Action> nameMapping = Maps.<String, HoverEvent.Action>newHashMap();
      private final String canonicalName;
      private final boolean allowedInChat;

      public boolean shouldAllowInChat() {
         return this.allowedInChat;
      }

      static {
         for (HoverEvent.Action action : values()) {
            nameMapping.put(action.getCanonicalName(), action);
         }
      }

      public String getCanonicalName() {
         return this.canonicalName;
      }

      private Action(String canonicalName, boolean allowedInChat) {
         this.canonicalName = canonicalName;
         this.allowedInChat = allowedInChat;
      }

      public static HoverEvent.Action getValueByCanonicalName(String string) {
         return (HoverEvent.Action)nameMapping.get(string);
      }
   }
}
