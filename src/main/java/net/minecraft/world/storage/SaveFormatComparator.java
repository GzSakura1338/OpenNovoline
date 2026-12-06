package net.minecraft.world.storage;

import net.minecraft.world.WorldSettings;

public class SaveFormatComparator implements Comparable<SaveFormatComparator> {
   private final long lastTimePlayed;
   private final WorldSettings.GameType theEnumGameType;
   private final boolean cheatsEnabled;
   private final long sizeOnDisk;
   private final boolean hardcore;
   private final String fileName;
   private final String displayName;
   private final boolean requiresConversion;

   public int compareTo(SaveFormatComparator saveFormatComparator) {
      return this.lastTimePlayed < saveFormatComparator.lastTimePlayed ? 1 : (this.lastTimePlayed > saveFormatComparator.lastTimePlayed ? -1 : this.fileName.compareTo(saveFormatComparator.fileName));
   }

   public long getSizeOnDisk() {
      return this.sizeOnDisk;
   }

   public WorldSettings.GameType getEnumGameType() {
      return this.theEnumGameType;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public boolean isHardcoreModeEnabled() {
      return this.hardcore;
   }

   public boolean getCheatsEnabled() {
      return this.cheatsEnabled;
   }

   public SaveFormatComparator(String fileName, String displayName, long lastTimePlayed, long sizeOnDisk, WorldSettings.GameType theEnumGameType, boolean requiresConversion, boolean hardcore, boolean cheatsEnabled) {
      this.fileName = fileName;
      this.displayName = displayName;
      this.lastTimePlayed = lastTimePlayed;
      this.sizeOnDisk = sizeOnDisk;
      this.theEnumGameType = theEnumGameType;
      this.requiresConversion = requiresConversion;
      this.hardcore = hardcore;
      this.cheatsEnabled = cheatsEnabled;
   }

   public long getLastTimePlayed() {
      return this.lastTimePlayed;
   }

   public String getFileName() {
      return this.fileName;
   }

   public boolean requiresConversion() {
      return this.requiresConversion;
   }
}
