package cc.novoline.misc;

import java.util.concurrent.CopyOnWriteArrayList;
import wtf.novoline.event.EventHandler;

public final class CopyOnWriteArrayListSub2 extends CopyOnWriteArrayList<EventHandler> {
   public final EventHandler eventHandler;
   private static final long serialVersionUID = 666L;

   public CopyOnWriteArrayListSub2(EventHandler eventHandler) {
      this.eventHandler = eventHandler;
      this.add(this.eventHandler);
   }
}
