package net.skidunion;

import java.util.concurrent.CopyOnWriteArrayList;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ\u000e\u0010\n\u001a\u00020\u00072\u0006\u0010\u000b\u001a\u00020\u0005J\u000e\u0010\f\u001a\u00020\u00072\u0006\u0010\u000b\u001a\u00020\u0005R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r",
   d2 = {
         "Lnet/skidunion/as;",
         "",
         "()V",
         "a",
         "Ljava/util/concurrent/CopyOnWriteArrayList;",
         "Lnet/skidunion/aj;",
         "a",
         "",
         "event",
         "Lnet/skidunion/au;",
         "a",
         "listener",
         "b",
         "client"
   }
)
public final class IrcEventBus {
   private final CopyOnWriteArrayList<IrcEventListener> copyOnWriteArrayList = new CopyOnWriteArrayList();

   public final void post(@NotNull IrcEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");

      for (Object object : (Iterable)this.copyOnWriteArrayList) {
         IrcEventListener hasValue2 = (IrcEventListener)object;
         hasValue2.onIrcEvent(event);
         if (event.isEnabled2()) {
            return;
         }
      }
   }

   public final void setIrcEventListener2(@NotNull IrcEventListener listener) {
      Intrinsics.checkParameterIsNotNull(listener, "listener");
      this.copyOnWriteArrayList.remove(listener);
   }

   public final void setIrcEventListener(@NotNull IrcEventListener listener) {
      Intrinsics.checkParameterIsNotNull(listener, "listener");
      this.copyOnWriteArrayList.add(listener);
   }
}
