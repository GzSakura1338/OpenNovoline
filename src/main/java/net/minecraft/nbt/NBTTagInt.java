package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class NBTTagInt extends NBTBase.NBTPrimitive {
   private int data;

   @Override
   public short getShort() {
      return (short)(this.data & 65535);
   }

   @Override
   public long getLong() {
      return this.data;
   }

   public NBTTagInt(int data) {
      this.data = data;
   }

   public NBTTagInt() {
   }

   @Override
   public double getDouble() {
      return this.data;
   }

   @Override
   public void write(DataOutput dataOutput) throws IOException {
      dataOutput.writeInt(this.data);
   }

   @Override
   public byte getByte() {
      return (byte)(this.data & 0xFF);
   }

   @Override
   public int getInt() {
      return this.data;
   }

   @Override
   public byte getId() {
      return 3;
   }

   @Override
   public void read(DataInput dataInput, int n, NBTSizeTracker nbtSizeTracker) throws IOException {
      nbtSizeTracker.read(96L);
      this.data = dataInput.readInt();
   }

   @Override
   public float getFloat() {
      return this.data;
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ this.data;
   }

   @Override
   public boolean equals(Object object) {
      if (super.equals(object)) {
         NBTTagInt nbtTagInt = (NBTTagInt)object;
         return this.data == nbtTagInt.data;
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return "" + this.data;
   }

   @Override
   public NBTBase copy() {
      return new NBTTagInt(this.data);
   }
}
