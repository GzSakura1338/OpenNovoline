package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IProgressUpdate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SaveFormatOld implements ISaveFormat {
   private static final Logger logger2 = LogManager.getLogger();
   public final File savesDirectory;

   @Override
   public void renameWorld(String string, String string2) {
      File file = new File(this.savesDirectory, string);
      if (file.exists()) {
         File file2 = new File(file, "level.dat");
         if (file2.exists()) {
            try {
               NBTTagCompound nbtTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(file2));
               NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Data");
               nbtTagCompound2.setString("LevelName", string2);
               CompressedStreamTools.writeCompressed(nbtTagCompound, new FileOutputStream(file2));
            } catch (Exception exception) {
               exception.printStackTrace();
            }
         }
      }
   }

   @Override
   public boolean isOldMapFormat(String string) {
      return false;
   }

   @Override
   public boolean deleteWorldDirectory(String string) {
      File file = new File(this.savesDirectory, string);
      if (!file.exists()) {
         return true;
      } else {
         logger2.info("Deleting level " + string);

         for (int i = 1; i <= 5; i++) {
            logger2.info("Attempt " + i + "...");
            if (deleteFiles(file.listFiles())) {
               break;
            }

            logger2.warn("Unsuccessful in deleting contents.");
            if (i < 5) {
               try {
                  Thread.sleep(500L);
               } catch (InterruptedException interruptedException) {
               }
            }
         }

         return file.delete();
      }
   }

   @Override
   public boolean convertMapFormat(String string, IProgressUpdate iProgressUpdate) {
      return false;
   }

   public static boolean deleteFiles(File[] fileArray) {
      for (File file : fileArray) {
         logger2.debug("Deleting " + file);
         if (file.isDirectory() && !deleteFiles(file.listFiles())) {
            logger2.warn("Couldn't delete directory " + file);
            return false;
         }

         if (!file.delete()) {
            logger2.warn("Couldn't delete file " + file);
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean canLoadWorld(String string) {
      File file = new File(this.savesDirectory, string);
      return file.isDirectory();
   }

   @Override
   public boolean isConvertible(String string) {
      return false;
   }

   @Override
   public boolean isNewLevelIdAcceptable(String string) {
      File file = new File(this.savesDirectory, string);
      if (file.exists()) {
         return false;
      } else {
         try {
            file.mkdir();
            file.delete();
            return true;
         } catch (Throwable throwable) {
            logger2.warn("Couldn't make new level", throwable);
            return false;
         }
      }
   }

   @Override
   public ISaveHandler getSaveLoader(String string, boolean flag) {
      return new SaveHandler(this.savesDirectory, string, flag);
   }

   public SaveFormatOld(File file) {
      if (!file.exists()) {
         file.mkdirs();
      }

      this.savesDirectory = file;
   }

   @Override
   public void flushCache() {
   }

   @Override
   public WorldInfo getWorldInfo(String string) {
      File file = new File(this.savesDirectory, string);
      if (!file.exists()) {
         return null;
      } else {
         File file2 = new File(file, "level.dat");
         if (file2.exists()) {
            try {
               NBTTagCompound nbtTagCompound = CompressedStreamTools.readCompressed(new FileInputStream(file2));
               NBTTagCompound nbtTagCompound2 = nbtTagCompound.getCompoundTag("Data");
               return new WorldInfo(nbtTagCompound2);
            } catch (Exception exception) {
               logger2.error("Exception reading " + file2, exception);
            }
         }

         file2 = new File(file, "level.dat_old");
         if (file2.exists()) {
            try {
               NBTTagCompound nbtTagCompound3 = CompressedStreamTools.readCompressed(new FileInputStream(file2));
               NBTTagCompound nbtTagCompound4 = nbtTagCompound3.getCompoundTag("Data");
               return new WorldInfo(nbtTagCompound4);
            } catch (Exception exception2) {
               logger2.error("Exception reading " + file2, exception2);
            }
         }

         return null;
      }
   }

   @Override
   public List<SaveFormatComparator> getSaveList() throws AnvilConverterException {
      ArrayList arrayList = Lists.newArrayList();

      for (int i = 0; i < 5; i++) {
         String string = "World" + (i + 1);
         WorldInfo worldInfo = this.getWorldInfo(string);
         if (worldInfo != null) {
            arrayList.add(
               new SaveFormatComparator(
                  string, "", worldInfo.getLastTimePlayed(), worldInfo.getSizeOnDisk(), worldInfo.getGameType(), false, worldInfo.isHardcoreModeEnabled(), worldInfo.areCommandsAllowed()
               )
            );
         }
      }

      return arrayList;
   }

   @Override
   public String getName() {
      return "Old Format";
   }
}
