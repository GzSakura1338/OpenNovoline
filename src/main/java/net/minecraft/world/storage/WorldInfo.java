package net.minecraft.world.storage;

import wtf.novoline.utils.Timer;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

public class WorldInfo {
   public static final EnumDifficulty DEFAULT_DIFFICULTY = EnumDifficulty.NORMAL;
   private long randomSeed;
   private int borderWarningDistance;
   private int saveVersion;
   private int borderWarningTime;
   private WorldSettings.GameType theGameType;
   private int spawnY;
   private int spawnX;
   private boolean mapFeaturesEnabled;
   private final Timer timer;
   private double borderSize;
   private long lastTimePlayed;
   private String levelName;
   private boolean allowCommands;
   private double borderSafeZone;
   private int rainTime;
   private int thunderTime;
   private EnumDifficulty difficulty;
   private long worldTime;
   private GameRules theGameRules;
   private boolean difficultyLocked;
   private NBTTagCompound playerTag;
   private WorldType terrainType = WorldType.DEFAULT;
   private double borderCenterX;
   private int cleanWeatherTime;
   private String generatorOptions = "";
   private int spawnZ;
   private double borderDamagePerBlock;
   private boolean initialized;
   private long totalTime;
   private double borderSizeLerpTarget;
   private boolean raining;
   private long sizeOnDisk;
   private long borderSizeLerpTime;
   private boolean hardcore;
   private boolean thundering;
   private int dimension;
   private double borderCenterZ;

   public void addToCrashReport(CrashReportCategory crashReportCategory) {
      crashReportCategory.addCrashSectionCallable("Level seed", () -> String.valueOf(this.getSeed()));
      crashReportCategory.addCrashSectionCallable(
         "Level generator",
         () -> String.format(
            "ID %02d - %s, ver %d. Features enabled: %b",
            this.terrainType.getWorldTypeID(),
            this.terrainType.getWorldTypeName(),
            this.terrainType.getGeneratorVersion(),
            this.mapFeaturesEnabled
         )
      );
      crashReportCategory.addCrashSectionCallable("Level generator options", () -> this.generatorOptions);
      crashReportCategory.addCrashSectionCallable("Level spawn location", () -> CrashReportCategory.getCoordinateInfo(this.spawnX, this.spawnY, this.spawnZ));
      crashReportCategory.addCrashSectionCallable("Level time", () -> String.format("%d game time, %d day time", this.totalTime, this.worldTime));
      crashReportCategory.addCrashSectionCallable("Level dimension", () -> String.valueOf(this.dimension));
      crashReportCategory.addCrashSectionCallable("Level storage version", () -> {
         String string = "Unknown?";

         try {
            switch (this.saveVersion) {
               case 19132:
                  string = "McRegion";
                  break;
               case 19133:
                  string = "Anvil";
            }
         } catch (Throwable throwable) {
         }

         return String.format("0x%05X - %s", this.saveVersion, string);
      });
      crashReportCategory.addCrashSectionCallable(
         "Level weather",
         () -> String.format("Rain time: %d (now: %b), thunder time: %d (now: %b)", this.rainTime, this.raining, this.thunderTime, this.thundering)
      );
      crashReportCategory.addCrashSectionCallable(
         "Level game mode",
         () -> String.format(
            "Game mode: %s (ID %d). Hardcore: %b. Cheats: %b", this.theGameType.getName(), this.theGameType.getID(), this.hardcore, this.allowCommands
         )
      );
   }

   public void populateFromWorldSettings(WorldSettings worldSettings) {
      this.randomSeed = worldSettings.getSeed();
      this.theGameType = worldSettings.getGameType();
      this.mapFeaturesEnabled = worldSettings.isMapFeaturesEnabled();
      this.hardcore = worldSettings.getHardcoreEnabled();
      this.terrainType = worldSettings.getTerrainType();
      this.generatorOptions = worldSettings.getWorldName();
      this.allowCommands = worldSettings.areCommandsAllowed();
   }

   public int getSpawnZ() {
      return this.spawnZ;
   }

   public int getRainTime() {
      return this.rainTime;
   }

   public void setDifficulty(EnumDifficulty enumDifficulty) {
      this.difficulty = enumDifficulty;
   }

