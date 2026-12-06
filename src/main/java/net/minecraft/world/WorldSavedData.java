package net.minecraft.world;

import net.minecraft.nbt.NBTTagCompound;

public abstract class WorldSavedData {
   public final String mapName;
   private boolean dirty;

   public WorldSavedData(String mapName) {
      this.mapName = mapName;
   }

   public void markDirty() {
      this.setDirty(true);
   }

   public abstract void writeToNBT(NBTTagCompound nbtTagCompound);

   public boolean isDirty() {
      return this.dirty;
   }

   public abstract void readFromNBT(NBTTagCompound nbtTagCompound);

   public void setDirty(boolean flag) {
      this.dirty = flag;
   }
}
