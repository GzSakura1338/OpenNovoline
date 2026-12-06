package net.skidunion;

import java.util.Base64;
import java.util.Base64.Decoder;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 2,
   d1 = "\u0000\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\u001a\n\u0010\u0002\u001a\u00020\u0003*\u00020\u0003\"\u000e\u0010\u0000\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0004",
   d2 = {"a", "Ljava/util/Base64$Decoder;", "a", "", "client"}
)
public final class Base64Utils {
   private static final Decoder DECODER;

   static {
      Decoder decoder = Base64.getDecoder();
      Intrinsics.checkExpressionValueIsNotNull(decoder, "Base64.getDecoder()");
      DECODER = decoder;
   }

   @NotNull
   public static final String decodeBase64(@NotNull String string) {
      Intrinsics.checkParameterIsNotNull(string, "$this$decodeFromBase64");
      byte[] bArray = DECODER.decode(string);
      Intrinsics.checkExpressionValueIsNotNull(bArray, "decoder.decode(this)");
      byte[] bArray2 = bArray;
      boolean flag = true;
      return new String(bArray2, Charsets.UTF_8);
   }
}
