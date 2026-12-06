package net.minecraft.world.storage;

import java.io.File;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;

public class SaveHandlerMP implements ISaveHandler {
   @Override
   public void flush() {
   }

   @Override
   public WorldInfo loadWorldInfo() {
      return null;
   }

   @Override
   public void saveWorldInfoWithPlayer(WorldInfo worldInfo, NBTTagCompound nbtTagCompound) {
   }

   @Override
   public String getWorldDirectoryName() {
      return "none";
   }

   @Override
   public File getWorldDirectory() {
      return null;
   }

   @Override
   public void checkSessionLock() throws MinecraftException {
   }

   @Override
   public IChunkLoader getChunkLoader(WorldProvider worldProvider) {
      return null;
   }

   @Override
   public void saveWorldInfo(WorldInfo worldInfo) {
   }

   @Override
   public File getMapFileFromName(String string) {
      return null;
   }

   @Override
   public IPlayerFileData getPlayerNBTManager() {
      return null;
   }
}
