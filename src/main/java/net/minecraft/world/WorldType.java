package net.minecraft.world;

public class WorldType {
   public static final WorldType[] worldTypes = new WorldType[16];
   public static final WorldType DEFAULT = new WorldType(0, "default", 1).setVersioned();
   public static final WorldType FLAT = new WorldType(1, "flat");
   public static final WorldType LARGE_BIOMES = new WorldType(2, "largeBiomes");
   public static final WorldType AMPLIFIED = new WorldType(3, "amplified").setNotificationData();
   public static final WorldType CUSTOMIZED = new WorldType(4, "customized");
   public static final WorldType DEBUG_WORLD = new WorldType(5, "debug_all_block_states");
   public static final WorldType DEFAULT_1_1 = new WorldType(8, "default_1_1", 0).setCanBeCreated(false);
   private final int generatorVersion;
   private boolean isWorldTypeVersioned;
   private final String worldType;
   private final int worldTypeId;
   private boolean canBeCreated;
   private boolean hasNotificationData;

   public boolean getCanBeCreated() {
      return this.canBeCreated;
   }

   public boolean showWorldInfoNotice() {
      return this.hasNotificationData;
   }

   public WorldType getWorldTypeForGeneratorVersion(int n) {
      return this == DEFAULT && n == 0 ? DEFAULT_1_1 : this;
   }

   public String getTranslatedInfo() {
      return this.getTranslateName() + ".info";
   }

   public String getTranslateName() {
      return "generator." + this.worldType;
   }

   public int getWorldTypeID() {
      return this.worldTypeId;
   }

   private WorldType(int n, String worldType) {
      this(n, worldType, 0);
   }

   public boolean isVersioned() {
      return this.isWorldTypeVersioned;
   }

   private WorldType setCanBeCreated(boolean flag) {
      this.canBeCreated = flag;
      return this;
   }

   private WorldType setNotificationData() {
      this.hasNotificationData = true;
      return this;
   }

   public static WorldType parseWorldType(String string) {
      for (WorldType worldType : worldTypes) {
         if (worldType != null && worldType.worldType.equalsIgnoreCase(string)) {
            return worldType;
         }
      }

      return null;
   }

   private WorldType(int n, String worldType, int generatorVersion) {
      this.worldType = worldType;
      this.generatorVersion = generatorVersion;
      this.canBeCreated = true;
      this.worldTypeId = n;
      worldTypes[n] = this;
   }

   private WorldType setVersioned() {
      this.isWorldTypeVersioned = true;
      return this;
   }

   public String getWorldTypeName() {
      return this.worldType;
   }

   public int getGeneratorVersion() {
      return this.generatorVersion;
   }
}
