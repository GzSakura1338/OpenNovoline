package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;

public class NBTTagByteArray extends NBTBase {
   private byte[] data;

   public NBTTagByteArray() {
   }

   @Override
   public boolean equals(Object object) {
      return super.equals(object) && Arrays.equals(this.data, ((NBTTagByteArray)object).data);
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ Arrays.hashCode(this.data);
   }

   @Override
   public String toString() {
      return "[" + this.data.length + " bytes]";
   }

   public NBTTagByteArray(byte[] data) {
      this.data = data;
   }

   @Override
   public byte getId() {
      return 7;
   }

   public byte[] getByteArray() {
      return this.data;
   }

   @Override
   public NBTBase copy() {
      byte[] bArray = new byte[this.data.length];
      System.arraycopy(this.data, 0, bArray, 0, this.data.length);
      return new NBTTagByteArray(bArray);
   }

   @Override
   public void write(DataOutput dataOutput) throws IOException {
      dataOutput.writeInt(this.data.length);
      dataOutput.write(this.data);
   }

   @Override
   public void read(DataInput dataInput, int n, NBTSizeTracker nbtSizeTracker) throws IOException {
      nbtSizeTracker.read(192L);
      int n2 = dataInput.readInt();
      nbtSizeTracker.read(8 * n2);
      this.data = new byte[n2];
      dataInput.readFully(this.data);
   }
}
