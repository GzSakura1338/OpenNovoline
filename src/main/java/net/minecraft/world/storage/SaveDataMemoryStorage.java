package net.minecraft.world.storage;

import net.minecraft.world.WorldSavedData;

public class SaveDataMemoryStorage extends MapStorage {
   public SaveDataMemoryStorage() {
      super((ISaveHandler)null);
   }

   @Override
   public WorldSavedData loadData(Class<? extends WorldSavedData> clazz, String string) {
      return (WorldSavedData)this.loadedDataMap.get(string);
   }

   @Override
   public void saveAllData() {
   }

   @Override
   public int getUniqueDataId(String string) {
      return 0;
   }

   @Override
   public void setData(String string, WorldSavedData worldSavedData) {
      this.loadedDataMap.put(string, worldSavedData);
   }
}
