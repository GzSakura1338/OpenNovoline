package net.minecraft.event;

import com.google.common.collect.Maps;
import java.util.Map;

public class ClickEvent {
   private final ClickEvent.Action action;
   private final String value;

   public ClickEvent(ClickEvent.Action action, String value) {
      this.action = action;
      this.value = value;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         ClickEvent clickEvent = (ClickEvent)object;
         if (this.action != clickEvent.action) {
            return false;
         } else {
            return this.value != null ? this.value.equals(clickEvent.value) : clickEvent.value == null;
         }
      } else {
         return false;
      }
   }

   public ClickEvent.Action getAction() {
      return this.action;
   }

   public String toString() {
      return "ClickEvent{action=" + this.action + ", value='" + this.value + '\'' + '}';
   }

   public int hashCode() {
      int n = this.action.hashCode();
      return 31 * n + (this.value != null ? this.value.hashCode() : 0);
   }

   public String getValue() {
      return this.value;
   }

   public static enum Action {
      OPEN_URL("open_url", true),
      OPEN_FILE("open_file", false),
      RUN_COMMAND("run_command", true),
      TWITCH_USER_INFO("twitch_user_info", false),
      SUGGEST_COMMAND("suggest_command", true),
      CHANGE_PAGE("change_page", true);

      private static final Map<String, ClickEvent.Action> nameMapping = Maps.<String, ClickEvent.Action>newHashMap();
      private final String canonicalName;
      private final boolean allowedInChat;

      private Action(String canonicalName, boolean allowedInChat) {
         this.canonicalName = canonicalName;
         this.allowedInChat = allowedInChat;
      }

      static {
         for (ClickEvent.Action action : values()) {
            nameMapping.put(action.getCanonicalName(), action);
         }
      }

      public boolean shouldAllowInChat() {
         return this.allowedInChat;
      }

      public static ClickEvent.Action getValueByCanonicalName(String string) {
         return (ClickEvent.Action)nameMapping.get(string);
      }

      public String getCanonicalName() {
         return this.canonicalName;
      }
   }
}
