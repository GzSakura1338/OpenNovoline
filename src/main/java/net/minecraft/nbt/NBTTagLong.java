package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class NBTTagLong extends NBTBase.NBTPrimitive {
   private long data;

   @Override
   public int hashCode() {
      return super.hashCode() ^ (int)(this.data ^ this.data >>> 32);
   }

   @Override
   public void write(DataOutput dataOutput) throws IOException {
      dataOutput.writeLong(this.data);
   }

   @Override
   public long getLong() {
      return this.data;
   }

   @Override
   public float getFloat() {
      return (float)this.data;
   }

   @Override
   public byte getId() {
      return 4;
   }

   @Override
   public double getDouble() {
      return this.data;
   }

   @Override
   public byte getByte() {
      return (byte)(this.data & 255L);
   }

   @Override
   public void read(DataInput dataInput, int n, NBTSizeTracker nbtSizeTracker) throws IOException {
      nbtSizeTracker.read(128L);
      this.data = dataInput.readLong();
   }

   @Override
   public boolean equals(Object object) {
      if (super.equals(object)) {
         NBTTagLong nbtTagLong = (NBTTagLong)object;
         return this.data == nbtTagLong.data;
      } else {
         return false;
      }
   }

   public NBTTagLong(long data) {
      this.data = data;
   }

   @Override
   public String toString() {
      return "" + this.data + "L";
   }

   public NBTTagLong() {
   }

   @Override
   public NBTBase copy() {
      return new NBTTagLong(this.data);
   }

   @Override
   public int getInt() {
      return (int)this.data;
   }

   @Override
   public short getShort() {
      return (short)(this.data & 65535L);
   }
}
