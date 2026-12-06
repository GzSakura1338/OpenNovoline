package net.skidunion;

import kotlin.Metadata;
import org.jetbrains.annotations.Nullable;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0003\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u001b\b\u0016\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006B\u0011\b\u0016\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\u0002\u0010\u0007¨\u0006\b",
   d2 = {
         "Lnet/skidunion/aw;",
         "Ljava/lang/RuntimeException;",
         "message",
         "",
         "cause",
         "",
         "(Ljava/lang/String;Ljava/lang/Throwable;)V",
         "(Ljava/lang/String;)V",
         "client"
   }
)
public final class RuntimeExceptionSub4 extends RuntimeException {
   public RuntimeExceptionSub4(@Nullable String arg0) {
      super(arg0);
   }

   public RuntimeExceptionSub4(@Nullable String arg0, @Nullable Throwable arg1) {
      super(arg0, arg1);
   }
}
