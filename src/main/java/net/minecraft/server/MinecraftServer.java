/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import wtf.novoline.utils.Vec3d;
import wtf.novoline.Novoline;
import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.net.Proxy;
import java.security.KeyPair;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import javax.imageio.ImageIO;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.ServerCommandManager;
import net.minecraft.crash.CrashReport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.NetworkSystem;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.profiler.IPlayerUsage;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.management.PlayerProfileCache;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.IThreadListener;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Util;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.World;
import net.minecraft.world.WorldManager;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldServerMulti;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.storage.AnvilSaveConverter;
import net.minecraft.world.demo.DemoWorldServer;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class MinecraftServer
implements Runnable,
ICommandSender,
IThreadListener,
IPlayerUsage {
    private static final Logger logger2 = LogManager.getLogger();
    public static final File USER_CACHE_FILE = new File("usercache.json");
    private KeyPair serverKeyPair;
    private boolean canSpawnNPCs;
    public final long[] tickTimeArray;
    private boolean serverIsRunning;
    private long timeOfLastWarning;
    private String motd;
    private final int serverPort = -1;
    private final GameProfileRepository profileRepo;
    private String resourcePackUrl = "";
    private final PlayerUsageSnooper usageSnooper = new PlayerUsageSnooper("server", this, System.currentTimeMillis());
    private final NetworkSystem networkSystem;
    private boolean enableBonusChest;
    private int tickCounter;
    public final Profiler theProfiler;
    private static MinecraftServer mcServer;
    private boolean pvpEnabled;
    private boolean serverRunning = true;
    private Thread serverThread;
    private final Random random;
    private String folderName;
    private int maxPlayerIdleMinutes = 0;
    private final ServerStatusResponse statusResponse;
    private boolean worldIsBeingDeleted;
    public final Queue<FutureTask<?>> futureTaskQueue;
    private final ISaveFormat anvilConverterForAnvilFile;
    private final YggdrasilAuthenticationService authService;
    private boolean isDemo;
    private boolean canSpawnAnimals;
    private final MinecraftSessionService sessionService;
    public final ICommandManager commandManager;
    private String serverOwner;
    private boolean serverStopped;
    private final List<ITickable> playersOnline = Lists.newArrayList();
    private int buildLimit;
    private long currentTime;
    public String currentTask;
    public WorldServer[] worldServers;
    public final Proxy serverProxy;
    private boolean onlineMode;
    private long nanoTimeSinceStatusRefresh = 0L;
    public int percentDone;
    private boolean isGamemodeForced;
    private boolean startProfiling;
    private boolean allowFlight;
    public long[][] timeOfLastDimensionTick;
    private String resourcePackHash = "";
    private String worldName;
    private final PlayerProfileCache profileCache;
    private ServerConfigurationManager serverConfigManager;
    private String userMessage;
    private final File anvilFile;

    public ServerConfigurationManager getConfigurationManager() {
        return this.serverConfigManager;
    }

    public static Logger createLogger() {
        return logger2;
    }

    public ICommandManager getCommandManager() {
        return this.commandManager;
    }

    @Override
    public IChatComponent getDisplayName() {
        return new ChatComponentText(this.getName());
    }

    public boolean isSinglePlayer() {
        return this.serverOwner != null;
    }

    public void setInstance() {
        mcServer = this;
    }

    public void initiateShutdown() {
        this.serverRunning = false;
    }

    public int getMaxPlayers() {
        return this.serverConfigManager.getMaxPlayers();
    }

    public MinecraftServer(File file, Proxy proxy, File file2) {
        this.theProfiler = new Profiler();
        this.statusResponse = new ServerStatusResponse();
        this.random = new Random();
        this.tickTimeArray = new long[100];
        this.futureTaskQueue = Queues.newArrayDeque();
        this.currentTime = System.currentTimeMillis();
        this.serverProxy = proxy;
        mcServer = this;
        this.anvilFile = file;
        this.networkSystem = new NetworkSystem(this);
        this.profileCache = new PlayerProfileCache(this, file2);
        this.commandManager = this.createNewCommandManager();
        this.anvilConverterForAnvilFile = new AnvilSaveConverter(file);
        this.authService = new YggdrasilAuthenticationService(proxy, UUID.randomUUID().toString());
        this.sessionService = this.authService.createMinecraftSessionService();
        this.profileRepo = this.authService.createProfileRepository();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void addFaviconToStatusResponse(ServerStatusResponse serverStatusResponse) {
        File file = this.getFile("server-icon.png");
        if (file.isFile()) {
            ByteBuf byteBuf = Unpooled.buffer();
            try {
                BufferedImage bufferedImage = ImageIO.read(file);
                Validate.validState(bufferedImage.getWidth() == 64, "Must be 64 pixels wide", new Object[0]);
                Validate.validState(bufferedImage.getHeight() == 64, "Must be 64 pixels high", new Object[0]);
                ImageIO.write((RenderedImage)bufferedImage, "PNG", new ByteBufOutputStream(byteBuf));
                ByteBuf byteBuf2 = Base64.encode(byteBuf);
                serverStatusResponse.setFavicon("data:image/png;base64," + byteBuf2.toString(Charsets.UTF_8));
            }
            catch (Exception exception) {
                logger2.error("Couldn't load server icon", (Throwable)exception);
            }
            finally {
                byteBuf.release();
            }
        }
    }

    public void enableProfiling() {
        this.startProfiling = true;
    }

    public int getCurrentPlayerCount() {
        return this.serverConfigManager.getCurrentPlayerCount();
    }

    public void setCanSpawnNPCs(boolean bl) {
        this.canSpawnNPCs = bl;
    }

    public boolean isServerStopped() {
        return this.serverStopped;
    }

    public static ServerConfigurationManager serverConfigManagerOf(MinecraftServer minecraftServer) {
        return minecraftServer.serverConfigManager;
    }

    public String[] getAllUsernames() {
        return this.serverConfigManager.getAllUsernames();
    }

    public void deleteWorldAndStopServer() {
        this.worldIsBeingDeleted = true;
        this.getActiveAnvilConverter().flushCache();
        for (WorldServer worldServer : this.worldServers) {
            if (worldServer == null) continue;
            worldServer.flush();
        }
        this.getActiveAnvilConverter().deleteWorldDirectory(this.worldServers[0].getSaveHandler().getWorldDirectoryName());
        this.initiateShutdown();
    }

    public boolean isServerRunning() {
        return this.serverRunning;
    }

    public MinecraftSessionService getMinecraftSessionService() {
        return this.sessionService;
    }

    public Entity getEntityFromUuid(UUID uUID) {
        for (WorldServer worldServer : this.worldServers) {
            Entity entity;
            if (worldServer == null || (entity = worldServer.getEntityFromUuid(uUID)) == null) continue;
            return entity;
        }
        return null;
    }

    public boolean getForceGamemode() {
        return this.isGamemodeForced;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void run() {
        try {
            if (this.startServer()) {
                this.currentTime = System.currentTimeMillis();
                long l = 0L;
                this.statusResponse.setServerDescription(new ChatComponentText(this.motd));
                this.statusResponse.setProtocolVersionInfo(new ServerStatusResponse.MinecraftProtocolVersionIdentifier("1.8.8", 47));
                this.addFaviconToStatusResponse(this.statusResponse);
                while (this.serverRunning) {
                    long l2 = System.currentTimeMillis();
                    long l3 = l2 - this.currentTime;
                    if (l3 > 2000L && this.currentTime - this.timeOfLastWarning >= 15000L) {
                        logger2.warn("Can't keep up! Did the system time change, or is the server overloaded? Running {}ms behind, skipping {} tick(s)", l3, l3 / 50L);
                        l3 = 2000L;
                        this.timeOfLastWarning = this.currentTime;
                    }
                    if (l3 < 0L) {
                        logger2.warn("Time ran backwards! Did the system time change?");
                        l3 = 0L;
                    }
                    l += l3;
                    this.currentTime = l2;
                    if (this.worldServers[0].areAllPlayersAsleep()) {
                        this.tick();
                        l = 0L;
                    } else {
                        while (l > 50L) {
                            l -= 50L;
                            this.tick();
                        }
                    }
                    Thread.sleep(Math.max(1L, 50L - l));
                    this.serverIsRunning = true;
                }
            } else {
                this.finalTick(null);
            }
        }
        catch (Throwable throwable) {
            logger2.error("Encountered an unexpected exception", throwable);
            CrashReport crashReport = throwable instanceof ReportedException ? this.addServerInfoToCrashReport(((ReportedException)throwable).getCrashReport()) : this.addServerInfoToCrashReport(new CrashReport("Exception in server tick loop", throwable));
            File file = new File(new File(this.getDataDirectory(), "crash-reports"), "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-server.txt");
            if (crashReport.saveToFile(file)) {
                logger2.error("This crash report has been saved to: " + file.getAbsolutePath());
            } else {
                logger2.error("We were unable to save this crash report to disk.");
            }
            this.finalTick(crashReport);
        }
        finally {
            try {
                this.serverStopped = true;
                this.stopServer();
            }
            catch (Throwable throwable) {
                logger2.error("Exception stopping the server", throwable);
            }
            finally {
                this.systemExitNow();
            }
        }
    }

    @Override
    public String getName() {
        return "Server";
    }

    public WorldServer worldServerForDimension(int n) {
        return n == -1 ? this.worldServers[1] : (n == 1 ? this.worldServers[2] : this.worldServers[0]);
    }

    public abstract boolean isDedicatedServer();

    public boolean isBlockProtected(World world, BlockPos blockPos, EntityPlayer entityPlayer) {
        return false;
    }

    @Override
    public void addChatMessage(IChatComponent iChatComponent) {
        logger2.info(iChatComponent.getUnformattedText());
    }

    public String getWorldName() {
        return this.worldName;
    }

    public boolean allowSpawnMonsters() {
        return true;
    }

    public MinecraftServer(Proxy proxy, File file) {
        this.theProfiler = new Profiler();
        this.statusResponse = new ServerStatusResponse();
        this.random = new Random();
        this.tickTimeArray = new long[100];
        this.futureTaskQueue = Queues.newArrayDeque();
        this.currentTime = System.currentTimeMillis();
        this.serverProxy = proxy;
        mcServer = this;
        this.anvilFile = null;
        this.networkSystem = null;
        this.profileCache = new PlayerProfileCache(this, file);
        this.commandManager = null;
        this.anvilConverterForAnvilFile = null;
        this.authService = new YggdrasilAuthenticationService(proxy, UUID.randomUUID().toString());
        this.sessionService = this.authService.createMinecraftSessionService();
        this.profileRepo = this.authService.createProfileRepository();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public <V> ListenableFuture<V> callFromMainThread(Callable<V> callable) {
        Validate.notNull(callable);
        if (!this.isCallingFromMinecraftThread() && !this.isServerStopped()) {
            ListenableFutureTask<V> listenableFutureTask = ListenableFutureTask.create(callable);
            Queue<FutureTask<?>> queue = this.futureTaskQueue;
            synchronized (queue) {
                this.futureTaskQueue.add(listenableFutureTask);
                return listenableFutureTask;
            }
        }
        try {
            return Futures.immediateFuture(callable.call());
        }
        catch (Exception exception) {
            return Futures.immediateFailedCheckedFuture(exception);
        }
    }

    public void outputPercentRemaining(String string, int n) {
        this.currentTask = string;
        this.percentDone = n;
        logger2.info(string + ": " + n + "%");
    }

    public void setDemo(boolean bl) {
        this.isDemo = bl;
    }

    public Proxy getServerProxy() {
        return this.serverProxy;
    }

    public void setCanSpawnAnimals(boolean bl) {
        this.canSpawnAnimals = bl;
    }

    public CrashReport addServerInfoToCrashReport(CrashReport crashReport) {
        crashReport.getCategory().addCrashSectionCallable("Profiler Position", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return MinecraftServer.this.theProfiler.profilingEnabled ? MinecraftServer.this.theProfiler.getNameOfLastSection() : "N/A (disabled)";
            }
        });
        if (this.serverConfigManager != null) {
            crashReport.getCategory().addCrashSectionCallable("Player Count", new Callable<String>(){

                @Override
                public String call() {
                    return MinecraftServer.serverConfigManagerOf(MinecraftServer.this).getCurrentPlayerCount() + " / " + MinecraftServer.serverConfigManagerOf(MinecraftServer.this).getMaxPlayers() + "; " + MinecraftServer.serverConfigManagerOf(MinecraftServer.this).getPlayerList();
                }
            });
        }
        return crashReport;
    }

    public abstract boolean canStructuresSpawn();

    @Override
    public void addServerStatsToSnooper(PlayerUsageSnooper playerUsageSnooper) {
        playerUsageSnooper.addClientStat("whitelist_enabled", Boolean.FALSE);
        playerUsageSnooper.addClientStat("whitelist_count", 0);
        if (this.serverConfigManager != null) {
            playerUsageSnooper.addClientStat("players_current", this.getCurrentPlayerCount());
            playerUsageSnooper.addClientStat("players_max", this.getMaxPlayers());
            playerUsageSnooper.addClientStat("players_seen", this.serverConfigManager.getAvailablePlayerDat().length);
        }
        playerUsageSnooper.addClientStat("uses_auth", this.onlineMode);
        playerUsageSnooper.addClientStat("gui_state", this.getGuiEnabled() ? "enabled" : "disabled");
        playerUsageSnooper.addClientStat("run_time", (System.currentTimeMillis() - playerUsageSnooper.getMinecraftStartTimeMillis()) / 60L * 1000L);
        playerUsageSnooper.addClientStat("avg_tick_ms", (int)(MathHelper.average(this.tickTimeArray) * 1.0E-6));
        int n = 0;
        if (this.worldServers != null) {
            for (WorldServer worldServer : this.worldServers) {
                if (worldServer == null) continue;
                WorldServer worldServer2 = worldServer;
                WorldInfo worldInfo = worldServer2.getWorldInfo();
                playerUsageSnooper.addClientStat("world[" + n + "][dimension]", worldServer2.provider.getDimensionId());
                playerUsageSnooper.addClientStat("world[" + n + "][mode]", (Object)worldInfo.getGameType());
                playerUsageSnooper.addClientStat("world[" + n + "][difficulty]", (Object)worldServer2.getDifficulty());
                playerUsageSnooper.addClientStat("world[" + n + "][hardcore]", worldInfo.isHardcoreModeEnabled());
                playerUsageSnooper.addClientStat("world[" + n + "][generator_name]", worldInfo.getTerrainType().getWorldTypeName());
                playerUsageSnooper.addClientStat("world[" + n + "][generator_version]", worldInfo.getTerrainType().getGeneratorVersion());
                playerUsageSnooper.addClientStat("world[" + n + "][height]", this.buildLimit);
                playerUsageSnooper.addClientStat("world[" + n + "][chunks_loaded]", worldServer2.getChunkProvider().getLoadedChunkCount());
                ++n;
            }
        }
        playerUsageSnooper.addClientStat("worlds", n);
    }

    public synchronized void setUserMessage(String string) {
        this.userMessage = string;
    }

    public void tick() {
        long l = System.nanoTime();
        ++this.tickCounter;
        if (this.startProfiling) {
            this.startProfiling = false;
            this.theProfiler.profilingEnabled = true;
            this.theProfiler.clearProfiling();
        }
        this.theProfiler.startSection("root");
        this.updateTimeLightAndEntities();
        if (l - this.nanoTimeSinceStatusRefresh >= 5000000000L) {
            this.nanoTimeSinceStatusRefresh = l;
            this.statusResponse.setPlayerCountData(new ServerStatusResponse.PlayerCountData(this.getMaxPlayers(), this.getCurrentPlayerCount()));
            GameProfile[] gameProfileArray = new GameProfile[Math.min(this.getCurrentPlayerCount(), 12)];
            int n = MathHelper.getRandomIntegerInRange(this.random, 0, this.getCurrentPlayerCount() - gameProfileArray.length);
            for (int i = 0; i < gameProfileArray.length; ++i) {
                gameProfileArray[i] = this.serverConfigManager.getPlayerList().get(n + i).getGameProfile();
            }
            Collections.shuffle(Arrays.asList(gameProfileArray));
            this.statusResponse.getPlayerCountData().setPlayers(gameProfileArray);
        }
        if (this.tickCounter % 900 == 0) {
            this.theProfiler.startSection("save");
            this.serverConfigManager.saveAllPlayerData();
            this.saveAllWorlds(true);
            this.theProfiler.endSection();
        }
        this.theProfiler.startSection("tallying");
        this.tickTimeArray[this.tickCounter % 100] = System.nanoTime() - l;
        this.theProfiler.endSection();
        this.theProfiler.startSection("snooper");
        if (!this.usageSnooper.isSnooperRunning() && this.tickCounter > 100) {
            this.usageSnooper.startSnooper();
        }
        if (this.tickCounter % 6000 == 0) {
            this.usageSnooper.addMemoryStatsToSnooper();
        }
        this.theProfiler.endSection();
        this.theProfiler.endSection();
    }

    public void logWarning(String string) {
        logger2.warn(string);
    }

    @Override
    public World getEntityWorld() {
        return this.worldServers[0];
    }

    public int getSpawnProtectionSize() {
        return 16;
    }

    public int getMaxWorldSize() {
        return 29999984;
    }

    public boolean getAllowNether() {
        return true;
    }

    public abstract boolean isCommandBlockEnabled();

    public void refreshStatusNextTick() {
        this.nanoTimeSinceStatusRefresh = 0L;
    }

    public abstract EnumDifficulty getDifficulty();

    public String getServerModName() {
        return "vanilla";
    }

    public static MinecraftServer getServer() {
        return mcServer;
    }

    public void setDifficultyForAllWorlds(EnumDifficulty enumDifficulty) {
        for (WorldServer worldServer : this.worldServers) {
            if (worldServer == null) continue;
            if (worldServer.getWorldInfo().isHardcoreModeEnabled()) {
                worldServer.getWorldInfo().setDifficulty(EnumDifficulty.HARD);
                worldServer.setAllowedSpawnTypes(true, true);
                continue;
            }
            if (this.isSinglePlayer()) {
                worldServer.getWorldInfo().setDifficulty(enumDifficulty);
                worldServer.setAllowedSpawnTypes(worldServer.getDifficulty() != EnumDifficulty.PEACEFUL, true);
                continue;
            }
            worldServer.getWorldInfo().setDifficulty(enumDifficulty);
            worldServer.setAllowedSpawnTypes(this.allowSpawnMonsters(), this.canSpawnAnimals);
        }
    }

    public void loadAllWorlds(String string, String string2, long l, WorldType worldType, String string3) {
        WorldSettings worldSettings;
        this.convertMapIfNeeded(string);
        this.setUserMessage("menu.loadingLevel");
        this.worldServers = new WorldServer[3];
        this.timeOfLastDimensionTick = new long[this.worldServers.length][100];
        ISaveHandler iSaveHandler = this.anvilConverterForAnvilFile.getSaveLoader(string, true);
        this.setResourcePackFromWorld(this.getFolderName(), iSaveHandler);
        WorldInfo worldInfo = iSaveHandler.loadWorldInfo();
        if (worldInfo == null) {
            if (this.isDemo()) {
                worldSettings = DemoWorldServer.demoWorldSettings;
            } else {
                worldSettings = new WorldSettings(l, this.getGameType(), this.canStructuresSpawn(), this.isHardcore(), worldType);
                worldSettings.setWorldName(string3);
                if (this.enableBonusChest) {
                    worldSettings.enableBonusChest();
                }
            }
            worldInfo = new WorldInfo(worldSettings, string2);
        } else {
            worldInfo.setWorldName(string2);
            worldSettings = new WorldSettings(worldInfo);
        }
        for (int i = 0; i < this.worldServers.length; ++i) {
            int n = 0;
            if (i == 1) {
                n = -1;
            }
            if (i == 2) {
                n = 1;
            }
            if (i == 0) {
                this.worldServers[i] = this.isDemo() ? (WorldServer)new DemoWorldServer(this, iSaveHandler, worldInfo, n, this.theProfiler).init() : (WorldServer)new WorldServer(this, iSaveHandler, worldInfo, n, this.theProfiler).init();
                this.worldServers[i].initialize(worldSettings);
            } else {
                this.worldServers[i] = (WorldServer)new WorldServerMulti(this, iSaveHandler, n, this.worldServers[0], this.theProfiler).init();
            }
            this.worldServers[i].addWorldAccess(new WorldManager(this, this.worldServers[i]));
            if (this.isSinglePlayer()) continue;
            this.worldServers[i].getWorldInfo().setGameType(this.getGameType());
        }
        this.serverConfigManager.setPlayerManager(this.worldServers);
        this.setDifficultyForAllWorlds(this.getDifficulty());
        this.initialWorldChunkLoad();
    }

    public boolean isFlightAllowed() {
        return this.allowFlight;
    }

    public boolean getGuiEnabled() {
        return false;
    }

    public boolean serverIsInRunLoop() {
        return this.serverIsRunning;
    }

    public int getBuildLimit() {
        return this.buildLimit;
    }

    public synchronized String getUserMessage() {
        return this.userMessage;
    }

    public PlayerProfileCache getPlayerProfileCache() {
        return this.profileCache;
    }

    public boolean isPVPEnabled() {
        return this.pvpEnabled;
    }

    public int getTickCounter() {
        return this.tickCounter;
    }

    public void startServerThread() {
        this.serverThread = new Thread(this, "Server thread");
        this.serverThread.start();
    }

    public String getResourcePackUrl() {
        return this.resourcePackUrl;
    }

    public void setFolderName(String string) {
        this.folderName = string;
    }

    public boolean isServerInOnlineMode() {
        return this.onlineMode;
    }

    public File getDataDirectory() {
        return new File(".");
    }

    @Override
    public Vec3d getPositionVector() {
        return new Vec3d(0.0, 0.0, 0.0);
    }

    public boolean isAnvilFileSet() {
        return this.anvilFile != null;
    }

    public boolean isDemo() {
        return this.isDemo;
    }

    public void setAllowFlight(boolean bl) {
        this.allowFlight = bl;
    }

    public abstract boolean isHardcore();

    public void setResourcePackFromWorld(String string, ISaveHandler iSaveHandler) {
        File file = new File(iSaveHandler.getWorldDirectory(), "resources.zip");
        if (file.isFile()) {
            this.setResourcePack("level://" + string + "/" + file.getName(), "");
        }
    }

    public abstract boolean shouldBroadcastRconToOps();

    public void initialWorldChunkLoad() {
        int n = 0;
        this.setUserMessage("menu.generatingTerrain");
        logger2.info("Preparing start region for level 0");
        WorldServer worldServer = this.worldServers[0];
        BlockPos spawnPoint = worldServer.getSpawnPoint();
        long l = System.currentTimeMillis();
        for (int i = -192; i <= 192 && this.isServerRunning(); i += 16) {
            for (int j = -192; j <= 192 && this.isServerRunning(); j += 16) {
                long l2 = System.currentTimeMillis();
                if (l2 - l > 1000L) {
                    this.outputPercentRemaining("Preparing spawn area", n * 100 / 625);
                    l = l2;
                }
                ++n;
                worldServer.theChunkProviderServer.loadChunk(spawnPoint.getX() + i >> 4, spawnPoint.getZ() + j >> 4);
            }
        }
        this.clearCurrentTask();
    }

    public void setAllowPvp(boolean bl) {
        this.pvpEnabled = bl;
    }

    public abstract int getOpPermissionLevel();

    @Override
    public boolean canCommandSenderUseCommand(int n, String string) {
        return true;
    }

    public void convertMapIfNeeded(String string) {
        if (this.getActiveAnvilConverter().isOldMapFormat(string)) {
            logger2.info("Converting map!");
            this.setUserMessage("menu.convertingLevel");
            this.getActiveAnvilConverter().convertMapFormat(string, new IProgressUpdate(){
                private long startTime = System.currentTimeMillis();

                @Override
                public void setDoneWorking() {
                }

                @Override
                public void displaySavingString(String string) {
                }

                @Override
                public void setLoadingProgress(int n) {
                    if (System.currentTimeMillis() - this.startTime >= 1000L) {
                        this.startTime = System.currentTimeMillis();
                        MinecraftServer.createLogger().info("Converting... " + n + "%");
                    }
                }

                @Override
                public void displayLoadingString(String string) {
                }

                @Override
                public void resetProgressAndMessage(String string) {
                }
            });
        }
    }

    public abstract WorldSettings.GameType getGameType();

    public void setServerOwner(String string) {
        this.serverOwner = string;
    }

    public void finalTick(CrashReport crashReport) {
    }

    @Override
    public boolean sendCommandFeedback() {
        return MinecraftServer.getServer().worldServers[0].getGameRules().getBoolean("sendCommandFeedback");
    }

    public int getMaxPlayerIdleMinutes() {
        return this.maxPlayerIdleMinutes;
    }

    public boolean getCanSpawnAnimals() {
        return this.canSpawnAnimals;
    }

    public String getFolderName() {
        return this.folderName;
    }

    @Override
    public BlockPos getPosition() {
        return BlockPos.ORIGIN;
    }

    public void setConfigManager(ServerConfigurationManager serverConfigurationManager) {
        this.serverConfigManager = serverConfigurationManager;
    }

    public abstract boolean startServer() throws IOException;

    public void setMOTD(String string) {
        this.motd = string;
    }

    public int getNetworkCompressionTreshold() {
        return 256;
    }

    public ServerStatusResponse getServerStatusResponse() {
        return this.statusResponse;
    }

    public String getResourcePackHash() {
        return this.resourcePackHash;
    }

    @Override
    public ListenableFuture<Object> addScheduledTask(Runnable runnable) {
        Validate.notNull(runnable);
        return this.callFromMainThread(Executors.callable(runnable));
    }

    @Override
    public boolean isSnooperEnabled() {
        return true;
    }

    public void saveAllWorlds(boolean bl) {
        if (!this.worldIsBeingDeleted) {
            for (WorldServer worldServer : this.worldServers) {
                if (worldServer == null) continue;
                if (!bl) {
                    logger2.info("Saving chunks for level '" + worldServer.getWorldInfo().getWorldName() + "'/" + worldServer.provider.getDimensionName());
                }
                try {
                    worldServer.saveAllChunks(true, null);
                }
                catch (MinecraftException minecraftException) {
                    logger2.warn(minecraftException.getMessage());
                }
            }
        }
    }

    @Override
    public boolean isCallingFromMinecraftThread() {
        return Thread.currentThread() == this.serverThread;
    }

    public boolean isAnnouncingPlayerAchievements() {
        return true;
    }

    public NetworkSystem getNetworkSystem() {
        return this.networkSystem;
    }

    @Override
    public void setCommandStat(CommandResultStats.Type type, int n) {
    }

    public String getMinecraftVersion() {
        return "1.8.8";
    }

    public KeyPair getKeyPair() {
        return this.serverKeyPair;
    }

    public ServerCommandManager createNewCommandManager() {
        return new ServerCommandManager("/");
    }

    public void clearCurrentTask() {
        this.currentTask = null;
        this.percentDone = 0;
    }

    public File getFile(String string) {
        return new File(this.getDataDirectory(), string);
    }

    public void setBuildLimit(int n) {
        this.buildLimit = n;
    }

    public String getServerOwner() {
        return this.serverOwner;
    }

    public String getMOTD() {
        return this.motd;
    }

    public PlayerUsageSnooper getPlayerUsageSnooper() {
        return this.usageSnooper;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void updateTimeLightAndEntities() {
        this.theProfiler.startSection("jobs");
        Queue<FutureTask<?>> queue = this.futureTaskQueue;
        synchronized (queue) {
            while (!this.futureTaskQueue.isEmpty()) {
                Util.handleFutureTask(this.futureTaskQueue.poll(), logger2);
            }
        }
        this.theProfiler.endStartSection("levels");
        for (int i = 0; i < this.worldServers.length; ++i) {
            long l = System.nanoTime();
            if (i == 0 || this.getAllowNether()) {
                WorldServer worldServer = this.worldServers[i];
                this.theProfiler.startSection(worldServer.getWorldInfo().getWorldName());
                if (this.tickCounter % 20 == 0) {
                    this.theProfiler.startSection("timeSync");
                    this.serverConfigManager.sendPacketToAllPlayersInDimension(new S03PacketTimeUpdate(worldServer.getTotalWorldTime(), worldServer.getWorldTime(), worldServer.getGameRules().getBoolean("doDaylightCycle")), worldServer.provider.getDimensionId());
                    this.theProfiler.endSection();
                }
                this.theProfiler.startSection("tick");
                try {
                    worldServer.tick();
                }
                catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Exception ticking world");
                    worldServer.addWorldInfoToCrashReport(crashReport);
                    throw new ReportedException(crashReport);
                }
                try {
                    worldServer.updateEntities();
                }
                catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Exception ticking world entities");
                    worldServer.addWorldInfoToCrashReport(crashReport);
                    throw new ReportedException(crashReport);
                }
                this.theProfiler.endSection();
                this.theProfiler.startSection("tracker");
                worldServer.getEntityTracker().updateTrackedEntities();
                this.theProfiler.endSection();
                this.theProfiler.endSection();
            }
            this.timeOfLastDimensionTick[i][this.tickCounter % 100] = System.nanoTime() - l;
        }
        this.theProfiler.endStartSection("connection");
        this.getNetworkSystem().networkTick();
        this.theProfiler.endStartSection("players");
        this.serverConfigManager.onTick();
        this.theProfiler.endStartSection("tickables");
        for (ITickable iTickable : this.playersOnline) {
            iTickable.update();
        }
        this.theProfiler.endSection();
    }

    public void setPlayerIdleTimeout(int n) {
        this.maxPlayerIdleMinutes = n;
    }

    private void handleICommandSender(ICommandSender iCommandSender, String string, BlockPos blockPos, List<String> list, ICommandManager iCommandManager, String string2) {
        boolean bl = !(string = string.substring(1)).contains(" ");
        List<String> list2 = iCommandManager.getTabCompletionOptions(iCommandSender, string, blockPos);
        if (list2 != null) {
            for (String string3 : list2) {
                if (bl) {
                    list.add(string2 + string3);
                    continue;
                }
                list.add(string3);
            }
        }
    }

    public List<String> getTabCompletions(ICommandSender iCommandSender, String string, BlockPos blockPos) {
        ArrayList<String> arrayList = Lists.newArrayList();
        if (string.startsWith("/")) {
            this.handleICommandSender(iCommandSender, string, blockPos, arrayList, this.commandManager, "/");
        } else if (string.startsWith(".")) {
            this.handleICommandSender(iCommandSender, string, blockPos, arrayList, Novoline.getInstance().getCommandHandler(), ".");
        } else {
            String[] stringArray = string.split(" ", -1);
            String string2 = stringArray[stringArray.length - 1];
            for (String string3 : this.serverConfigManager.getAllUsernames()) {
                if (!CommandBase.doesStringStartWith(string2, string3)) continue;
                arrayList.add(string3);
            }
        }
        return arrayList;
    }

    public abstract String shareToLAN(WorldSettings.GameType gameType, boolean flag);

    public void canCreateBonusChest(boolean bl) {
        this.enableBonusChest = bl;
    }

    public void stopServer() {
        if (!this.worldIsBeingDeleted) {
            logger2.info("Stopping server");
            if (this.getNetworkSystem() != null) {
                this.getNetworkSystem().terminateEndpoints();
            }
            if (this.serverConfigManager != null) {
                logger2.info("Saving players");
                this.serverConfigManager.saveAllPlayerData();
                this.serverConfigManager.removeAllPlayers();
            }
            if (this.worldServers != null) {
                logger2.info("Saving worlds");
                this.saveAllWorlds(false);
                for (WorldServer worldServer : this.worldServers) {
                    worldServer.flush();
                }
            }
            if (this.usageSnooper.isSnooperRunning()) {
                this.usageSnooper.stopSnooper();
            }
        }
    }

    public void setKeyPair(KeyPair keyPair) {
        this.serverKeyPair = keyPair;
    }

    public abstract boolean shouldBroadcastConsoleToOps();

    public void setGameType(WorldSettings.GameType gameType) {
        for (int i = 0; i < this.worldServers.length; ++i) {
            MinecraftServer.getServer().worldServers[i].getWorldInfo().setGameType(gameType);
        }
    }

    @Override
    public void addServerTypeToSnooper(PlayerUsageSnooper playerUsageSnooper) {
        playerUsageSnooper.addStatToSnooper("singleplayer", this.isSinglePlayer());
        playerUsageSnooper.addStatToSnooper("server_brand", this.getServerModName());
        playerUsageSnooper.addStatToSnooper("gui_supported", GraphicsEnvironment.isHeadless() ? "headless" : "supported");
        playerUsageSnooper.addStatToSnooper("dedicated", this.isDedicatedServer());
    }

    @Override
    public Entity getCommandSenderEntity() {
        return null;
    }

    public void setOnlineMode(boolean bl) {
        this.onlineMode = bl;
    }

    public boolean getCanSpawnNPCs() {
        return this.canSpawnNPCs;
    }

    public void setResourcePack(String string, String string2) {
        this.resourcePackUrl = string;
        this.resourcePackHash = string2;
    }

    public ISaveFormat getActiveAnvilConverter() {
        return this.anvilConverterForAnvilFile;
    }

    public abstract boolean shouldUseNativeTransport();

    public void setWorldName(String string) {
        this.worldName = string;
    }

    public GameProfile[] getGameProfiles() {
        return this.serverConfigManager.getAllProfiles();
    }

    public void systemExitNow() {
    }

    public GameProfileRepository getGameProfileRepository() {
        return this.profileRepo;
    }
}

