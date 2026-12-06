package net.skidunion;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.KeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(
   mv = {1, 1, 16},
   bv = {1, 0, 3},
   k = 1,
   d1 = "\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rJ\u000e\u0010\n\u001a\u00020\u000b2\u0006\u0010\u000e\u001a\u00020\u000fJ\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\rJ\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\u000fJ\u000e\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\u000bJ\u000e\u0010\u0016\u001a\u00020\u000f2\u0006\u0010\u0017\u001a\u00020\u0011R\u0016\u0010\u0003\u001a\n \u0005*\u0004\u0018\u00010\u00040\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0006\u001a\n \u0005*\u0004\u0018\u00010\u00070\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\b\u001a\n \u0005*\u0004\u0018\u00010\t0\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018",
   d2 = {
         "Lnet/skidunion/Z;",
         "",
         "()V",
         "decoder",
         "Ljava/util/Base64$Decoder;",
         "kotlin.jvm.PlatformType",
         "encoder",
         "Ljava/util/Base64$Encoder;",
         "keyFactory",
         "Ljava/security/KeyFactory;",
         "getPrivateKey",
         "Ljava/security/PrivateKey;",
         "privateKeyBytes",
         "",
         "privateKeyBase64",
         "",
         "getPublicKey",
         "Ljava/security/PublicKey;",
         "publicKeyBytes",
         "publicKeyBase64",
         "a",
         "privateKey",
         "a",
         "publicKey",
         "client"
   }
)
public final class RsaCipherCompanion {
   @NotNull
   public final PublicKey publicKeyFromBytes(@NotNull byte[] publicKeyBytes) {
      Intrinsics.checkParameterIsNotNull(publicKeyBytes, "publicKeyBytes");
      X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(publicKeyBytes);
      PublicKey publicKey;
      try {
         publicKey = RsaCipher.createKeyFactory().generatePublic((KeySpec)x509EncodedKeySpec);
      } catch (java.security.GeneralSecurityException generalSecurityException) {
         throw wtf.novoline.utils.Exceptions.rethrow(generalSecurityException);
      }
      Intrinsics.checkExpressionValueIsNotNull(publicKey, "keyFactory.generatePublic(keySpec)");
      return publicKey;
   }

   @NotNull
   public final PublicKey publicKeyFromBase64(@NotNull String publicKeyBase64) {
      Intrinsics.checkParameterIsNotNull(publicKeyBase64, "publicKeyBase64");
      RsaCipherCompanion helper8 = this;
      byte[] bArray = RsaCipher.createDecoder().decode(publicKeyBase64);
      Intrinsics.checkExpressionValueIsNotNull(bArray, "decoder.decode(publicKeyBase64)");
      return helper8.publicKeyFromBytes(bArray);
   }

   @NotNull
   public final String publicKeyToBase64(@NotNull PublicKey publicKey) {
      Intrinsics.checkParameterIsNotNull(publicKey, "publicKey");
      String string = RsaCipher.createEncoder().encodeToString(publicKey.getEncoded());
      Intrinsics.checkExpressionValueIsNotNull(string, "encoder.encodeToString(publicKey.encoded)");
      return string;
   }

   @NotNull
   public final String privateKeyToBase64(@NotNull PrivateKey privateKey) {
      Intrinsics.checkParameterIsNotNull(privateKey, "privateKey");
      String string = RsaCipher.createEncoder().encodeToString(privateKey.getEncoded());
      Intrinsics.checkExpressionValueIsNotNull(string, "encoder.encodeToString(privateKey.encoded)");
      return string;
   }

   private RsaCipherCompanion() {
   }

   public RsaCipherCompanion(DefaultConstructorMarker defaultConstructorMarker) {
      this();
   }

   @NotNull
   public final PrivateKey privateKeyFromBytes(@NotNull byte[] privateKeyBytes) {
      Intrinsics.checkParameterIsNotNull(privateKeyBytes, "privateKeyBytes");
      PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
      PrivateKey privateKey;
      try {
         privateKey = RsaCipher.createKeyFactory().generatePrivate((KeySpec)pkcs8EncodedKeySpec);
      } catch (java.security.GeneralSecurityException generalSecurityException) {
         throw wtf.novoline.utils.Exceptions.rethrow(generalSecurityException);
      }
      Intrinsics.checkExpressionValueIsNotNull(privateKey, "keyFactory.generatePrivate(keySpec)");
      return privateKey;
   }

   @NotNull
   public final PrivateKey privateKeyFromBase64(@NotNull String privateKeyBase64) {
      Intrinsics.checkParameterIsNotNull(privateKeyBase64, "privateKeyBase64");
      RsaCipherCompanion helper8 = this;
      byte[] bArray = RsaCipher.createDecoder().decode(privateKeyBase64);
      Intrinsics.checkExpressionValueIsNotNull(bArray, "decoder.decode(privateKeyBase64)");
      return helper8.privateKeyFromBytes(bArray);
   }
}
