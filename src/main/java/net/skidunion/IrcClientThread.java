package net.skidunion;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u0005\u001a\u00020\u0006H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0007",
   d2 = {"Lnet/skidunion/J;", "Ljava/lang/Thread;", "a", "Lnet/skidunion/S;", "(Lnet/skidunion/S;)V", "run", "", "client"}
)
public final class IrcClientThread extends Thread {
   private final IrcClient ircClient;

   public IrcClientThread(@NotNull IrcClient ircClient) {
      super("WebSocket reconnection thread");
      Intrinsics.checkParameterIsNotNull(ircClient, "ircClient");
      this.ircClient = ircClient;
   }

   public void run() {
      this.ircClient.setConnectionState(ConnectionState.CONNECTING);
      try {
         this.ircClient.reconnectBlocking();
      } catch (InterruptedException interruptedException) {
         throw wtf.novoline.utils.Exceptions.rethrow(interruptedException);
      }
   }
}
