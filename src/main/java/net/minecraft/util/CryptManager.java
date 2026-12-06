package net.minecraft.util;

import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public class CryptManager {
   private static final Logger LOGGER = LogManager.getLogger();

   private static @Nullable Cipher createTheCipherInstance(int n, String string, Key key) {
      try {
         Cipher cipher = Cipher.getInstance(string);
         cipher.init(n, key);
         return cipher;
      } catch (Throwable throwable) {
         LOGGER.error("Cipher creation failed!", throwable);
         return null;
      }
   }

   public static byte[] encryptData(Key key, byte[] bArray) {
      return cipherOperation(1, key, bArray);
   }

   public static SecretKey createNewSharedKey() {
      try {
         KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
         keyGenerator.init(128);
         return keyGenerator.generateKey();
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         throw new Error(noSuchAlgorithmException);
      }
   }

   public static byte[] decryptData(Key key, byte[] bArray) {
      return cipherOperation(2, key, bArray);
   }

   private static byte[] digestOperation(String string, byte[]... bArrayArray) {
      try {
         MessageDigest messageDigest = MessageDigest.getInstance(string);

         for (byte[] bArray : bArrayArray) {
            messageDigest.update(bArray);
         }

         return messageDigest.digest();
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         LOGGER.error(noSuchAlgorithmException);
         return null;
      }
   }

   public static @NonNull SecretKey decryptSharedKey(PrivateKey privateKey, byte[] bArray) {
      return new SecretKeySpec(decryptData(privateKey, bArray), "AES");
   }

   public static @Nullable KeyPair generateKeyPair() {
      try {
         KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
         keyPairGenerator.initialize(1024);
         return keyPairGenerator.generateKeyPair();
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         LOGGER.error("Key pair generation failed!", noSuchAlgorithmException);
         return null;
      }
   }

   public static @Nullable PublicKey decodePublicKey(byte[] bArray) {
      try {
         X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(bArray);
         KeyFactory keyFactory = KeyFactory.getInstance("RSA");
         return keyFactory.generatePublic(x509EncodedKeySpec);
      } catch (InvalidKeySpecException | NoSuchAlgorithmException object) {
         LOGGER.error("Public key reconstitute failed!");
         return null;
      }
   }

   private static byte[] cipherOperation(int n, Key key, byte[] bArray) {
      try {
         return createTheCipherInstance(n, key.getAlgorithm(), key).doFinal(bArray);
      } catch (BadPaddingException | IllegalBlockSizeException object) {
         LOGGER.error("Cipher data failed!", object);
         return null;
      }
   }

   public static @NonNull Cipher createNetCipherInstance(int n, Key key) {
      try {
         Cipher cipher = Cipher.getInstance("AES/CFB8/NoPadding");
         cipher.init(n, key, new IvParameterSpec(key.getEncoded()));
         return cipher;
      } catch (GeneralSecurityException generalSecurityException) {
         throw new RuntimeException(generalSecurityException);
      }
   }

   public static byte[] getServerIdHash(@NonNull String string, @NonNull PublicKey publicKey, @NonNull SecretKey secretKey) {
      try {
         return digestOperation("SHA-1", string.getBytes("ISO_8859_1"), secretKey.getEncoded(), publicKey.getEncoded());
      } catch (UnsupportedEncodingException unsupportedEncodingException) {
         LOGGER.error(unsupportedEncodingException);
         return null;
      }
   }
}
