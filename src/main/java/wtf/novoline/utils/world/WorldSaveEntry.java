package wtf.novoline.utils.world;

import net.minecraft.world.storage.SaveFormatComparator;

public class WorldSaveEntry implements Comparable<WorldSaveEntry> {
   private SaveFormatComparator saveFormatComparator;

   public int compareTo(SaveFormatComparator saveFormatComparator) {
      return this.saveFormatComparator.compareTo(saveFormatComparator);
   }

   public String getDisplayName() {
      return this.saveFormatComparator.getDisplayName();
   }

   public String getFileName() {
      return this.saveFormatComparator.getFileName();
   }

   public boolean isHardcoreModeEnabled() {
      return this.saveFormatComparator.isHardcoreModeEnabled();
   }

   public long getLastTimePlayed() {
      return this.saveFormatComparator.getLastTimePlayed();
   }

   public WorldSaveEntry(SaveFormatComparator saveFormatComparator) {
      this.saveFormatComparator = saveFormatComparator;
   }

   public boolean requiresConversion() {
      return this.saveFormatComparator.requiresConversion();
   }

   public boolean getCheatsEnabled() {
      return this.saveFormatComparator.getCheatsEnabled();
   }

   public int getGameTypeId() {
      return this.saveFormatComparator.getEnumGameType().getID();
   }

   public long getSizeOnDisk() {
      return this.saveFormatComparator.getSizeOnDisk();
   }

   public int compareTo(WorldSaveEntry worldSaveEntry) {
      return this.saveFormatComparator.getLastTimePlayed() < worldSaveEntry.getLastTimePlayed()
         ? 1
         : (
            this.saveFormatComparator.getLastTimePlayed() > worldSaveEntry.getLastTimePlayed()
               ? -1
               : this.saveFormatComparator.getFileName().compareTo(worldSaveEntry.getFileName())
         );
   }
}
