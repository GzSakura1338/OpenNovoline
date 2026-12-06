package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.world.WorldSavedData;

public class MapStorage {
   private List<WorldSavedData> loadedDataList;
   private ISaveHandler saveHandler;
   public Map<String, WorldSavedData> loadedDataMap = Maps.<String, WorldSavedData>newHashMap();
   private Map<String, Short> idCounts;

   private void loadIdCounts() {
      try {
         this.idCounts.clear();
         if (this.saveHandler == null) {
            return;
         }

         File file = this.saveHandler.getMapFileFromName("idcounts");
         if (file != null && file.exists()) {
            DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));
            NBTTagCompound nbtTagCompound = CompressedStreamTools.read(dataInputStream, NBTSizeTracker.INFINITE);
            dataInputStream.close();

            for (String string : nbtTagCompound.getKeySet()) {
               NBTBase nbtBase = nbtTagCompound.getTag(string);
               if (nbtBase instanceof NBTTagShort) {
                  NBTTagShort nbtTagShort = (NBTTagShort)nbtBase;
                  short s = nbtTagShort.getShort();
                  this.idCounts.put(string, s);
               }
            }
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public void saveAllData() {
      for (WorldSavedData worldSavedData : this.loadedDataList) {
         if (worldSavedData.isDirty()) {
            this.saveData(worldSavedData);
            worldSavedData.setDirty(false);
         }
      }
   }

   public MapStorage(ISaveHandler saveHandler) {
      this.loadedDataList = Lists.<WorldSavedData>newArrayList();
      this.idCounts = Maps.<String, Short>newHashMap();
      this.saveHandler = saveHandler;
      this.loadIdCounts();
   }

   public int getUniqueDataId(String string) {
      Short shortValue = (Short)this.idCounts.get(string);
      if (shortValue == null) {
         shortValue = (short)0;
      } else {
         shortValue = (short)(shortValue + 1);
      }

      this.idCounts.put(string, shortValue);
      if (this.saveHandler != null) {
         try {
            File file = this.saveHandler.getMapFileFromName("idcounts");
            if (file != null) {
               NBTTagCompound nbtTagCompound = new NBTTagCompound();

               for (String string2 : this.idCounts.keySet()) {
                  short s = (Short)this.idCounts.get(string2);
                  nbtTagCompound.setShort(string2, s);
               }

               DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file));
               CompressedStreamTools.write(nbtTagCompound, dataOutputStream);
               dataOutputStream.close();
            }
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }

      return shortValue;
   }

   public void setData(String string, WorldSavedData worldSavedData) {
      if (this.loadedDataMap.containsKey(string)) {
         this.loadedDataList.remove(this.loadedDataMap.remove(string));
      }

      this.loadedDataMap.put(string, worldSavedData);
      this.loadedDataList.add(worldSavedData);
   }

   public WorldSavedData loadData(Class<? extends WorldSavedData> clazz, String string) {
      WorldSavedData worldSavedData = (WorldSavedData)this.loadedDataMap.get(string);
      if (worldSavedData == null) {
         if (this.saveHandler != null) {
            try {
               File file = this.saveHandler.getMapFileFromName(string);
               if (file != null && file.exists()) {
                  try {
                     worldSavedData = (WorldSavedData)clazz.getConstructor(String.class).newInstance(string);
                  } catch (Exception exception) {
                     throw new RuntimeException("Failed to instantiate " + clazz.toString(), exception);
                  }

                  FileInputStream fileInputStream = new FileInputStream(file);
                  NBTTagCompound nbtTagCompound = CompressedStreamTools.readCompressed(fileInputStream);
                  fileInputStream.close();
                  worldSavedData.readFromNBT(nbtTagCompound.getCompoundTag("data"));
               }
            } catch (Exception exception2) {
               exception2.printStackTrace();
            }
         }

         if (worldSavedData != null) {
            this.loadedDataMap.put(string, worldSavedData);
            this.loadedDataList.add(worldSavedData);
         }
      }

      return worldSavedData;
   }

   private void saveData(WorldSavedData worldSavedData) {
      if (this.saveHandler != null) {
         try {
            File file = this.saveHandler.getMapFileFromName(worldSavedData.mapName);
            if (file != null) {
               NBTTagCompound nbtTagCompound = new NBTTagCompound();
               worldSavedData.writeToNBT(nbtTagCompound);
               NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
               nbtTagCompound2.setTag("data", nbtTagCompound);
               FileOutputStream fileOutputStream = new FileOutputStream(file);
               CompressedStreamTools.writeCompressed(nbtTagCompound2, fileOutputStream);
               fileOutputStream.close();
            }
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }
   }
}
