package net.skidunion;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.Charset;
import java.security.Key;
import java.security.SecureRandom;
import java.security.spec.AlgorithmParameterSpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.Base64.Encoder;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import kotlin.Metadata;
import kotlin.TypeCastException;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000F\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0003H\u0016J\u0010\u0010\u0015\u001a\u00020\u00032\u0006\u0010\u0014\u001a\u00020\u0003H\u0016J\u0010\u0010\u0016\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0003H\u0016J\u0010\u0010\u0017\u001a\u00020\u00032\u0006\u0010\u0014\u001a\u00020\u0003H\u0016J\f\u0010\u0018\u001a\u00020\u0013*\u00020\u0019H\u0002R\u0016\u0010\u0005\u001a\n \u0007*\u0004\u0018\u00010\u00060\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\n \u0007*\u0004\u0018\u00010\t0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001a",
   d2 = {
         "Lnet/skidunion/P;",
         "Lnet/skidunion/av;",
         "password",
         "",
         "(Ljava/lang/String;)V",
         "e",
         "Ljavax/crypto/Cipher;",
         "kotlin.jvm.PlatformType",
         "d",
         "Ljava/util/Base64$Encoder;",
         "f",
         "Lcom/google/gson/Gson;",
         "a",
         "Ljavax/crypto/Mac;",
         "c",
         "Ljavax/crypto/spec/SecretKeySpec;",
         "b",
         "Ljava/security/SecureRandom;",
         "c",
         "",
         "data",
         "d",
         "a",
         "b",
         "a",
         "Lcom/google/gson/JsonElement;",
         "client"
   }
)
public final class AesHmacCipher implements StringCipher {
   private final Mac mac;
   private final SecureRandom secureRandom;
   private final Gson gson;
   private final Cipher cipher;
   private final Encoder encoder;
   private final SecretKeySpec secretKeySpec;

   @NotNull
   @Override
   public byte[] encryptToBytes(@NotNull String string) throws RuntimeExceptionSub4 {
      Intrinsics.checkParameterIsNotNull(string, "data");
      String string2 = this.encrypt(string);
      Charset charset = Charsets.UTF_8;
      if (string2 == null) {
         throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
      } else {
         byte[] bArray = string2.getBytes(charset);
         Intrinsics.checkExpressionValueIsNotNull(bArray, "(this as java.lang.String).getBytes(charset)");
         return bArray;
      }
   }

   public AesHmacCipher(@NotNull String password) {
      super();
      RsaCipher.createHelper56Array();
      Intrinsics.checkParameterIsNotNull(password, "password");
      this.secureRandom = new SecureRandom();
      try {
         this.cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
         Mac mac = Mac.getInstance("HmacSHA256");
         Intrinsics.checkExpressionValueIsNotNull(mac, "Mac.getInstance(\"HmacSHA256\")");
         this.mac = mac;
      } catch (java.security.GeneralSecurityException generalSecurityException) {
         throw wtf.novoline.utils.Exceptions.rethrow(generalSecurityException);
      }
      String string = HashUtils.INSTANCE.md5Hex(password);
      int n = 0;
      int n2 = 16;
      if (string == null) {
         throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
      } else {
         String string2 = string.substring(n, n2);
         Intrinsics.checkExpressionValueIsNotNull(string2, "(this as java.lang.Strin…ing(startIndex, endIndex)");
         String string3 = string2;
         Charset charset = Charsets.UTF_8;
         if (string3 == null) {
            throw new TypeCastException("null cannot be cast to non-null type java.lang.String");
         } else {
            byte[] bArray = string3.getBytes(charset);
            Intrinsics.checkExpressionValueIsNotNull(bArray, "(this as java.lang.String).getBytes(charset)");
            byte[] bArray2 = bArray;
            String string4 = "AES";
            this.secretKeySpec = new SecretKeySpec(bArray2, string4);
            this.gson = new Gson();
            this.encoder = Base64.getEncoder();
         }
      }
   }

