package net.skidunion;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import kotlin.Metadata;
import kotlin.TypeCastException;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0002J\u000e\u0010\u000b\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\bJ\u000e\u0010\f\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\bJ\u0014\u0010\r\u001a\u00020\n*\u00020\u00042\u0006\u0010\t\u001a\u00020\bH\u0002R\u0016\u0010\u0003\u001a\n \u0005*\u0004\u0018\u00010\u00040\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0006\u001a\n \u0005*\u0004\u0018\u00010\u00040\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e",
   d2 = {"Lnet/skidunion/U;", "", "()V", "c", "Ljava/security/MessageDigest;", "kotlin.jvm.PlatformType", "a", "a", "", "input", "", "a", "a", "a", "client"}
)
public final class HashUtils {
   public static final HashUtils INSTANCE;
   private static final MessageDigest SHA256 = HashUtils.newDigest("SHA-256");
   private static final MessageDigest MD5 = HashUtils.newDigest("MD5");

   static MessageDigest newDigest(String string) {
      try {
         return MessageDigest.getInstance(string);
      } catch (java.security.NoSuchAlgorithmException noSuchAlgorithmException) {
         throw wtf.novoline.utils.Exceptions.rethrow(noSuchAlgorithmException);
      }
   }
   private static boolean flag;

   public static void handleState(boolean flag2) {
      flag = flag2;
   }

   static {
      HashUtils helper6 = new HashUtils();
      handleState(false);
      INSTANCE = helper6;
   }

   private HashUtils() {
   }

   private final String toHex(byte[] bArray) {
      StringBuffer stringBuffer = new StringBuffer();
      int n = 0;
      int n2 = bArray.length;

      for (boolean flag = true; n < n2; n++) {
         String string = Integer.toHexString(255 & bArray[n]);
         if (string.length() == 1) {
            stringBuffer.append('0');
         }

         stringBuffer.append(string);
      }

      String string2 = stringBuffer.toString();
      Intrinsics.checkExpressionValueIsNotNull(string2, "hexString.toString()");
      String string3 = string2;
      if (string3 == null) {
         throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
      } else {
         string2 = string3.toLowerCase();
         Intrinsics.checkExpressionValueIsNotNull(string2, "(this as java.lang.String).toLowerCase()");
         return string2;
      }
   }

   private final byte[] digest(@NotNull MessageDigest messageDigest, String string) {
      Charset charset = StandardCharsets.UTF_8;
      Intrinsics.checkExpressionValueIsNotNull(StandardCharsets.UTF_8, "StandardCharsets.UTF_8");
      Charset charset2 = charset;
      if (string == null) {
         throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
      } else {
         byte[] bArray = string.getBytes(charset2);
         Intrinsics.checkExpressionValueIsNotNull(bArray, "(this as java.lang.String).getBytes(charset)");
         byte[] bArray2 = bArray;
         bArray = messageDigest.digest(bArray2);
         Intrinsics.checkExpressionValueIsNotNull(bArray, "digest(input.toByteArray(StandardCharsets.UTF_8))");
         return bArray;
      }
   }

   @NotNull
   public final String sha256Hex(@NotNull String input) {
      Intrinsics.checkParameterIsNotNull(input, "input");
      boolean flag = true;
      MessageDigest messageDigest = SHA256;
      Intrinsics.checkExpressionValueIsNotNull(SHA256, "sha256");
      return this.toHex(this.digest(messageDigest, input));
   }

   @NotNull
   public final String md5Hex(@NotNull String input) {
      Intrinsics.checkParameterIsNotNull(input, "input");
      MessageDigest messageDigest = MD5;
      Intrinsics.checkExpressionValueIsNotNull(MD5, "md5");
      return this.toHex(this.digest(messageDigest, input));
   }
}
