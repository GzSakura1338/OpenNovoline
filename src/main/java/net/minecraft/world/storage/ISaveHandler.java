package net.minecraft.world.storage;

import java.io.File;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;

public interface ISaveHandler {
   IChunkLoader getChunkLoader(WorldProvider worldProvider);

   void saveWorldInfo(WorldInfo worldInfo);

   File getMapFileFromName(String string);

   String getWorldDirectoryName();

   IPlayerFileData getPlayerNBTManager();

   WorldInfo loadWorldInfo();

   void flush();

   File getWorldDirectory();

   void checkSessionLock() throws MinecraftException;

   void saveWorldInfoWithPlayer(WorldInfo worldInfo, NBTTagCompound nbtTagCompound);
}
