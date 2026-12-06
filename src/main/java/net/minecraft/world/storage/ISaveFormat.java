package net.minecraft.world.storage;

import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.util.IProgressUpdate;

public interface ISaveFormat {
   boolean isConvertible(String string);

   boolean deleteWorldDirectory(String string);

   boolean convertMapFormat(String string, IProgressUpdate iProgressUpdate);

   boolean canLoadWorld(String string);

   boolean isOldMapFormat(String string);

   void renameWorld(String string, String string2);

   void flushCache();

   String getName();

   ISaveHandler getSaveLoader(String string, boolean flag);

   boolean isNewLevelIdAcceptable(String string);

   WorldInfo getWorldInfo(String string);

   List<SaveFormatComparator> getSaveList() throws AnvilConverterException;
}
