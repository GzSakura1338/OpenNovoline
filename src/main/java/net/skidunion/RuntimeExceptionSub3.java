package net.skidunion;

import kotlin.Metadata;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002¨\u0006\u0003",
   d2 = {"Lnet/skidunion/aV;", "Ljava/lang/RuntimeException;", "()V", "client"}
)
public final class RuntimeExceptionSub3 extends RuntimeException {
   public static final RuntimeExceptionSub3 RUNTIME_EXCEPTION_SUB3;

   private RuntimeExceptionSub3() {
   }

   static {
      RuntimeExceptionSub3 runtimeExceptionSub3 = new RuntimeExceptionSub3();
      RUNTIME_EXCEPTION_SUB3 = runtimeExceptionSub3;
   }
}
