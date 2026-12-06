package wtf.novoline.gui.alt.preview;

import java.io.File;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;

public class FakeSaveHandler implements ISaveHandler {
   @Override
   public void saveWorldInfoWithPlayer(WorldInfo worldInfo, NBTTagCompound nbtTagCompound) {
   }

   @Override
   public void saveWorldInfo(WorldInfo worldInfo) {
   }

   @Override
   public String getWorldDirectoryName() {
      return null;
   }

   @Override
   public File getMapFileFromName(String string) {
      return null;
   }

   @Override
   public File getWorldDirectory() {
      return null;
   }

   @Override
   public void checkSessionLock() {
   }

   @Override
   public IPlayerFileData getPlayerNBTManager() {
      return null;
   }

   @Override
   public WorldInfo loadWorldInfo() {
      return null;
   }

   @Override
   public void flush() {
   }

   @Override
   public IChunkLoader getChunkLoader(WorldProvider worldProvider) {
      return null;
   }
}
