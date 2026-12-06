package net.skidunion;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AesCbcCipher {
   public static String decrypt(String string, String string2, String string3) throws Exception {
      try {
         SecretKeySpec secretKeySpec = new SecretKeySpec(string2.getBytes(StandardCharsets.UTF_8), "AES");
         IvParameterSpec ivParameterSpec = new IvParameterSpec(string3.getBytes(StandardCharsets.UTF_8));
         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
         cipher.init(2, secretKeySpec, ivParameterSpec);
         return new String(cipher.doFinal(Base64.getDecoder().decode(string)));
      } catch (InvalidKeyException invalidKeyException) {
         throw new RuntimeExceptionSub2("You haven't followed step 3 in the installation guide.");
      }
   }

   public static String encrypt(String string, String string2, String string3) {
      try {
         SecretKeySpec secretKeySpec = new SecretKeySpec(string2.getBytes(StandardCharsets.UTF_8), "AES");
         IvParameterSpec ivParameterSpec = new IvParameterSpec(string3.getBytes(StandardCharsets.UTF_8));
         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
         cipher.init(1, secretKeySpec, ivParameterSpec);
         return Base64.getEncoder().encodeToString(cipher.doFinal(string.getBytes()));
      } catch (InvalidKeyException invalidKeyException) {
         throw new RuntimeExceptionSub2("You haven't followed step 3 in the installation guide.");
      } catch (Exception exception) {
         return null;
      }
   }
}
