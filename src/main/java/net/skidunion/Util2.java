package net.skidunion;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 3)
public final class Util2 {
   public static void handleIrcEventListener(IrcEventListener hasValue2, @NotNull IrcEvent event) {
      Intrinsics.checkParameterIsNotNull(event, "event");
   }
}
