package net.minecraft.world.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SaveHandler implements ISaveHandler, IPlayerFileData {
   private static final Logger logger = LogManager.getLogger();
   private final File worldDirectory;
   private final String saveDirectoryName;
   private final long initializationTime = System.currentTimeMillis();
   private final File playersDirectory;
   private final File mapDataDir;

   @Override
   public String[] getAvailablePlayerDat() {
      String[] stringArray = this.playersDirectory.list();
      if (stringArray == null) {
         stringArray = new String[0];
      }

      for (int i = 0; i < stringArray.length; i++) {
         if (stringArray[i].endsWith(".dat")) {
            stringArray[i] = stringArray[i].substring(0, stringArray[i].length() - 4);
         }
      }

      return stringArray;
   }

   @Override
   public void writePlayerData(EntityPlayer entityPlayer) {
      try {
         NBTTagCompound nbtTagCompound = new NBTTagCompound();
         entityPlayer.writeToNBT(nbtTagCompound);
         File file = new File(this.playersDirectory, entityPlayer.getUUID().toString() + ".dat.tmp");
         File file2 = new File(this.playersDirectory, entityPlayer.getUUID().toString() + ".dat");
         CompressedStreamTools.writeCompressed(nbtTagCompound, new FileOutputStream(file));
         if (file2.exists()) {
            file2.delete();
         }

         file.renameTo(file2);
      } catch (Exception exception) {
         logger.warn("Failed to save player data for " + entityPlayer.getName());
      }
   }

   @Override
   public void saveWorldInfo(WorldInfo worldInfo) {
      NBTTagCompound nbtTagCompound = worldInfo.getNBTTagCompound();
      NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
      nbtTagCompound2.setTag("Data", nbtTagCompound);

      try {
         File file = new File(this.worldDirectory, "level.dat_new");
         File file2 = new File(this.worldDirectory, "level.dat_old");
         File file3 = new File(this.worldDirectory, "level.dat");
         CompressedStreamTools.writeCompressed(nbtTagCompound2, new FileOutputStream(file));
         if (file2.exists()) {
            file2.delete();
         }

         file3.renameTo(file2);
         if (file3.exists()) {
            file3.delete();
         }

         file.renameTo(file3);
         if (file.exists()) {
            file.delete();
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public String getWorldDirectoryName() {
      return this.saveDirectoryName;
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void setSessionLock() {
      try {
         File file = new File(this.worldDirectory, "session.lock");
         DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file));
         Throwable throwable = null;
         boolean flag = false /* VF: Semaphore variable */;

         try {
            flag = true;
            dataOutputStream.writeLong(this.initializationTime);
            flag = false;
         } catch (Throwable throwable2) {
            throwable = throwable2;
            throw throwable2;
         } finally {
            if (flag) {
               if (throwable != null) {
                  try {
                     dataOutputStream.close();
                  } catch (Throwable throwable3) {
                     throwable.addSuppressed(throwable3);
                  }
               } else {
                  dataOutputStream.close();
               }
            }
         }

         dataOutputStream.close();
      } catch (IOException ioException) {
         ioException.printStackTrace();
         throw new RuntimeException("Failed to check session lock, aborting");
      }
   }

   @Override
   public void saveWorldInfoWithPlayer(WorldInfo worldInfo, NBTTagCompound nbtTagCompound) {
      NBTTagCompound nbtTagCompound2 = worldInfo.cloneNBTCompound(nbtTagCompound);
      NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
      nbtTagCompound3.setTag("Data", nbtTagCompound2);

      try {
         File file = new File(this.worldDirectory, "level.dat_new");
         File file2 = new File(this.worldDirectory, "level.dat_old");
         File file3 = new File(this.worldDirectory, "level.dat");
         CompressedStreamTools.writeCompressed(nbtTagCompound3, new FileOutputStream(file));
         if (file2.exists()) {
            file2.delete();
         }

         file3.renameTo(file2);
         if (file3.exists()) {
            file3.delete();
         }

         file.renameTo(file3);
         if (file.exists()) {
            file.delete();
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   @Override
   public File getWorldDirectory() {
      return this.worldDirectory;
   }

   @Override
   public NBTTagCompound readPlayerData(EntityPlayer entityPlayer) {
      NBTTagCompound nbtTagCompound = null;

      try {
         File file = new File(this.playersDirectory, entityPlayer.getUUID().toString() + ".dat");
         if (file.exists() && file.isFile()) {
            nbtTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(file));
         }
      } catch (Exception exception) {
         logger.warn("Failed to load player data for " + entityPlayer.getName());
      }

      if (nbtTagCompound != null) {
         entityPlayer.readFromNBT(nbtTagCompound);
      }

      return nbtTagCompound;
   }

   @Override
   public IPlayerFileData getPlayerNBTManager() {
      return this;
   }

   @Override
   public void checkSessionLock() throws MinecraftException {
      try {
         File file = new File(this.worldDirectory, "session.lock");
         DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));

         try {
            if (dataInputStream.readLong() != this.initializationTime) {
               throw new MinecraftException("The save is being accessed from another location, aborting");
            }
         } finally {
            dataInputStream.close();
         }
      } catch (IOException ioException) {
         throw new MinecraftException("Failed to check session lock, aborting");
      }
   }

   @Override
   public IChunkLoader getChunkLoader(WorldProvider worldProvider) {
      throw new RuntimeException("Old Chunk Storage is no longer supported.");
   }

   @Override
   public void flush() {
   }

   public SaveHandler(File file, String string, boolean flag) {
      this.worldDirectory = new File(file, string);
      this.worldDirectory.mkdirs();
      this.playersDirectory = new File(this.worldDirectory, "playerdata");
      this.mapDataDir = new File(this.worldDirectory, "data");
      this.mapDataDir.mkdirs();
      this.saveDirectoryName = string;
      if (flag) {
         this.playersDirectory.mkdirs();
      }

      this.setSessionLock();
   }

   @Override
   public File getMapFileFromName(String string) {
      return new File(this.mapDataDir, string + ".dat");
   }

   @Override
   public WorldInfo loadWorldInfo() {
      File file = new File(this.worldDirectory, "level.dat");
      if (file.exists()) {
         try {
            NBTTagCompound nbtTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(file));
            NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Data");
            return new WorldInfo(nbtTagCompound2);
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }

      file = new File(this.worldDirectory, "level.dat_old");
      if (file.exists()) {
         try {
            NBTTagCompound nbtTagCompound3 = CompressedStreamTools.readCompressed(new FileInputStream(file));
            NBTTagCompound nbtTagCompound4 = nbtTagCompound3.getCompoundTag("Data");
            return new WorldInfo(nbtTagCompound4);
         } catch (Exception exception2) {
            exception2.printStackTrace();
         }
      }

      return null;
   }
}
