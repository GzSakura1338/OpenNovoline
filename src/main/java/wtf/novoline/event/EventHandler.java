package wtf.novoline.event;

import java.lang.reflect.Method;

public final class EventHandler {
   private final Method method;
   private final byte priority;
   private final Object listener;

   public byte getPriority() {
      return this.priority;
   }

   public Object getListener() {
      return this.listener;
   }

   public EventHandler(Object listener, Method method, byte priority) {
      this.listener = listener;
      this.method = method;
      this.priority = priority;
   }

   public Method getMethod() {
      return this.method;
   }
}
