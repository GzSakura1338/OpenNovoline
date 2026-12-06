package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.SaveFormatComparator;
import wtf.novoline.utils.world.WorldSaveEntry;

public class RealmsAnvilLevelStorageSource {
   private ISaveFormat iSaveFormat;

   public String getName() {
      return this.iSaveFormat.getName();
   }

   public List<WorldSaveEntry> getList() throws AnvilConverterException {
      ArrayList arrayList = Lists.newArrayList();

      for (SaveFormatComparator saveFormatComparator : this.iSaveFormat.getSaveList()) {
         arrayList.add(new WorldSaveEntry(saveFormatComparator));
      }

      return arrayList;
   }

   public boolean isNewLevelIdAcceptable(String string) {
      return this.iSaveFormat.isNewLevelIdAcceptable(string);
   }

   public void renameWorld(String string, String string2) {
      this.iSaveFormat.renameWorld(string, string2);
   }

   public boolean isConvertible(String string) {
      return this.iSaveFormat.isConvertible(string);
   }

   public boolean canLoadWorld(String string) {
      return this.iSaveFormat.canLoadWorld(string);
   }

   public void flushCache() {
      this.iSaveFormat.flushCache();
   }

   public boolean deleteWorldDirectory(String string) {
      return this.iSaveFormat.deleteWorldDirectory(string);
   }

   public RealmsAnvilLevelStorageSource(ISaveFormat iSaveFormat) {
      this.iSaveFormat = iSaveFormat;
   }

   public boolean isOldMapFormat(String string) {
      return this.iSaveFormat.isOldMapFormat(string);
   }

   public boolean convertMapFormat(String string, IProgressUpdate iProgressUpdate) {
      return this.iSaveFormat.convertMapFormat(string, iProgressUpdate);
   }
}
