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
   d1 = "\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005¨\u0006\u0006",
   d2 = {"Lnet/skidunion/s;", "Lnet/skidunion/h;", "name", "", "data", "(Ljava/lang/String;Ljava/lang/String;)V", "client"}
)
public final class UploadConfigPacket extends OutgoingPacket {
   public UploadConfigPacket(@NotNull String name, @NotNull String data) {
      super(4, new Pair[]{TuplesKt.to("name", name), TuplesKt.to("data", data)});
      Intrinsics.checkParameterIsNotNull(name, "name");
      Intrinsics.checkParameterIsNotNull(data, "data");
   }
}
