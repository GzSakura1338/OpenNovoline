package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;

public class NBTTagIntArray extends NBTBase {
   private int[] intArray;

   @Override
   public void write(DataOutput dataOutput) throws IOException {
      dataOutput.writeInt(this.intArray.length);

      for (int n : this.intArray) {
         dataOutput.writeInt(n);
      }
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ Arrays.hashCode(this.intArray);
   }

   public int[] getIntArray() {
      return this.intArray;
   }

   public NBTTagIntArray() {
   }

   @Override
   public void read(DataInput dataInput, int n, NBTSizeTracker nbtSizeTracker) throws IOException {
      nbtSizeTracker.read(192L);
      int n2 = dataInput.readInt();
      nbtSizeTracker.read(32 * n2);
      this.intArray = new int[n2];

      for (int i = 0; i < n2; i++) {
         this.intArray[i] = dataInput.readInt();
      }
   }

   @Override
   public byte getId() {
      return 11;
   }

   public NBTTagIntArray(int[] intArray) {
      this.intArray = intArray;
   }

   @Override
   public String toString() {
      String string = "[";

      for (int n : this.intArray) {
         string = string + n + ",";
      }

      return string + "]";
   }

   @Override
   public boolean equals(Object object) {
      return super.equals(object) && Arrays.equals(this.intArray, ((NBTTagIntArray)object).intArray);
   }

   @Override
   public NBTBase copy() {
      int[] nArray = new int[this.intArray.length];
      System.arraycopy(this.intArray, 0, nArray, 0, this.intArray.length);
      return new NBTTagIntArray(nArray);
   }
}
