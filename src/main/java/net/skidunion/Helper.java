package net.skidunion;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.Random;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class Helper {
   public String computeText2(String string) throws Exception {
      String string2 = System.getProperty("java.net.preferIPv4Stack");
      MessageDigest messageDigest = MessageDigest.getInstance("SHA1");

      try {
         messageDigest.update(string2.getBytes());
      } catch (Exception exception) {
      }

      byte[] bArray = Arrays.copyOf(messageDigest.digest(), 16);
      System.setProperty("java.skidders", Base64.getEncoder().encodeToString(bArray));
      return this.computeText(string);
   }

   private String computeText(String string) throws Exception {
      try {
         String string2 = new String(new BigInteger(string, 16).toByteArray()).split(":")[0];
         String string3 = new String(new BigInteger(string, 16).toByteArray()).split(":")[1];
         byte[] bArray = Base64.getDecoder().decode(string3);
         byte[] bArray2 = Base64.getDecoder().decode(System.getProperty("java.skidders"));
         SecretKeySpec secretKeySpec = new SecretKeySpec(bArray2, "AES");
         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
         cipher.init(2, secretKeySpec, new IvParameterSpec(bArray));
         return new String(cipher.doFinal(Base64.getDecoder().decode(string2)));
      } catch (InvalidKeyException invalidKeyException) {
         throw new RuntimeExceptionSub2("You haven't followed step 3 in the installation guide.");
      }
   }

   public String computeText3(String string) {
      String string2 = System.getProperty("java.net.preferIPv4Stack");
      MessageDigest messageDigest = HashUtils.newDigest("SHA1");

      try {
         messageDigest.update(string2.getBytes());
      } catch (Exception exception) {
      }

      byte[] bArray = Arrays.copyOf(messageDigest.digest(), 16);
      System.setProperty("java.skidders", Base64.getEncoder().encodeToString(bArray));
      return this.computeText4(string);
   }

   public String computeText4(String string) {
      Random random = new Random();

      try {
         String string2 = Long.toString(random.nextLong() & Long.MAX_VALUE, 16);
         byte[] bArray = Base64.getDecoder().decode(System.getProperty("java.skidders"));
         SecretKeySpec secretKeySpec = new SecretKeySpec(bArray, "AES");
         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
         cipher.init(1, secretKeySpec, new IvParameterSpec(string2.getBytes(StandardCharsets.ISO_8859_1)));
         return Base64.getEncoder().encodeToString(cipher.doFinal(string.getBytes()));
      } catch (InvalidKeyException invalidKeyException) {
         throw new RuntimeExceptionSub2("You haven't followed step 3 in the installation guide.");
      } catch (Exception exception) {
         return null;
      }
   }
}
