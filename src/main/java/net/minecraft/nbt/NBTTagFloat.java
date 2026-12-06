package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.util.MathHelper;

public class NBTTagFloat extends NBTBase.NBTPrimitive {
   private float data;

   @Override
   public double getDouble() {
      return this.data;
   }

   public NBTTagFloat() {
   }

   @Override
   public float getFloat() {
      return this.data;
   }

   public NBTTagFloat(float data) {
      this.data = data;
   }

   @Override
   public long getLong() {
      return (long)this.data;
   }

   @Override
   public byte getByte() {
      return (byte)(MathHelper.floor_float(this.data) & 0xFF);
   }

   @Override
   public NBTBase copy() {
      return new NBTTagFloat(this.data);
   }

   @Override
   public void write(DataOutput dataOutput) throws IOException {
      dataOutput.writeFloat(this.data);
   }

   @Override
   public String toString() {
      return "" + this.data + "f";
   }

   @Override
   public void read(DataInput dataInput, int n, NBTSizeTracker nbtSizeTracker) throws IOException {
      nbtSizeTracker.read(96L);
      this.data = dataInput.readFloat();
   }

   @Override
   public short getShort() {
      return (short)(MathHelper.floor_float(this.data) & 65535);
   }

   @Override
   public byte getId() {
      return 5;
   }

   @Override
   public int getInt() {
      return MathHelper.floor_float(this.data);
   }

   @Override
   public int hashCode() {
      return super.hashCode() ^ Float.floatToIntBits(this.data);
   }

   @Override
   public boolean equals(Object object) {
      if (super.equals(object)) {
         NBTTagFloat nbtTagFloat = (NBTTagFloat)object;
         return this.data == nbtTagFloat.data;
      } else {
         return false;
      }
   }
}
