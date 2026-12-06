package net.minecraft.world.gen.structure;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldSavedData;

public class MapGenStructureData extends WorldSavedData {
   private NBTTagCompound tagCompound = new NBTTagCompound();

   public NBTTagCompound getTagCompound() {
      return this.tagCompound;
   }

   public static String formatChunkCoords(int n, int n2) {
      return "[" + n + "," + n2 + "]";
   }

   public void writeInstance(NBTTagCompound nbtTagCompound, int n, int n2) {
      this.tagCompound.setTag(formatChunkCoords(n, n2), nbtTagCompound);
   }

   public MapGenStructureData(String mapName) {
      super(mapName);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setTag("Features", this.tagCompound);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbtTagCompound) {
      this.tagCompound = nbtTagCompound.getCompoundTag("Features");
   }
}
