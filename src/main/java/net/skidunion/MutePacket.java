package net.skidunion;

import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\b¨\u0006\t",
   d2 = {"Lnet/skidunion/n;", "Lnet/skidunion/h;", "target", "", "durationMins", "", "unmute", "", "(Ljava/lang/String;IZ)V", "client"}
)
public final class MutePacket extends OutgoingPacket {
   public MutePacket(@NotNull String target, int n, boolean flag) {
      super(12, new Pair[]{TuplesKt.to("username", target), TuplesKt.to("duration", n), TuplesKt.to("unmute", flag)});
      Intrinsics.checkParameterIsNotNull(target, "target");
   }
}
