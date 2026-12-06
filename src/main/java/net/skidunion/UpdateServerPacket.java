package net.skidunion;

import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004¨\u0006\u0005",
   d2 = {"Lnet/skidunion/k;", "Lnet/skidunion/h;", "serverEntity", "Lnet/skidunion/e;", "(Lnet/skidunion/e;)V", "client"}
)
public final class UpdateServerPacket extends OutgoingPacket {
   public UpdateServerPacket(@NotNull MinecraftServerEntity serverEntity) {
      super(2, TuplesKt.to("data", serverEntity));
      Intrinsics.checkParameterIsNotNull(serverEntity, "serverEntity");
   }
}
