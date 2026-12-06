package net.skidunion;

import cc.novoline.misc.Helper56;
import java.nio.charset.Charset;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import javax.crypto.Cipher;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0007\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\u0018\u0000 %2\u00020\u0001:\u0001%B\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u000f\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005B\u000f\b\u0016\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\u000e\u0010 \u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001dJ\u0010\u0010!\u001a\u00020\u001f2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\u0010\u0010\"\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\u0010\u0010#\u001a\u00020\u001f2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\b\u0010$\u001a\u00020\u0013H\u0002R\u0016\u0010\t\u001a\n \u000b*\u0004\u0018\u00010\n0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0018\u0010\f\u001a\n \u000b*\u0004\u0018\u00010\r0\rX\u0082\u0004¢\u0006\u0004\n\u0002\b\u000eR\u0018\u0010\u000f\u001a\n \u000b*\u0004\u0018\u00010\u00100\u0010X\u0082\u0004¢\u0006\u0004\n\u0002\b\u0011R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082D¢\u0006\u0002\n\u0000R\u001c\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\u0017\"\u0004\b\u0018\u0010\bR\u001c\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\u001a\"\u0004\b\u001b\u0010\u0005¨\u0006&",
   d2 = {
         "Lnet/skidunion/aQ;",
         "Lnet/skidunion/av;",
         "()V",
         "l",
         "Ljava/security/PublicKey;",
         "(Ljava/security/PublicKey;)V",
         "b",
         "Ljava/security/PrivateKey;",
         "(Ljava/security/PrivateKey;)V",
         "a",
         "Ljavax/crypto/Cipher;",
         "kotlin.jvm.PlatformType",
         "h",
         "Ljava/util/Base64$Decoder;",
         "j",
         "g",
         "Ljava/util/Base64$Encoder;",
         "d",
         "c",
         "Ljava/security/KeyPair;",
         "k",
         "",
         "a",
         "()Ljava/security/PrivateKey;",
         "a",
         "b",
         "()Ljava/security/PublicKey;",
         "a",
         "c",
         "",
         "data",
         "",
         "a",
         "d",
         "a",
         "b",
         "g",
         "i",
         "client"
   }
)
public final class RsaCipher implements StringCipher {
   public static final RsaCipherCompanion rsaCipherCompanion = new RsaCipherCompanion(null);
   private static final Decoder DECODER = Base64.getDecoder();
   private static final Encoder ENCODER = Base64.getEncoder();
   private static final KeyFactory KEY_FACTORY = RsaCipher.newKeyFactory();
   private final Decoder decoder;
   @Nullable
   private PublicKey publicKey;
   @Nullable
   private PrivateKey privateKey;
   private final int intValue;
   private static Helper56[] helper56Array;
   private final Cipher cipher;
   private KeyPair keyPair;
   private final Encoder encoder;

   private final KeyPair getKeyPair() {
      try {
         KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
         keyPairGenerator.initialize(this.intValue);
         KeyPair keyPair = keyPairGenerator.generateKeyPair();
         Intrinsics.checkExpressionValueIsNotNull(keyPair, "KeyPairGenerator.getInst…Size) }.generateKeyPair()");
         return keyPair;
      } catch (Exception exception) {
         throw (new RuntimeExceptionSub4("Failed generating a key pair for RSA", (Throwable)exception));
      }
   }

   public static Helper56[] createHelper56Array() {
      return helper56Array;
   }

   public final void setPublicKey(@Nullable PublicKey publicKey) {
      this.publicKey = publicKey;
   }

   public static final KeyFactory createKeyFactory() {
      return KEY_FACTORY;
   }

   @NotNull
   @Override
   public String decrypt(@NotNull String string) throws RuntimeExceptionSub4 {
      Intrinsics.checkParameterIsNotNull(string, "data");
      byte[] bArray = this.decryptToBytes(string);
      return new String(bArray, Charsets.UTF_8);
   }

   private static KeyFactory newKeyFactory() {
      try {
         return KeyFactory.getInstance("RSA");
      } catch (java.security.GeneralSecurityException generalSecurityException) {
         throw wtf.novoline.utils.Exceptions.rethrow(generalSecurityException);
      }
   }

   private static Cipher newCipher() {
      try {
         return Cipher.getInstance("RSA/ECB/PKCS1Padding");
      } catch (java.security.GeneralSecurityException generalSecurityException) {
         throw wtf.novoline.utils.Exceptions.rethrow(generalSecurityException);
      }
   }

