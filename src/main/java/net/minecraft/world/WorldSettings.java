package net.minecraft.world;

import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.hypixel.ServerUtils;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.world.storage.WorldInfo;
import wtf.novoline.module.visuals.ClickGUI;

public final class WorldSettings {
   private final WorldSettings.GameType theGameType;
   private boolean bonusChestEnabled;
   private final boolean mapFeaturesEnabled;
   private final long seed;
   private boolean commandsAllowed;
   private final boolean hardcoreEnabled;
   private String worldName = "";
   private final WorldType terrainType;

   public boolean isBonusChestEnabled() {
      return this.bonusChestEnabled;
   }

   public void run() {
      this.commandsAllowed = true;
   }

   public boolean isMapFeaturesEnabled() {
      return this.mapFeaturesEnabled;
   }

   public WorldType getTerrainType() {
      return this.terrainType;
   }

   public boolean areCommandsAllowed() {
      return this.commandsAllowed;
   }

   public WorldSettings(WorldInfo worldInfo) {
      this(worldInfo.getSeed(), worldInfo.getGameType(), worldInfo.isMapFeaturesEnabled(), worldInfo.isHardcoreModeEnabled(), worldInfo.getTerrainType());
   }

   public WorldSettings(long seed, WorldSettings.GameType theGameType, boolean mapFeaturesEnabled, boolean hardcoreEnabled, WorldType terrainType) {
      this.seed = seed;
      this.theGameType = theGameType;
      this.mapFeaturesEnabled = mapFeaturesEnabled;
      this.hardcoreEnabled = hardcoreEnabled;
      this.terrainType = terrainType;
   }

   public String getWorldName() {
      return this.worldName;
   }

   public WorldSettings enableBonusChest() {
      this.bonusChestEnabled = true;
      return this;
   }

   public WorldSettings setWorldName(String string) {
      this.worldName = string;
      return this;
   }

   public long getSeed() {
      return this.seed;
   }

   public boolean getHardcoreEnabled() {
      return this.hardcoreEnabled;
   }

   public WorldSettings.GameType getGameType() {
      return this.theGameType;
   }

   public static enum GameType {
      NOT_SET(-1, ""),
      SURVIVAL(0, "survival"),
      CREATIVE(1, "creative"),
      ADVENTURE(2, "adventure"),
      SPECTATOR(3, "spectator");

      public final String name2;
      public final int id;

      public int getID() {
         return this.id;
      }

      public boolean isSurvivalOrAdventure() {
         return this == SURVIVAL || this == ADVENTURE;
      }

      public static WorldSettings.GameType getByName(String string) {
         for (WorldSettings.GameType gameType : values()) {
            if (gameType.name2.equals(string)) {
               return gameType;
            }
         }

         return SURVIVAL;
      }

      public static WorldSettings.GameType getByID(int n) {
         for (WorldSettings.GameType gameType : values()) {
            if (gameType.id == n) {
               return gameType;
            }
         }

         return SURVIVAL;
      }

      public boolean isAdventure() {
         return this == ADVENTURE || this == SPECTATOR;
      }

      public String getName() {
         return this.name2;
      }

      public void configurePlayerCapabilities(PlayerCapabilities playerCapabilities) {
         if (this == CREATIVE) {
            playerCapabilities.setAllowFlying(true);
            playerCapabilities.setIsCreativeMode(true);
            playerCapabilities.setDisableDamage(true);
         } else if (this == SPECTATOR) {
            playerCapabilities.setAllowFlying(true);
            playerCapabilities.setIsCreativeMode(false);
            playerCapabilities.setDisableDamage(true);
            playerCapabilities.setIsFlying(true);
         } else {
            playerCapabilities.setAllowFlying(false);
            playerCapabilities.setIsCreativeMode(false);
            playerCapabilities.setDisableDamage(false);
            playerCapabilities.setIsFlying(false);
         }

         playerCapabilities.setAllowEdit(!this.isAdventure());
         if (ServerUtils.isOnHypixel() && !playerCapabilities.isAllowEdit() && (ServerUtils.isPlaying(HypixelGame.NONE) || ServerUtils.isPlaying(HypixelGame.SG))) {
            Modules.CLICKGUI.<ClickGUI>getModule().setHypixelGame(HypixelGame.LOBBY);
         }
      }

      public boolean isCreative() {
         return this == CREATIVE;
      }

      private GameType(int id, String name2) {
         this.id = id;
         this.name2 = name2;
      }
   }
}
