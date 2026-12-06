package net.skidunion;

import kotlin.Metadata;
import kotlin.TuplesKt;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004¨\u0006\u0005",
   d2 = {"Lnet/skidunion/p;", "Lnet/skidunion/h;", "self", "", "(Z)V", "client"}
)
public final class GetConfigsPacket extends OutgoingPacket {
   public GetConfigsPacket(boolean flag) {
      super(10, TuplesKt.to("self", flag));
   }
}
