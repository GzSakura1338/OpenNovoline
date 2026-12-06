package net.minecraft.tileentity;

import net.minecraft.nbt.NBTTagCompound;

public class TileEntityComparator extends TileEntity {
   private int outputSignal;

   public int getOutputSignal() {
      return this.outputSignal;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      super.readFromNBT(nbtTagCompound);
      this.outputSignal = nbtTagCompound.getInteger("OutputSignal");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      super.writeToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("OutputSignal", this.outputSignal);
   }

   public void setOutputSignal(int n) {
      this.outputSignal = n;
   }
}