   public RsaCipher() {
      createHelper56Array();
      this.intValue = 2048;
      this.cipher = RsaCipher.newCipher();
      this.decoder = Base64.getDecoder();
      this.encoder = Base64.getEncoder();
      this.keyPair = this.getKeyPair();
      if (this.keyPair == null) {
         Intrinsics.throwUninitializedPropertyAccessException("keyPair");
      }

      this.publicKey = this.keyPair.getPublic();
      if (this.keyPair == null) {
         Intrinsics.throwUninitializedPropertyAccessException("keyPair");
      }

      this.privateKey = this.keyPair.getPrivate();
   }

   public final void setPrivateKey(@Nullable PrivateKey privateKey) {
      this.privateKey = privateKey;
   }

   public static final Decoder createDecoder() {
      return DECODER;
   }

   public RsaCipher(@NotNull PrivateKey privateKey) {
      super();
      Intrinsics.checkParameterIsNotNull(privateKey, "privateKey");
      this.intValue = 2048;
      this.cipher = RsaCipher.newCipher();
      this.decoder = Base64.getDecoder();
      this.encoder = Base64.getEncoder();
      this.privateKey = privateKey;
   }

   @NotNull
   @Override
   public String encrypt(@NotNull String string) throws RuntimeExceptionSub4 {
      Intrinsics.checkParameterIsNotNull(string, "data");
      String string2 = this.encoder.encodeToString(this.encryptToBytes(string));
      Intrinsics.checkExpressionValueIsNotNull(string2, "encoder.encodeToString(encrypt(data))");
      return string2;
   }

   @NotNull
   public final byte[] computeNumberArray(@NotNull byte[] bArray) throws RuntimeExceptionSub4 {
      createHelper56Array();
      Intrinsics.checkParameterIsNotNull(bArray, "data");
      if (this.privateKey != null) {
         try {
            this.cipher.init(2, (Key)this.privateKey);
            byte[] bArray2 = this.cipher.doFinal(bArray);
            Intrinsics.checkExpressionValueIsNotNull(bArray2, "cipher.doFinal(data)");
            return bArray2;
         } catch (Exception exception) {
            throw (new RuntimeExceptionSub4("Failed to decrypt", (Throwable)exception));
         }
      } else {
         throw (new RuntimeExceptionSub4("Private key is null"));
      }
   }

   @Nullable
   public final PublicKey getPublicKey() {
      return this.publicKey;
   }

   static {
      Helper56[] helper56Array = new Helper56[4];
      handleHelper56Array(helper56Array);
   }

   public RsaCipher(@NotNull PublicKey publicKey) {
      super();
      Intrinsics.checkParameterIsNotNull(publicKey, "publicKey");
      this.intValue = 2048;
      this.cipher = RsaCipher.newCipher();
      this.decoder = Base64.getDecoder();
      this.encoder = Base64.getEncoder();
      this.publicKey = publicKey;
   }

   public static final Encoder createEncoder() {
      return ENCODER;
   }

   public static void handleHelper56Array(Helper56[] helper56Array2) {
      helper56Array = helper56Array2;
   }

   @NotNull
   @Override
   public byte[] encryptToBytes(@NotNull String string) throws RuntimeExceptionSub4 {
      createHelper56Array();
      Intrinsics.checkParameterIsNotNull(string, "data");
      if (this.publicKey != null) {
         try {
            this.cipher.init(1, (Key)this.publicKey);
            Cipher cipher = this.cipher;
            Charset charset = Charsets.UTF_8;
            byte[] bArray = string.getBytes(charset);
            Intrinsics.checkExpressionValueIsNotNull(bArray, "(this as java.lang.String).getBytes(charset)");
            byte[] bArray2 = bArray;
            bArray = cipher.doFinal(bArray2);
            Intrinsics.checkExpressionValueIsNotNull(bArray, "cipher.doFinal(data.toByteArray())");
            return bArray;
         } catch (Exception exception) {
            throw (new RuntimeExceptionSub4("Failed to encrypt", (Throwable)exception));
         }
      } else {
         throw (new RuntimeExceptionSub4("Public key is null"));
      }
   }

   @NotNull
   @Override
   public byte[] decryptToBytes(@NotNull String string) throws RuntimeExceptionSub4 {
      createHelper56Array();
      Intrinsics.checkParameterIsNotNull(string, "data");
      if (this.privateKey != null) {
         try {
            this.cipher.init(2, (Key)this.privateKey);
            byte[] bArray = this.cipher.doFinal(this.decoder.decode(string));
            Intrinsics.checkExpressionValueIsNotNull(bArray, "cipher.doFinal(decoder.decode(data))");
            return bArray;
         } catch (Exception exception) {
            throw (new RuntimeExceptionSub4("Failed to decrypt", (Throwable)exception));
         }
      } else {
         throw (new RuntimeExceptionSub4("Private key is null"));
      }
   }

   @Nullable
   public final PrivateKey getPrivateKey() {
      return this.privateKey;
   }
}
