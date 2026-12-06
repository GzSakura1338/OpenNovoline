package net.minecraft.world.chunk.storage;

import java.io.File;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.storage.SaveHandler;
import net.minecraft.world.storage.ThreadedFileIOBase;
import net.minecraft.world.storage.WorldInfo;

public class AnvilSaveHandler extends SaveHandler {
   @Override
   public IChunkLoader getChunkLoader(WorldProvider worldProvider) {
      File worldDirectory = this.getWorldDirectory();
      if (worldProvider instanceof WorldProviderHell) {
         File file2 = new File(worldDirectory, "DIM-1");
         file2.mkdirs();
         return new AnvilChunkLoader(file2);
      } else if (worldProvider instanceof WorldProviderEnd) {
         File file = new File(worldDirectory, "DIM1");
         file.mkdirs();
         return new AnvilChunkLoader(file);
      } else {
         return new AnvilChunkLoader(worldDirectory);
      }
   }

   @Override
   public void flush() {
      try {
         ThreadedFileIOBase.getThreadedIOInstance().waitForFinish();
      } catch (InterruptedException interruptedException) {
         interruptedException.printStackTrace();
      }

      RegionFileCache.clearRegionFileReferences();
   }

   public AnvilSaveHandler(File file, String string, boolean flag) {
      super(file, string, flag);
   }

   @Override
   public void saveWorldInfoWithPlayer(WorldInfo worldInfo, NBTTagCompound nbtTagCompound) {
      worldInfo.setSaveVersion(19133);
      super.saveWorldInfoWithPlayer(worldInfo, nbtTagCompound);
   }
}
