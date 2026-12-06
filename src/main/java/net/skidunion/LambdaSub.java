package net.skidunion;

import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Lambda;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 3,
   d1 = "\u0000\b\n\u0000\n\u0002\u0010\u0002\n\u0000\u0010\u0000\u001a\u00020\u0001H\n¢\u0006\u0002\b\u0002",
   d2 = {"<anonymous>", "", "invoke"}
)
public final class LambdaSub extends Lambda<Unit> implements Function0<Unit> {
   public static final LambdaSub LAMBDA_SUB = new LambdaSub();

   public LambdaSub() {
      super(0);
   }

   public final void run() {
   }

   public Unit invoke() {
      this.run();
      return Unit.INSTANCE;
   }
}
