package net.minecraft.world.chunk;

public class NibbleArray {
   private final byte[] data;

   public void set(int n, int n2, int n3, int n4) {
      this.setIndex(this.getCoordinateIndex(n, n2, n3), n4);
   }

   private int getCoordinateIndex(int n, int n2, int n3) {
      return n2 << 8 | n3 << 4 | n;
   }

   private boolean isLowerNibble(int n) {
      return (n & 1) == 0;
   }

   private int getNibbleIndex(int n) {
      return n >> 1;
   }

   public void setIndex(int n, int n2) {
      int n3 = this.getNibbleIndex(n);
      if (this.isLowerNibble(n)) {
         this.data[n3] = (byte)(this.data[n3] & 240 | n2 & 15);
      } else {
         this.data[n3] = (byte)(this.data[n3] & 15 | (n2 & 15) << 4);
      }
   }

   public NibbleArray(byte[] bArray) {
      this.data = bArray;
      if (bArray.length != 2048) {
         throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + bArray.length);
      }
   }

   public NibbleArray() {
      this.data = new byte[2048];
   }

   public int get(int n, int n2, int n3) {
      return this.getFromIndex(this.getCoordinateIndex(n, n2, n3));
   }

   public byte[] getData() {
      return this.data;
   }

   public int getFromIndex(int n) {
      int n2 = this.getNibbleIndex(n);
      return this.isLowerNibble(n) ? this.data[n2] & 15 : this.data[n2] >> 4 & 15;
   }
}