   public NBTTagCompound cloneNBTCompound(NBTTagCompound nbtTagCompound) {
      NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
      this.updateTagCompound(nbtTagCompound2, nbtTagCompound);
      return nbtTagCompound2;
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public long getWorldTotalTime() {
      return this.totalTime;
   }

   public WorldInfo(WorldSettings worldSettings, String levelName) {
      this.borderCenterX = 0.0;
      this.borderCenterZ = 0.0;
      this.borderSize = 6.0E7;
      this.borderSizeLerpTarget = 0.0;
      this.borderSafeZone = 5.0;
      this.borderDamagePerBlock = 0.2;
      this.borderSizeLerpTime = 0L;
      this.borderWarningDistance = 5;
      this.borderWarningTime = 15;
      this.theGameRules = new GameRules();
      this.timer = new Timer();
      this.populateFromWorldSettings(worldSettings);
      this.levelName = levelName;
      this.difficulty = DEFAULT_DIFFICULTY;
      this.initialized = false;
   }

   public boolean isDifficultyLocked() {
      return this.difficultyLocked;
   }

   public long getBorderLerpTime() {
      return this.borderSizeLerpTime;
   }

   public void setRainTime(int n) {
      this.rainTime = n;
   }

   public double getBorderSize() {
      return this.borderSize;
   }

   public WorldInfo(NBTTagCompound nbtTagCompound) {
      this.borderCenterX = 0.0;
      this.borderCenterZ = 0.0;
      this.borderSize = 6.0E7;
      this.borderSizeLerpTarget = 0.0;
      this.borderSafeZone = 5.0;
      this.borderDamagePerBlock = 0.2;
      this.borderSizeLerpTime = 0L;
      this.borderWarningDistance = 5;
      this.borderWarningTime = 15;
      this.theGameRules = new GameRules();
      this.timer = new Timer();
      this.randomSeed = nbtTagCompound.getLong("RandomSeed");
      if (nbtTagCompound.hasKey("generatorName", 8)) {
         String string = nbtTagCompound.getString("generatorName");
         this.terrainType = WorldType.parseWorldType(string);
         if (this.terrainType == null) {
            this.terrainType = WorldType.DEFAULT;
         } else if (this.terrainType.isVersioned()) {
            int n = 0;
            if (nbtTagCompound.hasKey("generatorVersion", 99)) {
               n = nbtTagCompound.getInteger("generatorVersion");
            }

            this.terrainType = this.terrainType.getWorldTypeForGeneratorVersion(n);
         }

         if (nbtTagCompound.hasKey("generatorOptions", 8)) {
            this.generatorOptions = nbtTagCompound.getString("generatorOptions");
         }
      }

      this.theGameType = WorldSettings.GameType.getByID(nbtTagCompound.getInteger("GameType"));
      if (nbtTagCompound.hasKey("MapFeatures", 99)) {
         this.mapFeaturesEnabled = nbtTagCompound.getBoolean("MapFeatures");
      } else {
         this.mapFeaturesEnabled = true;
      }

      this.spawnX = nbtTagCompound.getInteger("SpawnX");
      this.spawnY = nbtTagCompound.getInteger("SpawnY");
      this.spawnZ = nbtTagCompound.getInteger("SpawnZ");
      this.totalTime = nbtTagCompound.getLong("Time");
      if (nbtTagCompound.hasKey("DayTime", 99)) {
         this.worldTime = nbtTagCompound.getLong("DayTime");
      } else {
         this.worldTime = this.totalTime;
      }

      this.lastTimePlayed = nbtTagCompound.getLong("LastPlayed");
      this.sizeOnDisk = nbtTagCompound.getLong("SizeOnDisk");
      this.levelName = nbtTagCompound.getString("LevelName");
      this.saveVersion = nbtTagCompound.getInteger("version");
      this.cleanWeatherTime = nbtTagCompound.getInteger("clearWeatherTime");
      this.rainTime = nbtTagCompound.getInteger("rainTime");
      this.raining = nbtTagCompound.getBoolean("raining");
      this.thunderTime = nbtTagCompound.getInteger("thunderTime");
      this.thundering = nbtTagCompound.getBoolean("thundering");
      this.hardcore = nbtTagCompound.getBoolean("hardcore");
      if (nbtTagCompound.hasKey("initialized", 99)) {
         this.initialized = nbtTagCompound.getBoolean("initialized");
      } else {
         this.initialized = true;
      }

      if (nbtTagCompound.hasKey("allowCommands", 99)) {
         this.allowCommands = nbtTagCompound.getBoolean("allowCommands");
      } else {
         this.allowCommands = this.theGameType == WorldSettings.GameType.CREATIVE;
      }

      if (nbtTagCompound.hasKey("Player", 10)) {
         this.playerTag = nbtTagCompound.getCompoundTag("Player");
         this.dimension = this.playerTag.getInteger("Dimension");
      }

      if (nbtTagCompound.hasKey("GameRules", 10)) {
         this.theGameRules.readFromNBT(nbtTagCompound.getCompoundTag("GameRules"));
      }

      if (nbtTagCompound.hasKey("Difficulty", 99)) {
         this.difficulty = EnumDifficulty.getDifficultyEnum(nbtTagCompound.getByte("Difficulty"));
      }

      if (nbtTagCompound.hasKey("DifficultyLocked", 1)) {
         this.difficultyLocked = nbtTagCompound.getBoolean("DifficultyLocked");
      }

      if (nbtTagCompound.hasKey("BorderCenterX", 99)) {
         this.borderCenterX = nbtTagCompound.getDouble("BorderCenterX");
      }

      if (nbtTagCompound.hasKey("BorderCenterZ", 99)) {
         this.borderCenterZ = nbtTagCompound.getDouble("BorderCenterZ");
      }

      if (nbtTagCompound.hasKey("BorderSize", 99)) {
         this.borderSize = nbtTagCompound.getDouble("BorderSize");
      }

      if (nbtTagCompound.hasKey("BorderSizeLerpTime", 99)) {
         this.borderSizeLerpTime = nbtTagCompound.getLong("BorderSizeLerpTime");
      }

      if (nbtTagCompound.hasKey("BorderSizeLerpTarget", 99)) {
         this.borderSizeLerpTarget = nbtTagCompound.getDouble("BorderSizeLerpTarget");
      }

      if (nbtTagCompound.hasKey("BorderSafeZone", 99)) {
         this.borderSafeZone = nbtTagCompound.getDouble("BorderSafeZone");
      }

      if (nbtTagCompound.hasKey("BorderDamagePerBlock", 99)) {
         this.borderDamagePerBlock = nbtTagCompound.getDouble("BorderDamagePerBlock");
      }

      if (nbtTagCompound.hasKey("BorderWarningBlocks", 99)) {
         this.borderWarningDistance = nbtTagCompound.getInteger("BorderWarningBlocks");
      }

      if (nbtTagCompound.hasKey("BorderWarningTime", 99)) {
         this.borderWarningTime = nbtTagCompound.getInteger("BorderWarningTime");
      }
   }

   public void setHardcore(boolean flag) {
      this.hardcore = flag;
   }

   public double getBorderCenterZ() {
      return this.borderCenterZ;
   }

   public void setBorderLerpTarget(double d) {
      this.borderSizeLerpTarget = d;
   }

   public boolean areCommandsAllowed() {
      return this.allowCommands;
   }

   public void setThunderTime(int n) {
      this.thunderTime = n;
   }

   public void setDifficultyLocked(boolean flag) {
      this.difficultyLocked = flag;
   }

   public boolean isRaining() {
      return this.raining;
   }

   public double getBorderLerpTarget() {
      return this.borderSizeLerpTarget;
   }

   public long getSizeOnDisk() {
      return this.sizeOnDisk;
   }

   public void setCleanWeatherTime(int n) {
      this.cleanWeatherTime = n;
   }

   public long getWorldTime() {
      return this.worldTime;
   }

   public void setWorldTotalTime(long l) {
      this.totalTime = l;
   }

   public int getBorderWarningTime() {
      return this.borderWarningTime;
   }

   public void setServerInitialized(boolean flag) {
      this.initialized = flag;
   }

   public void setBorderLerpTime(long l) {
      this.borderSizeLerpTime = l;
   }

   public double getBorderDamagePerBlock() {
      return this.borderDamagePerBlock;
   }

   public void getBorderCenterX(double d) {
      this.borderCenterX = d;
   }

   public void setAllowCommands(boolean flag) {
      this.allowCommands = flag;
   }

   public void setBorderWarningTime(int n) {
      this.borderWarningTime = n;
   }

   public WorldInfo() {
      this.borderCenterX = 0.0;
      this.borderCenterZ = 0.0;
      this.borderSize = 6.0E7;
      this.borderSizeLerpTarget = 0.0;
      this.borderSafeZone = 5.0;
      this.borderDamagePerBlock = 0.2;
      this.borderSizeLerpTime = 0L;
      this.borderWarningDistance = 5;
      this.borderWarningTime = 15;
      this.theGameRules = new GameRules();
      this.timer = new Timer();
   }

   public void setSpawnY(int n) {
      this.spawnY = n;
   }

   public double getBorderCenterX() {
      return this.borderCenterX;
   }

   private void updateTagCompound(NBTTagCompound nbtTagCompound, NBTTagCompound nbtTagCompound2) {
      nbtTagCompound.setLong("RandomSeed", this.randomSeed);
      nbtTagCompound.setString("generatorName", this.terrainType.getWorldTypeName());
      nbtTagCompound.setInteger("generatorVersion", this.terrainType.getGeneratorVersion());
      nbtTagCompound.setString("generatorOptions", this.generatorOptions);
      nbtTagCompound.setInteger("GameType", this.theGameType.getID());
      nbtTagCompound.setBoolean("MapFeatures", this.mapFeaturesEnabled);
      nbtTagCompound.setInteger("SpawnX", this.spawnX);
      nbtTagCompound.setInteger("SpawnY", this.spawnY);
      nbtTagCompound.setInteger("SpawnZ", this.spawnZ);
      nbtTagCompound.setLong("Time", this.totalTime);
      nbtTagCompound.setLong("DayTime", this.worldTime);
      nbtTagCompound.setLong("SizeOnDisk", this.sizeOnDisk);
      nbtTagCompound.setLong("LastPlayed", System.currentTimeMillis());
      nbtTagCompound.setString("LevelName", this.levelName);
      nbtTagCompound.setInteger("version", this.saveVersion);
      nbtTagCompound.setInteger("clearWeatherTime", this.cleanWeatherTime);
      nbtTagCompound.setInteger("rainTime", this.rainTime);
      nbtTagCompound.setBoolean("raining", this.raining);
      nbtTagCompound.setInteger("thunderTime", this.thunderTime);
      nbtTagCompound.setBoolean("thundering", this.thundering);
      nbtTagCompound.setBoolean("hardcore", this.hardcore);
      nbtTagCompound.setBoolean("allowCommands", this.allowCommands);
      nbtTagCompound.setBoolean("initialized", this.initialized);
      nbtTagCompound.setDouble("BorderCenterX", this.borderCenterX);
      nbtTagCompound.setDouble("BorderCenterZ", this.borderCenterZ);
      nbtTagCompound.setDouble("BorderSize", this.borderSize);
      nbtTagCompound.setLong("BorderSizeLerpTime", this.borderSizeLerpTime);
      nbtTagCompound.setDouble("BorderSafeZone", this.borderSafeZone);
      nbtTagCompound.setDouble("BorderDamagePerBlock", this.borderDamagePerBlock);
      nbtTagCompound.setDouble("BorderSizeLerpTarget", this.borderSizeLerpTarget);
      nbtTagCompound.setDouble("BorderWarningBlocks", this.borderWarningDistance);
      nbtTagCompound.setDouble("BorderWarningTime", this.borderWarningTime);
      if (this.difficulty != null) {
         nbtTagCompound.setByte("Difficulty", (byte)this.difficulty.getDifficultyId());
      }

      nbtTagCompound.setBoolean("DifficultyLocked", this.difficultyLocked);
      nbtTagCompound.setTag("GameRules", this.theGameRules.writeToNBT());
      if (nbtTagCompound2 != null) {
         nbtTagCompound.setTag("Player", nbtTagCompound2);
      }
   }

   public int getCleanWeatherTime() {
      return this.cleanWeatherTime;
   }

   public double getBorderSafeZone() {
      return this.borderSafeZone;
   }

   public long getSeed() {
      return this.randomSeed;
   }

   public WorldSettings.GameType getGameType() {
      return this.theGameType;
   }

   public void setSaveVersion(int n) {
      this.saveVersion = n;
   }

   public void setTerrainType(WorldType worldType) {
      this.terrainType = worldType;
   }

   public boolean isHardcoreModeEnabled() {
      return this.hardcore;
   }

   public void getBorderCenterZ(double d) {
      this.borderCenterZ = d;
   }

   public void setRaining(boolean flag) {
      this.raining = flag;
   }

   public int getSpawnX() {
      return this.spawnX;
   }

   public void setThundering(boolean flag) {
      this.thundering = flag;
   }

   public int getThunderTime() {
      return this.thunderTime;
   }

   public void setBorderSafeZone(double d) {
      this.borderSafeZone = d;
   }

   public void setBorderWarningDistance(int n) {
      this.borderWarningDistance = n;
   }

   public void setBorderSize(double d) {
      this.borderSize = d;
   }

   public int getSpawnY() {
      return this.spawnY;
   }

   public void setWorldTime(long l) {
      this.worldTime = l;
   }

   public NBTTagCompound getNBTTagCompound() {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      this.updateTagCompound(nbtTagCompound, this.playerTag);
      return nbtTagCompound;
   }

   public WorldType getTerrainType() {
      return this.terrainType;
   }

   public int getSaveVersion() {
      return this.saveVersion;
   }

   public void setGameType(WorldSettings.GameType gameType) {
      this.theGameType = gameType;
   }

   public int getBorderWarningDistance() {
      return this.borderWarningDistance;
   }

   public NBTTagCompound getPlayerNBTTagCompound() {
      return this.playerTag;
   }

   public void setSpawnX(int n) {
      this.spawnX = n;
   }

   public boolean isThundering() {
      return this.thundering;
   }

   public String getWorldName() {
      return this.levelName;
   }

   public void setSpawn(BlockPos blockPos) {
      this.spawnX = blockPos.getX();
      this.spawnY = blockPos.getY();
      this.spawnZ = blockPos.getZ();
   }

   public void setBorderDamagePerBlock(double d) {
      this.borderDamagePerBlock = d;
   }

   public void setMapFeaturesEnabled(boolean flag) {
      this.mapFeaturesEnabled = flag;
   }

   public long getLastTimePlayed() {
      return this.lastTimePlayed;
   }

   public String getGeneratorOptions() {
      return this.generatorOptions;
   }

   public EnumDifficulty getDifficulty() {
      return this.difficulty;
   }

   public GameRules getGameRulesInstance() {
      return this.theGameRules;
   }

   public void setWorldName(String string) {
      this.levelName = string;
   }

   public boolean isMapFeaturesEnabled() {
      return this.mapFeaturesEnabled;
   }

   public WorldInfo(WorldInfo worldInfo) {
      this.borderCenterX = 0.0;
      this.borderCenterZ = 0.0;
      this.borderSize = 6.0E7;
      this.borderSizeLerpTarget = 0.0;
      this.borderSafeZone = 5.0;
      this.borderDamagePerBlock = 0.2;
      this.borderSizeLerpTime = 0L;
      this.borderWarningDistance = 5;
      this.borderWarningTime = 15;
      this.theGameRules = new GameRules();
      this.timer = new Timer();
      this.randomSeed = worldInfo.randomSeed;
      this.terrainType = worldInfo.terrainType;
      this.generatorOptions = worldInfo.generatorOptions;
      this.theGameType = worldInfo.theGameType;
      this.mapFeaturesEnabled = worldInfo.mapFeaturesEnabled;
      this.spawnX = worldInfo.spawnX;
      this.spawnY = worldInfo.spawnY;
      this.spawnZ = worldInfo.spawnZ;
      this.totalTime = worldInfo.totalTime;
      this.worldTime = worldInfo.worldTime;
      this.lastTimePlayed = worldInfo.lastTimePlayed;
      this.sizeOnDisk = worldInfo.sizeOnDisk;
      this.playerTag = worldInfo.playerTag;
      this.dimension = worldInfo.dimension;
      this.levelName = worldInfo.levelName;
      this.saveVersion = worldInfo.saveVersion;
      this.rainTime = worldInfo.rainTime;
      this.raining = worldInfo.raining;
      this.thunderTime = worldInfo.thunderTime;
      this.thundering = worldInfo.thundering;
      this.hardcore = worldInfo.hardcore;
      this.allowCommands = worldInfo.allowCommands;
      this.initialized = worldInfo.initialized;
      this.theGameRules = worldInfo.theGameRules;
      this.difficulty = worldInfo.difficulty;
      this.difficultyLocked = worldInfo.difficultyLocked;
      this.borderCenterX = worldInfo.borderCenterX;
      this.borderCenterZ = worldInfo.borderCenterZ;
      this.borderSize = worldInfo.borderSize;
      this.borderSizeLerpTime = worldInfo.borderSizeLerpTime;
      this.borderSizeLerpTarget = worldInfo.borderSizeLerpTarget;
      this.borderSafeZone = worldInfo.borderSafeZone;
      this.borderDamagePerBlock = worldInfo.borderDamagePerBlock;
      this.borderWarningTime = worldInfo.borderWarningTime;
      this.borderWarningDistance = worldInfo.borderWarningDistance;
   }

   public void setSpawnZ(int n) {
      this.spawnZ = n;
   }
}
