package net.minecraft.world.chunk.storage;

import com.google.common.collect.Lists;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraft.world.storage.SaveFormatOld;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilSaveConverter extends SaveFormatOld {
   private static final Logger logger = LogManager.getLogger();

   @Override
   public boolean convertMapFormat(String string, IProgressUpdate iProgressUpdate) {
      iProgressUpdate.setLoadingProgress(0);
      ArrayList arrayList = Lists.newArrayList();
      ArrayList arrayList2 = Lists.newArrayList();
      ArrayList arrayList3 = Lists.newArrayList();
      File file = new File(this.savesDirectory, string);
      File file2 = new File(file, "DIM-1");
      File file3 = new File(file, "DIM1");
      logger.info("Scanning folders...");
      this.addRegionFilesToCollection(file, arrayList);
      if (file2.exists()) {
         this.addRegionFilesToCollection(file2, arrayList2);
      }

      if (file3.exists()) {
         this.addRegionFilesToCollection(file3, arrayList3);
      }

      int n = arrayList.size() + arrayList2.size() + arrayList3.size();
      logger.info("Total conversion count is " + n);
      WorldInfo worldInfo = this.getWorldInfo(string);
      Object object;
      if (worldInfo.getTerrainType() == WorldType.FLAT) {
         object = new WorldChunkManagerHell(BiomeGenBase.plains, 0.5F);
      } else {
         object = new WorldChunkManager(worldInfo.getSeed(), worldInfo.getTerrainType(), worldInfo.getGeneratorOptions());
      }

      this.convertFile(new File(file, "region"), arrayList, (WorldChunkManager)object, 0, n, iProgressUpdate);
      this.convertFile(new File(file2, "region"), arrayList2, new WorldChunkManagerHell(BiomeGenBase.hell, 0.0F), arrayList.size(), n, iProgressUpdate);
      this.convertFile(new File(file3, "region"), arrayList3, new WorldChunkManagerHell(BiomeGenBase.sky, 0.0F), arrayList.size() + arrayList2.size(), n, iProgressUpdate);
      worldInfo.setSaveVersion(19133);
      if (worldInfo.getTerrainType() == WorldType.DEFAULT_1_1) {
         worldInfo.setTerrainType(WorldType.DEFAULT);
      }

      this.createFile(string);
      ISaveHandler iSaveHandler = this.getSaveLoader(string, false);
      iSaveHandler.saveWorldInfo(worldInfo);
      return true;
   }

   private void addRegionFilesToCollection(File file, Collection<File> collection) {
      File file2 = new File(file, "region");
      File[] fileArray = file2.listFiles(new FilenameFilter() {
         public boolean accept(File file3, String string) {
            return string.endsWith(".mcr");
         }
      });
      if (fileArray != null) {
         Collections.addAll(collection, fileArray);
      }
   }

   @Override
   public List<SaveFormatComparator> getSaveList() throws AnvilConverterException {
      if (this.savesDirectory != null && this.savesDirectory.exists() && this.savesDirectory.isDirectory()) {
         ArrayList arrayList = Lists.newArrayList();
         File[] fileArray = this.savesDirectory.listFiles();

         for (File file : fileArray) {
            if (file.isDirectory()) {
               String name = file.getName();
               WorldInfo worldInfo = this.getWorldInfo(name);
               if (worldInfo != null && (worldInfo.getSaveVersion() == 19132 || worldInfo.getSaveVersion() == 19133)) {
                  boolean flag = worldInfo.getSaveVersion() != this.getSaveVersion();
                  String worldName = worldInfo.getWorldName();
                  if (StringUtils.isEmpty(worldName)) {
                     worldName = name;
                  }

                  arrayList.add(
                     new SaveFormatComparator(
                        name, worldName, worldInfo.getLastTimePlayed(), 0L, worldInfo.getGameType(), flag, worldInfo.isHardcoreModeEnabled(), worldInfo.areCommandsAllowed()
                     )
                  );
               }
            }
         }

         return arrayList;
      } else {
         throw new AnvilConverterException("Unable to read or access folder where game worlds are saved!");
      }
   }

   private void createFile(String string) {
      File file = new File(this.savesDirectory, string);
      if (!file.exists()) {
         logger.warn("Unable to create level.dat_mcr backup");
      } else {
         File file2 = new File(file, "level.dat");
         if (!file2.exists()) {
            logger.warn("Unable to create level.dat_mcr backup");
         } else {
            File file3 = new File(file, "level.dat_mcr");
            if (!file2.renameTo(file3)) {
               logger.warn("Unable to create level.dat_mcr backup");
            }
         }
      }
   }

   @Override
   public boolean isConvertible(String string) {
      WorldInfo worldInfo = this.getWorldInfo(string);
      return worldInfo != null && worldInfo.getSaveVersion() == 19132;
   }

   @Override
   public boolean isOldMapFormat(String string) {
      WorldInfo worldInfo = this.getWorldInfo(string);
      return worldInfo != null && worldInfo.getSaveVersion() != this.getSaveVersion();
   }

   @Override
   public ISaveHandler getSaveLoader(String string, boolean flag) {
      return new AnvilSaveHandler(this.savesDirectory, string, flag);
   }

   public AnvilSaveConverter(File file) {
      super(file);
   }

   public int getSaveVersion() {
      return 19133;
   }

   private void convertFile(File file, Iterable<File> iterable, WorldChunkManager worldChunkManager, int n, int n2, IProgressUpdate iProgressUpdate) {
      for (File file2 : iterable) {
         this.convertChunks(file, file2, worldChunkManager, n, n2, iProgressUpdate);
         n++;
         int n3 = (int)Math.round(100.0 * n / n2);
         iProgressUpdate.setLoadingProgress(n3);
      }
   }

   @Override
   public String getName() {
      return "Anvil";
   }

   private void convertChunks(File file, File file2, WorldChunkManager worldChunkManager, int n, int n2, IProgressUpdate iProgressUpdate) {
      try {
         String name = file2.getName();
         RegionFile regionFile = new RegionFile(file2);
         RegionFile regionFile2 = new RegionFile(new File(file, name.substring(0, name.length() - ".mcr".length()) + ".mca"));

         for (int i = 0; i < 32; i++) {
            for (int j = 0; j < 32; j++) {
               if (regionFile.isChunkSaved(i, j) && !regionFile2.isChunkSaved(i, j)) {
                  DataInputStream dataInputStream = regionFile.getChunkDataInputStream(i, j);
                  if (dataInputStream == null) {
                     logger.warn("Failed to fetch input stream");
                  } else {
                     NBTTagCompound nbtTagCompound = CompressedStreamTools.read(dataInputStream, NBTSizeTracker.INFINITE);
                     dataInputStream.close();
                     NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Level");
                     ChunkLoader.AnvilConverterData anvilConverterData = ChunkLoader.load(nbtTagCompound2);
                     NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
                     NBTTagCompound nbtTagCompound4 = new NBTTagCompound();
                     nbtTagCompound3.setTag("Level", nbtTagCompound4);
                     ChunkLoader.convertToAnvilFormat(anvilConverterData, nbtTagCompound4, worldChunkManager);
                     DataOutputStream dataOutputStream = regionFile2.getChunkDataOutputStream(i, j);
                     CompressedStreamTools.write(nbtTagCompound3, dataOutputStream);
                     dataOutputStream.close();
                  }
               }
            }

            int n3 = (int)Math.round(100.0 * (n * 1024) / (n2 * 1024));
            int n4 = (int)Math.round(100.0 * ((i + 1) * 32 + n * 1024) / (n2 * 1024));
            if (n4 > n3) {
               iProgressUpdate.setLoadingProgress(n4);
            }
         }

         regionFile.close();
         regionFile2.close();
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   @Override
   public void flushCache() {
      RegionFileCache.clearRegionFileReferences();
   }
}
