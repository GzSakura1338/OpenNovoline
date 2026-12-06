package net.skidunion;

public class BlowfishCBC extends BlowfishECB {
   public long cbcIv;

   @Override
   public void encrypt(int[] nArray) {
      int n = nArray.length;

      for (int i = 0; i < n; i += 2) {
         long l = BlowfishECB.intArrayToLong(nArray, i);
         l = this.encryptBlockCbc(l);
         BlowfishECB.longToIntArray(l, nArray, i);
      }
   }

   public void getCbcIv(byte[] bArray) {
      BlowfishECB.longToByteArray(this.cbcIv, bArray, 0);
   }

   @Override
   public void encrypt(int[] nArray, int[] nArray2) {
      int n = nArray.length;

      for (int i = 0; i < n; i += 2) {
         long l = BlowfishECB.intArrayToLong(nArray, i);
         l = this.encryptBlockCbc(l);
         BlowfishECB.longToIntArray(l, nArray2, i);
      }
   }

   @Override
   public void decrypt(byte[] bArray) {
      int n = bArray.length;

      for (int i = 0; i < n; i += 8) {
         long l = BlowfishECB.byteArrayToLong(bArray, i);
         l = this.decryptBlockCbc(l);
         BlowfishECB.longToByteArray(l, bArray, i);
      }
   }

   @Override
   public void decrypt(long[] lArray, long[] lArray2) {
      int n = lArray.length;

      for (int i = 0; i < n; i++) {
         lArray2[i] = this.decryptBlockCbc(lArray[i]);
      }
   }

   @Override
   public void decrypt(long[] lArray) {
      int n = lArray.length;

      for (int i = 0; i < n; i++) {
         lArray[i] = this.decryptBlockCbc(lArray[i]);
      }
   }

   @Override
   public void cleanUp() {
      super.cleanUp();
      this.cbcIv = 0L;
   }

   @Override
   public void encrypt(byte[] bArray) {
      int n = bArray.length;

      for (int i = 0; i < n; i += 8) {
         long l = BlowfishECB.byteArrayToLong(bArray, i);
         l = this.encryptBlockCbc(l);
         BlowfishECB.longToByteArray(l, bArray, i);
      }
   }

   private long decryptBlockCbc(long l) {
      long l2 = this.decryptBlock(l);
      long l3 = l2 ^ this.cbcIv;
      this.cbcIv = l;
      return l3;
   }

   @Override
   public void encrypt(long[] lArray, long[] lArray2) {
      int n = lArray.length;

      for (int i = 0; i < n; i++) {
         lArray2[i] = this.encryptBlockCbc(lArray[i]);
      }
   }

   @Override
   public void encrypt(byte[] bArray, byte[] bArray2) {
      int n = bArray.length;

      for (int i = 0; i < n; i += 8) {
         long l = BlowfishECB.byteArrayToLong(bArray, i);
         l = this.encryptBlockCbc(l);
         BlowfishECB.longToByteArray(l, bArray2, i);
      }
   }

   public void setCbcIv(long l) {
      this.cbcIv = l;
   }

   @Override
   public void decrypt(int[] nArray) {
      int n = nArray.length;

      for (int i = 0; i < n; i += 2) {
         long l = BlowfishECB.intArrayToLong(nArray, i);
         l = this.decryptBlockCbc(l);
         BlowfishECB.longToIntArray(l, nArray, i);
      }
   }

   public void setCbcIv(byte[] bArray) {
      this.cbcIv = BlowfishECB.byteArrayToLong(bArray, 0);
   }

   @Override
   public void encrypt(long[] lArray) {
      int n = lArray.length;

      for (int i = 0; i < n; i++) {
         lArray[i] = this.encryptBlockCbc(lArray[i]);
      }
   }

   @Override
   public void decrypt(int[] nArray, int[] nArray2) {
      int n = nArray.length;

      for (int i = 0; i < n; i += 2) {
         long l = BlowfishECB.intArrayToLong(nArray, i);
         l = this.decryptBlockCbc(l);
         BlowfishECB.longToIntArray(l, nArray2, i);
      }
   }

   @Override
   public void decrypt(byte[] bArray, byte[] bArray2) {
      int n = bArray.length;

      for (int i = 0; i < n; i += 8) {
         long l = BlowfishECB.byteArrayToLong(bArray, i);
         l = this.decryptBlockCbc(l);
         BlowfishECB.longToByteArray(l, bArray2, i);
      }
   }

   public BlowfishCBC(byte[] bArray) {
      this.setCbcIv(bArray);
   }

   public BlowfishCBC(long l) {
      this.setCbcIv(l);
   }

   private long encryptBlockCbc(long l) {
      l ^= this.cbcIv;
      l = this.encryptBlock(l);
      this.cbcIv = l;
      return l;
   }

   public long getCbcIv() {
      return this.cbcIv;
   }

   public BlowfishCBC() {
      this.setCbcIv(0L);
   }
}
