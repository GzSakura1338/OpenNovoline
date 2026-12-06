package net.skidunion;

import java.util.Map.Entry;
import java.util.function.Predicate;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 3,
   d1 = "\u0000\u0016\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010'\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\u0010\u0000\u001a\u00020\u00012\u0012\u0010\u0002\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00050\u0003H\n¢\u0006\u0002\b\u0006",
   d2 = {"<anonymous>", "", "entry", "", "", "Lnet/skidunion/aF;", "test"}
)
public final class PredicateImpl<T> implements Predicate<Entry<String, UserEntity>> {
   public final String text;

   public final boolean test(@NotNull Entry<String, UserEntity> entry) {
      Intrinsics.checkParameterIsNotNull(entry, "entry");
      return Intrinsics.areEqual(this.text, (String)entry.getKey());
   }

   public PredicateImpl(String text) {
      this.text = text;
   }
}