   @NotNull
   @Override
   public String encrypt(@NotNull String data) {
      Intrinsics.checkParameterIsNotNull(data, "data");
      JsonObject jsonObject = new JsonObject();
      RsaCipher.createHelper56Array();
      Cipher cipher2 = this.cipher;
      Intrinsics.checkExpressionValueIsNotNull(this.cipher, "cipher");
      byte[] bArray = new byte[cipher2.getBlockSize()];
      this.secureRandom.nextBytes(bArray);
      byte[] bArray2 = bArray;

      try {
         this.cipher.init(1, (Key)this.secretKeySpec, (AlgorithmParameterSpec)(new IvParameterSpec(bArray2)));
         this.mac.init((Key)this.secretKeySpec);
      } catch (Exception exception) {
         throw (new RuntimeExceptionSub4("Failed instancing the ciphers", (Throwable)exception));
      }

      Cipher cipher = this.cipher;
      Charset charset = Charsets.UTF_8;
      byte[] bArray3 = data.getBytes(charset);
      Intrinsics.checkExpressionValueIsNotNull(bArray3, "(this as java.lang.String).getBytes(charset)");
      byte[] bArray4 = bArray3;
      byte[] bArray5;
      try {
         bArray5 = cipher.doFinal(bArray4);
      } catch (java.security.GeneralSecurityException generalSecurityException) {
         throw wtf.novoline.utils.Exceptions.rethrow(generalSecurityException);
      }
      byte[] bArray6 = this.mac.doFinal(bArray5);
      jsonObject.addProperty("iv", this.encoder.encodeToString(bArray));
      jsonObject.addProperty("hmac", this.encoder.encodeToString(bArray6));
      jsonObject.addProperty("ciphertext", this.encoder.encodeToString(bArray5));
      String string = this.gson.toJson(jsonObject);
      Intrinsics.checkExpressionValueIsNotNull(string, "gson.toJson(json)");
      return string;
   }

   private final byte[] computeNumberArray(@NotNull JsonElement jsonElement) {
      byte[] bArray = Base64.getDecoder().decode(jsonElement.getAsString());
      Intrinsics.checkExpressionValueIsNotNull(bArray, "Base64.getDecoder().decode(this.asString)");
      return bArray;
   }

   @NotNull
   @Override
   public byte[] decryptToBytes(@NotNull String string) throws RuntimeExceptionSub4 {
      RsaCipher.createHelper56Array();
      Intrinsics.checkParameterIsNotNull(string, "data");
      JsonElement jsonElement = new JsonParser().parse(string);
      Intrinsics.checkExpressionValueIsNotNull(jsonElement, "JsonParser().parse(data)");
      JsonObject asJsonObject = jsonElement.getAsJsonObject();
      JsonElement jsonElement2 = asJsonObject.get("ciphertext");
      Intrinsics.checkExpressionValueIsNotNull(jsonElement2, "json.get(\"ciphertext\")");
      byte[] bArray = this.computeNumberArray(jsonElement2);
      jsonElement = asJsonObject.get("iv");
      Intrinsics.checkExpressionValueIsNotNull(jsonElement, "json.get(\"iv\")");
      byte[] bArray2 = this.computeNumberArray(jsonElement);
      jsonElement = asJsonObject.get("hmac");
      Intrinsics.checkExpressionValueIsNotNull(jsonElement, "json.get(\"hmac\")");
      byte[] bArray3 = this.computeNumberArray(jsonElement);

      try {
         this.mac.init((Key)this.secretKeySpec);
         if (Arrays.equals(bArray3, this.mac.doFinal(bArray))) {
            this.cipher.init(2, (Key)this.secretKeySpec, (AlgorithmParameterSpec)(new IvParameterSpec(bArray2)));
            byte[] bArray4 = this.cipher.doFinal(bArray);
            Intrinsics.checkExpressionValueIsNotNull(bArray4, "cipher.doFinal(ciphertext)");
            return bArray4;
         } else {
            throw (new RuntimeExceptionSub4("HMAC doesn't match"));
         }
      } catch (RuntimeExceptionSub4 runtimeExceptionSub4) {
         throw runtimeExceptionSub4;
      } catch (Exception exception) {
         throw (new RuntimeExceptionSub4("Failed decrypting", (Throwable)exception));
      }
   }

   @NotNull
   @Override
   public String decrypt(@NotNull String data) {
      Intrinsics.checkParameterIsNotNull(data, "data");
      byte[] bArray = this.decryptToBytes(data);
      return new String(bArray, Charsets.UTF_8);
   }
}
