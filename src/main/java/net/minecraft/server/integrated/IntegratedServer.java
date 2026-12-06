package net.minecraft.server.integrated;

import net.optifine.WorldServerOF;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Futures;
import java.io.File;
import java.io.IOException;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ThreadLanServerPing;
import net.minecraft.command.ServerCommandManager;
import net.minecraft.crash.CrashReport;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.CryptManager;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.Util;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldManager;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldServerMulti;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.demo.DemoWorldServer;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import net.optifine.reflect.Reflector;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class IntegratedServer extends MinecraftServer {
   private static final Logger logger = LogManager.getLogger();
   private boolean isPublic;
   private final Minecraft mc;
   private boolean isGamePaused;
   private final WorldSettings theWorldSettings;
   private ThreadLanServerPing lanServerPing;

   @Override
   public void finalTick(CrashReport crashReport) {
      this.mc.crashed(crashReport);
   }

   @Override
   public CrashReport addServerInfoToCrashReport(CrashReport crashReport) {
      crashReport = super.addServerInfoToCrashReport(crashReport);
      crashReport.getCategory().addCrashSectionCallable("Type", new Callable<String>() {
         public String call() {
            return "Integrated Server (map_client.txt)";
         }
      });
      crashReport.getCategory()
         .addCrashSectionCallable(
            "Is Modded",
            new Callable<String>() {
               public String call() {
                  String string = "vanilla";
                  if (!string.equals("vanilla")) {
                     return "Definitely; Client brand changed to '" + string + "'";
                  } else {
                     string = IntegratedServer.this.getServerModName();
                     return !string.equals("vanilla")
                        ? "Definitely; Server brand changed to '" + string + "'"
                        : (
                           Minecraft.class.getSigners() == null
                              ? "Very likely; Jar signature invalidated"
                              : "Probably not. Jar signature remains and both client + server brands are untouched."
                        );
                  }
               }
            }
         );
      return crashReport;
   }

   @Override
   public void loadAllWorlds(String string, String string2, long l, WorldType worldType, String string3) {
      this.convertMapIfNeeded(string);
      ISaveHandler iSaveHandler = this.getActiveAnvilConverter().getSaveLoader(string, true);
      this.setResourcePackFromWorld(this.getFolderName(), iSaveHandler);
      WorldInfo worldInfo = iSaveHandler.loadWorldInfo();
      if (Reflector.reflectorClass52.isActive()) {
         WorldServer worldServer = this.isDemo()
            ? (WorldServer)new DemoWorldServer(this, iSaveHandler, worldInfo, 0, this.theProfiler).init()
            : (WorldServer)new WorldServerOF(this, iSaveHandler, worldInfo, 0, this.theProfiler).init();
         worldServer.initialize(this.theWorldSettings);
         Integer[] integerArray = (Integer[])Reflector.createObject2(Reflector.reflectorMethod4);
         int n = integerArray.length;

         for (int i = 0; i < n; i++) {
            int n2 = integerArray[i];
            WorldServer worldServer2 = n2 == 0 ? worldServer : (WorldServer)new WorldServerMulti(this, iSaveHandler, n2, worldServer, this.theProfiler).init();
            worldServer2.addWorldAccess(new WorldManager(this, worldServer2));
            if (!this.isSinglePlayer()) {
               worldServer2.getWorldInfo().setGameType(this.getGameType());
            }

            if (Reflector.reflectorClass112.isActive()) {
               Reflector.checkReflectorConstructor(Reflector.reflectorConstructor14, worldServer2);
            }
         }

         this.getConfigurationManager().setPlayerManager(new WorldServer[]{worldServer});
         if (worldServer.getWorldInfo().getDifficulty() == null) {
            this.setDifficultyForAllWorlds(this.mc.gameSettings.difficulty);
         }
      } else {
         this.worldServers = new WorldServer[3];
         this.timeOfLastDimensionTick = new long[this.worldServers.length][100];
         this.setResourcePackFromWorld(this.getFolderName(), iSaveHandler);
         if (worldInfo == null) {
            worldInfo = new WorldInfo(this.theWorldSettings, string2);
         } else {
            worldInfo.setWorldName(string2);
         }

         for (int j = 0; j < this.worldServers.length; j++) {
            int n3 = 0;
            if (j == 1) {
               n3 = -1;
            }

            if (j == 2) {
               n3 = 1;
            }

            if (j == 0) {
               if (this.isDemo()) {
                  this.worldServers[j] = (WorldServer)new DemoWorldServer(this, iSaveHandler, worldInfo, n3, this.theProfiler).init();
               } else {
                  this.worldServers[j] = (WorldServer)new WorldServerOF(this, iSaveHandler, worldInfo, n3, this.theProfiler).init();
               }

               this.worldServers[j].initialize(this.theWorldSettings);
            } else {
               this.worldServers[j] = (WorldServer)new WorldServerMulti(this, iSaveHandler, n3, this.worldServers[0], this.theProfiler).init();
            }

            this.worldServers[j].addWorldAccess(new WorldManager(this, this.worldServers[j]));
         }

         this.getConfigurationManager().setPlayerManager(this.worldServers);
         if (this.worldServers[0].getWorldInfo().getDifficulty() == null) {
            this.setDifficultyForAllWorlds(this.mc.gameSettings.difficulty);
         }
      }

      this.initialWorldChunkLoad();
   }

   @Override
   public boolean startServer() {
      logger.info("Starting integrated minecraft server version 1.8.8");
      this.setOnlineMode(true);
      this.setCanSpawnAnimals(true);
      this.setCanSpawnNPCs(true);
      this.setAllowPvp(true);
      this.setAllowFlight(true);
      logger.info("Generating keypair");
      this.setKeyPair(CryptManager.generateKeyPair());
      if (Reflector.reflectorMethod15.isActive()) {
         Object object = Reflector.createObject2(Reflector.reflectorMethod17);
         if (!Reflector.checkObject(object, Reflector.reflectorMethod15, this)) {
            return false;
         }
      }

      this.loadAllWorlds(
         this.getFolderName(),
         this.getWorldName(),
         this.theWorldSettings.getSeed(),
         this.theWorldSettings.getTerrainType(),
         this.theWorldSettings.getWorldName()
      );
      this.setMOTD(this.getServerOwner() + " - " + this.worldServers[0].getWorldInfo().getWorldName());
      if (Reflector.reflectorMethod16.isActive()) {
         Object object2 = Reflector.createObject2(Reflector.reflectorMethod17);
         if (Reflector.reflectorMethod16.getType() == boolean.class) {
            return Reflector.checkObject(object2, Reflector.reflectorMethod16, this);
         }

         Reflector.handleObject(object2, Reflector.reflectorMethod16, this);
      }

      return true;
   }

   @Override
   public void setDifficultyForAllWorlds(EnumDifficulty enumDifficulty) {
      super.setDifficultyForAllWorlds(enumDifficulty);
      if (this.mc.theWorld != null) {
         this.mc.theWorld.getWorldInfo().setDifficulty(enumDifficulty);
      }
   }

   @Override
   public void stopServer() {
      super.stopServer();
      if (this.lanServerPing != null) {
         this.lanServerPing.interrupt();
         this.lanServerPing = null;
      }
   }

   @Override
   public boolean shouldBroadcastConsoleToOps() {
      return true;
   }

   @Override
   public boolean isSnooperEnabled() {
      return Minecraft.getMinecraft().isSnooperEnabled();
   }

   @Override
   public boolean isDedicatedServer() {
      return false;
   }

   @Override
   public void addServerStatsToSnooper(PlayerUsageSnooper playerUsageSnooper) {
      super.addServerStatsToSnooper(playerUsageSnooper);
      playerUsageSnooper.addClientStat("snooper_partner", this.mc.getPlayerUsageSnooper().getUniqueID());
   }

   @Override
   public void tick() {
      boolean flag = this.isGamePaused;
      this.isGamePaused = Minecraft.getMinecraft().getNetHandler() != null && Minecraft.getMinecraft().isGamePaused();
      if (!flag && this.isGamePaused) {
         logger.info("Saving and pausing game...");
         this.getConfigurationManager().saveAllPlayerData();
         this.saveAllWorlds(false);
      }

      if (this.isGamePaused) {
         Queue queue = this.futureTaskQueue;
         synchronized (this.futureTaskQueue) {
            while (!this.futureTaskQueue.isEmpty()) {
               Util.handleFutureTask((FutureTask)this.futureTaskQueue.poll(), logger);
            }
         }
      } else {
         super.tick();
         if (this.mc.gameSettings.renderDistanceChunks != this.getConfigurationManager().getViewDistance()) {
            logger.info("Changing view distance to {}, from {}", this.mc.gameSettings.renderDistanceChunks, this.getConfigurationManager().getViewDistance());
            this.getConfigurationManager().setViewDistance(this.mc.gameSettings.renderDistanceChunks);
         }

         if (this.mc.theWorld != null) {
            WorldInfo worldInfo = this.worldServers[0].getWorldInfo();
            WorldInfo worldInfo2 = this.mc.theWorld.getWorldInfo();
            if (!worldInfo.isDifficultyLocked() && worldInfo2.getDifficulty() != worldInfo.getDifficulty()) {
               logger.info("Changing difficulty to {}, from {}", worldInfo2.getDifficulty(), worldInfo.getDifficulty());
               this.setDifficultyForAllWorlds(worldInfo2.getDifficulty());
            } else if (worldInfo2.isDifficultyLocked() && !worldInfo.isDifficultyLocked()) {
               logger.info("Locking difficulty to {}", worldInfo2.getDifficulty());

               for (WorldServer worldServer : this.worldServers) {
                  if (worldServer != null) {
                     worldServer.getWorldInfo().setDifficultyLocked(true);
                  }
               }
            }
         }
      }
   }

   @Override
   public WorldSettings.GameType getGameType() {
      return this.theWorldSettings.getGameType();
   }

   @Override
   public void setGameType(WorldSettings.GameType gameType) {
      this.getConfigurationManager().setGameType(gameType);
   }

   @Override
   public EnumDifficulty getDifficulty() {
      return this.mc.theWorld == null ? this.mc.gameSettings.difficulty : this.mc.theWorld.getWorldInfo().getDifficulty();
   }

   @Override
   public boolean isCommandBlockEnabled() {
      return true;
   }

   @Override
   public boolean isHardcore() {
      return this.theWorldSettings.getHardcoreEnabled();
   }

   @Override
   public boolean shouldBroadcastRconToOps() {
      return true;
   }

   @Override
   public boolean shouldUseNativeTransport() {
      return false;
   }

   public IntegratedServer(Minecraft minecraft, String string, String string2, WorldSettings worldSettings) {
      super(new File(minecraft.mcDataDir, "saves"), minecraft.getProxy(), new File(minecraft.mcDataDir, MinecraftServer.USER_CACHE_FILE.getName()));
      this.setServerOwner(minecraft.getSession().getUsername());
      this.setFolderName(string);
      this.setWorldName(string2);
      this.setDemo(minecraft.isDemo());
      this.canCreateBonusChest(worldSettings.isBonusChestEnabled());
      this.setBuildLimit(256);
      this.setConfigManager(new IntegratedPlayerList(this));
      this.mc = minecraft;
      this.theWorldSettings = this.isDemo() ? DemoWorldServer.demoWorldSettings : worldSettings;
   }

   @Override
   public void initiateShutdown() {
      Futures.getUnchecked(this.addScheduledTask(new Runnable() {
         public void run() {
            for (EntityPlayerMP entityPlayerMP : Lists.newArrayList(IntegratedServer.this.getConfigurationManager().getPlayerList())) {
               IntegratedServer.this.getConfigurationManager().playerLoggedOut(entityPlayerMP);
            }
         }
      }));
      super.initiateShutdown();
      if (this.lanServerPing != null) {
         this.lanServerPing.interrupt();
         this.lanServerPing = null;
      }
   }

   @Override
   public int getOpPermissionLevel() {
      return 4;
   }

   public boolean getPublic() {
      return this.isPublic;
   }

   public void setStaticInstance() {
      this.setInstance();
   }

   public IntegratedServer(Minecraft minecraft) {
      super(minecraft.getProxy(), new File(minecraft.mcDataDir, MinecraftServer.USER_CACHE_FILE.getName()));
      this.mc = minecraft;
      this.theWorldSettings = null;
   }

   @Override
   public File getDataDirectory() {
      return this.mc.mcDataDir;
   }

   @Override
   public ServerCommandManager createNewCommandManager() {
      return new IntegratedServerCommandManager();
   }

   @Override
   public String shareToLAN(WorldSettings.GameType gameType, boolean flag) {
      try {
         int n = -1;

         try {
            n = HttpUtil.getSuitableLanPort();
         } catch (IOException ioException) {
         }

         if (n <= 0) {
            n = 25564;
         }

         this.getNetworkSystem().addLanEndpoint(null, n);
         logger.info("Started on " + n);
         this.isPublic = true;
         this.lanServerPing = new ThreadLanServerPing(this.getMOTD(), n + "");
         this.lanServerPing.start();
         this.getConfigurationManager().setGameType(gameType);
         this.getConfigurationManager().setCommandsAllowedForAll(flag);
         return n + "";
      } catch (IOException ioException2) {
         return null;
      }
   }

   @Override
   public boolean canStructuresSpawn() {
      return false;
   }
}
