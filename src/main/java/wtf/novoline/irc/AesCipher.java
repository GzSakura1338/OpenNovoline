package wtf.novoline.irc;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import cc.novoline.misc.Helper56;
import cc.novoline.misc.ThrowableSub;

public class AesCipher {
   public static final Charset CHARSET = StandardCharsets.UTF_8;
   public static final Decoder DECODER = Base64.getDecoder();
   public static final Encoder ENCODER = Base64.getEncoder();
   private static Helper56[] helper56Array;
   private final Cipher cipher;
   private final SecretKeySpec secretKeySpec;

   public byte[] encrypt(String string, byte[] bArray) throws ThrowableSub {
      return this.encrypt(string.getBytes(CHARSET), bArray);
   }

   public String decryptToString(String string, byte[] bArray) throws ThrowableSub {
      return new String(this.decrypt(DECODER.decode(string), bArray));
   }

   public byte[] encrypt(byte[] bArray, byte[] bArray2) throws ThrowableSub {
      try {
         IvParameterSpec ivParameterSpec = new IvParameterSpec(bArray2);
         this.cipher.init(1, this.secretKeySpec, ivParameterSpec);
         return this.cipher.doFinal(bArray);
      } catch (Throwable throwable) {
         throw new ThrowableSub(throwable);
      }
   }

   public AesCipher(byte[] bArray) {
      this.secretKeySpec = new SecretKeySpec(bArray, "AES");

      try {
         this.cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
      } catch (NoSuchPaddingException | NoSuchAlgorithmException object) {
         throw new RuntimeException(object);
      }
   }

   public static void handleHelper56Array(Helper56[] helper56Array2) {
      helper56Array = helper56Array2;
   }

   public String encryptToBase64(String string, byte[] bArray) throws ThrowableSub {
      return this.encryptToBase64(string.getBytes(CHARSET), bArray);
   }

   static {
      Helper56[] helper56Array = new Helper56[4];
      handleHelper56Array(helper56Array);
   }

   public static Helper56[] createHelper56Array() {
      return helper56Array;
   }

   public AesCipher(String string) {
      this(string.getBytes(CHARSET));
   }

   public byte[] decrypt(String string, byte[] bArray) throws ThrowableSub {
      return this.decrypt(DECODER.decode(string), bArray);
   }

   public String decryptToString(byte[] bArray, byte[] bArray2) throws ThrowableSub {
      return new String(this.decrypt(bArray, bArray2));
   }

   public String encryptToBase64(byte[] bArray, byte[] bArray2) throws ThrowableSub {
      return ENCODER.encodeToString(this.encrypt(bArray, bArray2));
   }

   public byte[] decrypt(byte[] bArray, byte[] bArray2) throws ThrowableSub {
      Helper56[] helper56Array = createHelper56Array();

      try {
         IvParameterSpec ivParameterSpec = new IvParameterSpec(bArray2);
         this.cipher.init(2, this.secretKeySpec, ivParameterSpec);
         return this.cipher.doFinal(bArray);
      } catch (Throwable throwable) {
         throw new ThrowableSub(throwable);
      }
   }
}
