package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class NBTTagShort extends NBTBase.NBTPrimitive {
   private short data;

   @Override
   public double getDouble() {
      return this.data;
   }

   @Override
   public boolean equals(Object object) {
      if (super.equals(object)) {
         NBTTagShort nbtTagShort = (NBTTagShort)object;
         return this.data == nbtTagShort.data;
      } else {
         return false;
      }
   }

   @Override
   public void read(DataInput dataInput, int n, NBTSizeTracker nbtSizeTracker) throws IOException {
      nbtSizeTracker.read(80L);
      this.data = dataInput.readShort();
   }

   public NBTTagShort() {
   }

   @Override
   public void write(DataOutput dataOutput) throws IOException {
      dataOutput.writeShort(this.data);
   }

   @Override
   public String toString() {
      return "" + this.data + "s";
   }

   @Override
   public int getInt() {
      return this.data;
   }

   @Override
   public byte getByte() {
      return (byte)(this.data & 255);
   }

   @Override
   public NBTBase copy() {
      return new NBTTagShort(this.data);
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ this.data;
   }

   @Override
   public float getFloat() {
      return this.data;
   }

   @Override
   public long getLong() {
      return this.data;
   }

   public NBTTagShort(short data) {
      this.data = data;
   }

   @Override
   public byte getId() {
      return 2;
   }

   @Override
   public short getShort() {
      return this.data;
   }
}
