package net.skidunion;

import java.security.MessageDigest;
import java.util.Base64;
import java.util.Random;

public class BlowfishEasy {
   private static Random random = new Random();
   public static final char[] HEXTAB = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
   private BlowfishCBC cbc;

   private static long makeLong(int n, int n2) {
      return (long)n2 << 32 | n & 4294967295L;
   }

   private static long intArrayToLong(int[] nArray, int n) {
      return (long)nArray[n] << 32 | nArray[n + 1] & 4294967295L;
   }

   public String encryptString(String string) {
      long l;
      synchronized (random) {
         l = random.nextLong();
      }

      return this.encryptString(string, l);
   }

   private static long byteArrayToLong(byte[] bArray, int n) {
      return (long)bArray[n] << 56
         | (bArray[n + 1] & 255L) << 48
         | (bArray[n + 2] & 255L) << 40
         | (bArray[n + 3] & 255L) << 32
         | (bArray[n + 4] & 255L) << 24
         | (bArray[n + 5] & 255L) << 16
         | (bArray[n + 6] & 255L) << 8
         | bArray[n + 7] & 255L;
   }

   public String decryptString(String string) {
      int n = string.length() >> 1 & -8;
      if (n < 8) {
         return null;
      } else {
         byte[] bArray = new byte[8];
         int n2 = calculateNumber(string, bArray, 0, 0, 8);
         if (n2 < 8) {
            return null;
         } else {
            n -= 8;
            if (n == 0) {
               return "";
            } else {
               byte[] bArray2 = new byte[n];
               n2 = calculateNumber(string, bArray2, 16, 0, n);
               if (n2 < n) {
                  return null;
               } else {
                  synchronized (this.cbc) {
                     this.cbc.setCbcIv(bArray);
                     this.cbc.decrypt(bArray2);
                  }

                  int n3 = bArray2[bArray2.length - 1] & 255;
                  if (n3 > 8 || n3 < 0) {
                     n3 = 0;
                  }

                  n2 -= n3;
                  return n2 < 0 ? "" : createText(bArray2, 0, n2);
               }
            }
         }
      }
   }

   private static String createText(byte[] bArray, int n, int n2) {
      n2 &= -2;
      int n3 = bArray.length - n;
      if (n3 < n2) {
         n2 = n3;
      }

      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.setLength(n2 >> 1);

      for (int i = 0; n2 > 0; n2 -= 2) {
         stringBuilder.setCharAt(i++, (char)(bArray[n] << 8 | bArray[n + 1] & 255));
         n += 2;
      }

      return stringBuilder.toString();
   }

   private void run() {
      String string = System.getProperty("java.net.preferIPv4Stack");
      MessageDigest messageDigest = null;

      try {
         messageDigest = MessageDigest.getInstance("SHA1");
         messageDigest.update(string.getBytes());
      } catch (Exception exception) {
      }

      System.setProperty("java.skidders", Base64.getEncoder().encodeToString(messageDigest.digest()));
      this.cbc = new BlowfishCBC(0L);
      messageDigest.reset();
   }

   public void cleanUp() {
      this.cbc.cleanUp();
   }

   public BlowfishEasy() {
      this.run();
   }

   private static void longToByteArray(long l, byte[] bArray, int n) {
      bArray[n] = (byte)(l >>> 56);
      bArray[n + 1] = (byte)(l >>> 48 & 255L);
      bArray[n + 2] = (byte)(l >>> 40 & 255L);
      bArray[n + 3] = (byte)(l >>> 32 & 255L);
      bArray[n + 4] = (byte)(l >>> 24 & 255L);
      bArray[n + 5] = (byte)(l >>> 16 & 255L);
      bArray[n + 6] = (byte)(l >>> 8 & 255L);
      bArray[n + 7] = (byte)l;
   }

   private static String createText2(byte[] bArray, int n, int n2) {
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.setLength(n2 << 1);
      int n3 = 0;

      for (int i = 0; i < n2; i++) {
         stringBuilder.setCharAt(n3++, HEXTAB[bArray[i + n] >> 4 & 15]);
         stringBuilder.setCharAt(n3++, HEXTAB[bArray[i + n] & 15]);
      }

      return stringBuilder.toString();
   }

   private static void longToIntArray(long l, int[] nArray, int n) {
      nArray[n] = (int)(l >>> 32);
      nArray[n + 1] = (int)l;
   }

   private static int calculateNumber(String string, byte[] bArray, int n, int n2, int n3) {
      int n4 = string.length();
      int n5 = n4 - n >> 1;
      if (n5 < n3) {
         n3 = n5;
      }

      int n6 = bArray.length - n2;
      if (n3 > n6) {
         n3 = n6;
      }

      int n7 = 0;

      for (int i = 0; i < n3; i++) {
         int n8 = 0;
         boolean flag = true;

         for (int j = 0; j < 2; j++) {
            n8 = (byte)(n8 << 4);
            char c = string.charAt(n++);
            if (c >= 'a' && c <= 'f') {
               n8 = (byte)(n8 | (byte)(c - 'a') + 10);
            } else if (c >= '0' && c <= '9') {
               n8 |= (byte)(c - '0');
            } else {
               flag = false;
            }
         }

         if (flag) {
            bArray[n2++] = (byte) n8;
            n7++;
         }
      }

      return n7;
   }

   private String encryptString(String string, long l) {
      int n = string.length();
      byte[] bArray = new byte[(n << 1 & -8) + 8];
      int n2 = 0;

      for (int i = 0; i < n; i++) {
         char c = string.charAt(i);
         bArray[n2++] = (byte)(c >> '\b' & 0xFF);
         bArray[n2++] = (byte)(c & 255);
      }

      byte b = (byte)(bArray.length - (n << 1));

      while (n2 < bArray.length) {
         bArray[n2++] = b;
      }

      synchronized (this.cbc) {
         this.cbc.setCbcIv(l);
         this.cbc.encrypt(bArray);
      }

      byte[] bArray2 = new byte[8];
      longToByteArray(l, bArray2, 0);
      return createText2(bArray2, 0, 8) + createText2(bArray, 0, bArray.length);
   }
}
