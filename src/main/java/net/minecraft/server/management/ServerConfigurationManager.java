package net.minecraft.server.management;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S05PacketSpawnPosition;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.network.play.server.S41PacketServerDifficulty;
import net.minecraft.network.play.server.S44PacketWorldBorder;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.StatList;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.border.IBorderListener;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.demo.DemoWorldManager;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ServerConfigurationManager {
   private static final Logger logger = LogManager.getLogger();
   public static final File FILE_PLAYERBANS = new File("banned-players.json");
   public static final File FILE_IPBANS = new File("banned-ips.json");
   public static final File FILE_OPS = new File("ops.json");
   public static final File FILE_WHITELIST = new File("whitelist.json");
   private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
   private boolean whiteListEnforced;
   private WorldSettings.GameType gameType;
   private final Map<UUID, StatisticsFile> playerStatFiles;
   private int viewDistance;
   private int playerPingIndex;
   private IPlayerFileData playerNBTManagerObj;
   private final UserListWhitelist whiteListedPlayers;
   private final UserListBans bannedPlayers;
   private final UserListOps ops;
   private final BanList bannedIPs;
   private boolean commandsAllowedForAll;
   public int maxPlayers;
   private final MinecraftServer mcServer;
   private final List<EntityPlayerMP> playerEntityList = Lists.<EntityPlayerMP>newCopyOnWriteArrayList();
   private final Map<UUID, EntityPlayerMP> uuidToPlayerMap = Maps.<UUID, EntityPlayerMP>newHashMap();

   private void setPlayerGameTypeBasedOnOther(EntityPlayerMP entityPlayerMP, EntityPlayerMP entityPlayerMP2, World world) {
      if (entityPlayerMP2 != null) {
         entityPlayerMP.theItemInWorldManager.setGameType(entityPlayerMP2.theItemInWorldManager.getGameType());
      } else if (this.gameType != null) {
         entityPlayerMP.theItemInWorldManager.setGameType(this.gameType);
      }

      entityPlayerMP.theItemInWorldManager.initializeGameType(world.getWorldInfo().getGameType());
   }

   public UserListBans getBannedPlayers() {
      return this.bannedPlayers;
   }

   public void initializeConnectionToPlayer(NetworkManager networkManager, EntityPlayerMP entityPlayerMP) {
      GameProfile gameProfile = entityPlayerMP.getGameProfile();
      PlayerProfileCache playerProfileCache = this.mcServer.getPlayerProfileCache();
      GameProfile gameProfile2 = playerProfileCache.getProfileByUUID(gameProfile.getId());
      String string = gameProfile2 == null ? gameProfile.getName() : gameProfile2.getName();
      playerProfileCache.addEntry(gameProfile);
      NBTTagCompound nbtTagCompound = this.readPlayerDataFromFile(entityPlayerMP);
      entityPlayerMP.setWorld(this.mcServer.worldServerForDimension(entityPlayerMP.dimension));
      entityPlayerMP.theItemInWorldManager.setWorld((WorldServer)entityPlayerMP.worldObj);
      String string2 = "local";
      if (networkManager.getRemoteAddress() != null) {
         string2 = networkManager.getRemoteAddress().toString();
      }

      logger.info(
         entityPlayerMP.getName() + "[" + string2 + "] logged in with entity id " + entityPlayerMP.getEntityId() + " at (" + entityPlayerMP.posX + ", " + entityPlayerMP.posY + ", " + entityPlayerMP.posZ + ")"
      );
      WorldServer worldServer = this.mcServer.worldServerForDimension(entityPlayerMP.dimension);
      WorldInfo worldInfo = worldServer.getWorldInfo();
      BlockPos spawnPoint = worldServer.getSpawnPoint();
      this.setPlayerGameTypeBasedOnOther(entityPlayerMP, null, worldServer);
      NetHandlerPlayServer netHandlerPlayServer = new NetHandlerPlayServer(this.mcServer, networkManager, entityPlayerMP);
      netHandlerPlayServer.sendPacket(
         new S01PacketJoinGame(
            entityPlayerMP.getEntityId(),
            entityPlayerMP.theItemInWorldManager.getGameType(),
            worldInfo.isHardcoreModeEnabled(),
            worldServer.provider.getDimensionId(),
            worldServer.getDifficulty(),
            this.getMaxPlayers(),
            worldInfo.getTerrainType(),
            worldServer.getGameRules().getBoolean("reducedDebugInfo")
         )
      );
      netHandlerPlayServer.sendPacket(new S3FPacketCustomPayload("MC|Brand", new PacketBuffer(Unpooled.buffer()).writeString(this.getServerInstance().getServerModName())));
      netHandlerPlayServer.sendPacket(new S41PacketServerDifficulty(worldInfo.getDifficulty(), worldInfo.isDifficultyLocked()));
      netHandlerPlayServer.sendPacket(new S05PacketSpawnPosition(spawnPoint));
      netHandlerPlayServer.sendPacket(new S39PacketPlayerAbilities(entityPlayerMP.capabilities));
      netHandlerPlayServer.sendPacket(new S09PacketHeldItemChange(entityPlayerMP.inventory.currentItem));
      entityPlayerMP.getStatFile().markAllDirty();
      entityPlayerMP.getStatFile().sendAchievements(entityPlayerMP);
      this.sendScoreboard((ServerScoreboard)worldServer.getScoreboard(), entityPlayerMP);
      this.mcServer.refreshStatusNextTick();
      ChatComponentTranslation chatComponentTranslation;
      if (!entityPlayerMP.getName().equalsIgnoreCase(string)) {
         chatComponentTranslation = new ChatComponentTranslation("multiplayer.player.joined.renamed", entityPlayerMP.getDisplayName(), string);
      } else {
         chatComponentTranslation = new ChatComponentTranslation("multiplayer.player.joined", entityPlayerMP.getDisplayName());
      }

      chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.YELLOW);
      this.sendChatMsg(chatComponentTranslation);
      this.playerLoggedIn(entityPlayerMP);
      netHandlerPlayServer.setPlayerLocation(entityPlayerMP.posX, entityPlayerMP.posY, entityPlayerMP.posZ, entityPlayerMP.rotationYaw, entityPlayerMP.rotationPitch);
      this.updateTimeAndWeatherForPlayer(entityPlayerMP, worldServer);
      if (!this.mcServer.getResourcePackUrl().isEmpty()) {
         entityPlayerMP.loadResourcePack(this.mcServer.getResourcePackUrl(), this.mcServer.getResourcePackHash());
      }

      for (PotionEffect potionEffect : entityPlayerMP.getActivePotionEffects()) {
         netHandlerPlayServer.sendPacket(new S1DPacketEntityEffect(entityPlayerMP.getEntityId(), potionEffect));
      }

      entityPlayerMP.addSelfToInternalCraftingInventory();
      if (nbtTagCompound != null && nbtTagCompound.hasKey("Riding", 10)) {
         Entity entity = EntityList.createEntityFromNBT(nbtTagCompound.getCompoundTag("Riding"), worldServer);
         if (entity != null) {
            entity.forceSpawn = true;
            worldServer.spawnEntityInWorld(entity);
            entityPlayerMP.mountEntity(entity);
            entity.forceSpawn = false;
         }
      }
   }

   public void updateTimeAndWeatherForPlayer(EntityPlayerMP entityPlayerMP, WorldServer worldServer) {
      WorldBorder worldBorder = this.mcServer.worldServers[0].getWorldBorder();
      entityPlayerMP.playerNetServerHandler.sendPacket(new S44PacketWorldBorder(worldBorder, S44PacketWorldBorder.Action.INITIALIZE));
      entityPlayerMP.playerNetServerHandler
         .sendPacket(new S03PacketTimeUpdate(worldServer.getTotalWorldTime(), worldServer.getWorldTime(), worldServer.getGameRules().getBoolean("doDaylightCycle")));
      if (worldServer.isRaining()) {
         entityPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(1, 0.0F));
         entityPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(7, worldServer.getRainStrength(1.0F)));
         entityPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(8, worldServer.getThunderStrength(1.0F)));
      }
   }

   public void sendMessageToAllTeamMembers(EntityPlayer entityPlayer, IChatComponent iChatComponent) {
      Team team = entityPlayer.getTeam();
      if (team != null) {
         for (String string : team.getMembershipCollection()) {
            EntityPlayerMP entityPlayerMP = this.getPlayerByUsername(string);
            if (entityPlayerMP != null && entityPlayerMP != entityPlayer) {
               entityPlayerMP.addChatMessage(iChatComponent);
            }
         }
      }
   }

   public List<EntityPlayerMP> getPlayersMatchingAddress(String string) {
      ArrayList arrayList = Lists.newArrayList();

      for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
         if (entityPlayerMP.getPlayerIP().equals(string)) {
            arrayList.add(entityPlayerMP);
         }
      }

      return arrayList;
   }

   public void sendScoreboard(ServerScoreboard serverScoreboard, EntityPlayerMP entityPlayerMP) {
      HashSet hashSet = Sets.newHashSet();

      for (ScorePlayerTeam scorePlayerTeam : serverScoreboard.getTeams()) {
         entityPlayerMP.playerNetServerHandler.sendPacket(new S3EPacketTeams(scorePlayerTeam, 0));
      }

      for (int i = 0; i < 19; i++) {
         ScoreObjective scoreObjective = serverScoreboard.getObjectiveInDisplaySlot(i);
         if (scoreObjective != null && !hashSet.contains(scoreObjective)) {
            for (Packet packet : serverScoreboard.getCreatePackets(scoreObjective)) {
               entityPlayerMP.playerNetServerHandler.sendPacket(packet);
            }

            hashSet.add(scoreObjective);
         }
      }
   }

   public NBTTagCompound readPlayerDataFromFile(EntityPlayerMP entityPlayerMP) {
      NBTTagCompound playerNBTTagCompound = this.mcServer.worldServers[0].getWorldInfo().getPlayerNBTTagCompound();
      NBTTagCompound nbtTagCompound;
      if (entityPlayerMP.getName().equals(this.mcServer.getServerOwner()) && playerNBTTagCompound != null) {
         entityPlayerMP.readFromNBT(playerNBTTagCompound);
         nbtTagCompound = playerNBTTagCompound;
         logger.debug("loading single player");
      } else {
         nbtTagCompound = this.playerNBTManagerObj.readPlayerData(entityPlayerMP);
      }

      return nbtTagCompound;
   }

   public boolean canSendCommands(GameProfile gameProfile) {
      return this.ops.hasEntry(gameProfile)
         || this.mcServer.isSinglePlayer()
            && this.mcServer.worldServers[0].getWorldInfo().areCommandsAllowed()
            && this.mcServer.getServerOwner().equalsIgnoreCase(gameProfile.getName())
         || this.commandsAllowedForAll;
   }

   public StatisticsFile getPlayerStatsFile(EntityPlayer entityPlayer) {
      UUID uuid = entityPlayer.getUUID();
      StatisticsFile statisticsFile = uuid == null ? null : (StatisticsFile)this.playerStatFiles.get(uuid);
      if (statisticsFile == null) {
         File file = new File(this.mcServer.worldServerForDimension(0).getSaveHandler().getWorldDirectory(), "stats");
         File file2 = new File(file, uuid.toString() + ".json");
         if (!file2.exists()) {
            File file3 = new File(file, entityPlayer.getName() + ".json");
            if (file3.exists() && file3.isFile()) {
               file3.renameTo(file2);
            }
         }

         statisticsFile = new StatisticsFile(this.mcServer, file2);
         statisticsFile.readStatFile();
         this.playerStatFiles.put(uuid, statisticsFile);
      }

      return statisticsFile;
   }

   public void loadWhiteList() {
   }

   public EntityPlayerMP recreatePlayerEntity(EntityPlayerMP entityPlayerMP, int n, boolean flag) {
      entityPlayerMP.getServerForPlayer().getEntityTracker().removePlayerFromTrackers(entityPlayerMP);
      entityPlayerMP.getServerForPlayer().getEntityTracker().untrackEntity(entityPlayerMP);
      entityPlayerMP.getServerForPlayer().getPlayerManager().removePlayer(entityPlayerMP);
      this.playerEntityList.remove(entityPlayerMP);
      this.mcServer.worldServerForDimension(entityPlayerMP.dimension).removePlayerEntityDangerously(entityPlayerMP);
      BlockPos bedLocation = entityPlayerMP.getBedLocation();
      boolean spawnForced = entityPlayerMP.isSpawnForced();
      entityPlayerMP.dimension = n;
      Object object;
      if (this.mcServer.isDemo()) {
         object = new DemoWorldManager(this.mcServer.worldServerForDimension(entityPlayerMP.dimension));
      } else {
         object = new ItemInWorldManager(this.mcServer.worldServerForDimension(entityPlayerMP.dimension));
      }

      EntityPlayerMP entityPlayerMP2 = new EntityPlayerMP(
         this.mcServer, this.mcServer.worldServerForDimension(entityPlayerMP.dimension), entityPlayerMP.getGameProfile(), (ItemInWorldManager)object
      );
      entityPlayerMP2.playerNetServerHandler = entityPlayerMP.playerNetServerHandler;
      entityPlayerMP2.clonePlayer(entityPlayerMP, flag);
      entityPlayerMP2.setEntityId(entityPlayerMP.getEntityId());
      entityPlayerMP2.setCommandStats(entityPlayerMP);
      WorldServer worldServer = this.mcServer.worldServerForDimension(entityPlayerMP.dimension);
      this.setPlayerGameTypeBasedOnOther(entityPlayerMP2, entityPlayerMP, worldServer);
      if (bedLocation != null) {
         BlockPos blockPos = EntityPlayer.getBedSpawnLocation(this.mcServer.worldServerForDimension(entityPlayerMP.dimension), bedLocation, spawnForced);
         if (blockPos != null) {
            entityPlayerMP2.setLocationAndAngles(blockPos.getX() + 0.5F, blockPos.getY() + 0.1F, blockPos.getZ() + 0.5F, 0.0F, 0.0F);
            entityPlayerMP2.setSpawnPoint(bedLocation, spawnForced);
         } else {
            entityPlayerMP2.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(0, 0.0F));
         }
      }

      worldServer.theChunkProviderServer.loadChunk((int)entityPlayerMP2.posX >> 4, (int)entityPlayerMP2.posZ >> 4);

      while (!worldServer.getCollidingBoundingBoxes(entityPlayerMP2, entityPlayerMP2.getEntityBoundingBox()).isEmpty() && entityPlayerMP2.posY < 256.0) {
         entityPlayerMP2.setPosition(entityPlayerMP2.posX, entityPlayerMP2.posY + 1.0, entityPlayerMP2.posZ);
      }

      entityPlayerMP2.playerNetServerHandler
         .sendPacket(
            new S07PacketRespawn(
               entityPlayerMP2.dimension, entityPlayerMP2.worldObj.getDifficulty(), entityPlayerMP2.worldObj.getWorldInfo().getTerrainType(), entityPlayerMP2.theItemInWorldManager.getGameType()
            )
         );
      BlockPos spawnPoint = worldServer.getSpawnPoint();
      entityPlayerMP2.playerNetServerHandler.setPlayerLocation(entityPlayerMP2.posX, entityPlayerMP2.posY, entityPlayerMP2.posZ, entityPlayerMP2.rotationYaw, entityPlayerMP2.rotationPitch);
      entityPlayerMP2.playerNetServerHandler.sendPacket(new S05PacketSpawnPosition(spawnPoint));
      entityPlayerMP2.playerNetServerHandler.sendPacket(new S1FPacketSetExperience(entityPlayerMP2.experience, entityPlayerMP2.experienceTotal, entityPlayerMP2.experienceLevel));
      this.updateTimeAndWeatherForPlayer(entityPlayerMP2, worldServer);
      worldServer.getPlayerManager().addPlayer(entityPlayerMP2);
      worldServer.spawnEntityInWorld(entityPlayerMP2);
      this.playerEntityList.add(entityPlayerMP2);
      this.uuidToPlayerMap.put(entityPlayerMP2.getUUID(), entityPlayerMP2);
      entityPlayerMP2.addSelfToInternalCraftingInventory();
      entityPlayerMP2.setHealth(entityPlayerMP2.getHealth());
      return entityPlayerMP2;
   }

   public void playerLoggedIn(EntityPlayerMP entityPlayerMP) {
      this.playerEntityList.add(entityPlayerMP);
      this.uuidToPlayerMap.put(entityPlayerMP.getUUID(), entityPlayerMP);
      this.sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.ADD_PLAYER, entityPlayerMP));
      WorldServer worldServer = this.mcServer.worldServerForDimension(entityPlayerMP.dimension);
      worldServer.spawnEntityInWorld(entityPlayerMP);
      this.preparePlayer(entityPlayerMP, null);

      for (EntityPlayerMP entityPlayerMP2 : this.playerEntityList) {
         entityPlayerMP.playerNetServerHandler.sendPacket(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.ADD_PLAYER, entityPlayerMP2));
      }
   }

   public void setCommandsAllowedForAll(boolean flag) {
      this.commandsAllowedForAll = flag;
   }

   public EntityPlayerMP getPlayerByUsername(String string) {
      for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
         if (entityPlayerMP.getName().equalsIgnoreCase(string)) {
            return entityPlayerMP;
         }
      }

      return null;
   }

   public NBTTagCompound getHostPlayerData() {
      return null;
   }

   public void addWhitelistedPlayer(GameProfile gameProfile) {
      this.whiteListedPlayers.addEntry(new UserListWhitelistEntry(gameProfile));
   }

   public int getEntityViewDistance() {
      return this.getViewDistance() * 16 - 16;
   }

   public String[] getAvailablePlayerDat() {
      return this.mcServer.worldServers[0].getSaveHandler().getPlayerNBTManager().getAvailablePlayerDat();
   }

   public String allowUserToConnect(SocketAddress socketAddress, GameProfile gameProfile) {
      if (this.bannedPlayers.isBanned(gameProfile)) {
         UserListBansEntry userListBansEntry = this.bannedPlayers.getEntry(gameProfile);
         String string = "You are banned from this server!\nReason: " + userListBansEntry.getBanReason();
         if (userListBansEntry.getBanEndDate() != null) {
            string = string + "\nYour ban will be removed on " + dateFormat.format(userListBansEntry.getBanEndDate());
         }

         return string;
      } else if (!this.canJoin(gameProfile)) {
         return "You are not white-listed on this server!";
      } else if (this.bannedIPs.isBanned(socketAddress)) {
         IPBanEntry ipBanEntry = this.bannedIPs.getBanEntry(socketAddress);
         String string2 = "Your IP address is banned from this server!\nReason: " + ipBanEntry.getBanReason();
         if (ipBanEntry.getBanEndDate() != null) {
            string2 = string2 + "\nYour ban will be removed on " + dateFormat.format(ipBanEntry.getBanEndDate());
         }

         return string2;
      } else {
         return this.playerEntityList.size() >= this.maxPlayers && !this.bypassesPlayerLimit(gameProfile) ? "The server is full!" : null;
      }
   }

   public void sendChatMsg(IChatComponent iChatComponent) {
      this.sendChatMsgImpl(iChatComponent, true);
   }

   public MinecraftServer getServerInstance() {
      return this.mcServer;
   }

   public EntityPlayerMP createPlayerForUser(GameProfile gameProfile) {
      UUID uuid = EntityPlayer.getUUID(gameProfile);
      ArrayList arrayList = Lists.newArrayList();

      for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
         if (entityPlayerMP.getUUID().equals(uuid)) {
            arrayList.add(entityPlayerMP);
         }
      }

      EntityPlayerMP entityPlayerMP2 = (EntityPlayerMP)this.uuidToPlayerMap.get(gameProfile.getId());
      if (entityPlayerMP2 != null && !arrayList.contains(entityPlayerMP2)) {
         arrayList.add(entityPlayerMP2);
      }

      for (EntityPlayerMP entityPlayerMP3 : (Iterable<EntityPlayerMP>) (arrayList)) {
         entityPlayerMP3.playerNetServerHandler.kickPlayerFromServer("You logged in from another location");
      }

      Object object;
      if (this.mcServer.isDemo()) {
         object = new DemoWorldManager(this.mcServer.worldServerForDimension(0));
      } else {
         object = new ItemInWorldManager(this.mcServer.worldServerForDimension(0));
      }

      return new EntityPlayerMP(this.mcServer, this.mcServer.worldServerForDimension(0), gameProfile, (ItemInWorldManager)object);
   }

   public void syncPlayerInventory(EntityPlayerMP entityPlayerMP) {
      entityPlayerMP.sendContainerToPlayer(entityPlayerMP.inventoryContainer);
      entityPlayerMP.setPlayerHealthUpdated();
      entityPlayerMP.playerNetServerHandler.sendPacket(new S09PacketHeldItemChange(entityPlayerMP.inventory.currentItem));
   }

   public void addOp(GameProfile gameProfile) {
      this.ops.addEntry(new UserListOpsEntry(gameProfile, this.mcServer.getOpPermissionLevel(), this.ops.bypassesPlayerLimit(gameProfile)));
   }

   public ServerConfigurationManager(MinecraftServer mcServer) {
      this.bannedPlayers = new UserListBans(FILE_PLAYERBANS);
      this.bannedIPs = new BanList(FILE_IPBANS);
      this.ops = new UserListOps(FILE_OPS);
      this.whiteListedPlayers = new UserListWhitelist(FILE_WHITELIST);
      this.playerStatFiles = Maps.<UUID, StatisticsFile>newHashMap();
      this.mcServer = mcServer;
      this.bannedPlayers.setLanServer(false);
      this.bannedIPs.setLanServer(false);
      this.maxPlayers = 8;
   }

   public GameProfile[] getAllProfiles() {
      GameProfile[] gameProfileArray = new GameProfile[this.playerEntityList.size()];

      for (int i = 0; i < this.playerEntityList.size(); i++) {
         gameProfileArray[i] = ((EntityPlayerMP)this.playerEntityList.get(i)).getGameProfile();
      }

      return gameProfileArray;
   }

   public UserListOps getOppedPlayers() {
      return this.ops;
   }

   public boolean bypassesPlayerLimit(GameProfile gameProfile) {
      return false;
   }

   public int getCurrentPlayerCount() {
      return this.playerEntityList.size();
   }

   public void saveAllPlayerData() {
      for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
         this.writePlayerData(entityPlayerMP);
      }
   }

   public String[] getOppedPlayerNames() {
      return this.ops.getKeys();
   }

   public void transferEntityToWorld(Entity entity, int n, WorldServer worldServer, WorldServer worldServer2) {
      double d = entity.posX;
      double d2 = entity.posZ;
      float f = entity.rotationYaw;
      worldServer.theProfiler.startSection("moving");
      if (entity.dimension == -1) {
         d = MathHelper.clamp_double(d / 8.0, worldServer2.getWorldBorder().minX() + 16.0, worldServer2.getWorldBorder().maxX() - 16.0);
         d2 = MathHelper.clamp_double(d2 / 8.0, worldServer2.getWorldBorder().minZ() + 16.0, worldServer2.getWorldBorder().maxZ() - 16.0);
         entity.setLocationAndAngles(d, entity.posY, d2, entity.rotationYaw, entity.rotationPitch);
         if (entity.isEntityAlive()) {
            worldServer.updateEntityWithOptionalForce(entity, false);
         }
      } else if (entity.dimension == 0) {
         d = MathHelper.clamp_double(d * 8.0, worldServer2.getWorldBorder().minX() + 16.0, worldServer2.getWorldBorder().maxX() - 16.0);
         d2 = MathHelper.clamp_double(d2 * 8.0, worldServer2.getWorldBorder().minZ() + 16.0, worldServer2.getWorldBorder().maxZ() - 16.0);
         entity.setLocationAndAngles(d, entity.posY, d2, entity.rotationYaw, entity.rotationPitch);
         if (entity.isEntityAlive()) {
            worldServer.updateEntityWithOptionalForce(entity, false);
         }
      } else {
         BlockPos blockPos;
         if (n == 1) {
            blockPos = worldServer2.getSpawnPoint();
         } else {
            blockPos = worldServer2.getSpawnCoordinate();
         }

         d = blockPos.getX();
         entity.posY = blockPos.getY();
         d2 = blockPos.getZ();
         entity.setLocationAndAngles(d, entity.posY, d2, 90.0F, 0.0F);
         if (entity.isEntityAlive()) {
            worldServer.updateEntityWithOptionalForce(entity, false);
         }
      }

      worldServer.theProfiler.endSection();
      if (n != 1) {
         worldServer.theProfiler.startSection("placing");
         d = MathHelper.clamp_int((int)d, -29999872, 29999872);
         d2 = MathHelper.clamp_int((int)d2, -29999872, 29999872);
         if (entity.isEntityAlive()) {
            entity.setLocationAndAngles(d, entity.posY, d2, entity.rotationYaw, entity.rotationPitch);
            worldServer2.getDefaultTeleporter().placeInPortal(entity, f);
            worldServer2.spawnEntityInWorld(entity);
            worldServer2.updateEntityWithOptionalForce(entity, false);
         }

         worldServer.theProfiler.endSection();
      }

      entity.setWorld(worldServer2);
   }

   public void setPlayerManager(WorldServer[] worldServerArray) {
      this.playerNBTManagerObj = worldServerArray[0].getSaveHandler().getPlayerNBTManager();
      worldServerArray[0].getWorldBorder().addListener(new IBorderListener() {
         @Override
         public void onDamageAmountChanged(WorldBorder worldBorder, double d) {
         }

         @Override
         public void onSizeChanged(WorldBorder worldBorder2, double d2) {
            ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder2, S44PacketWorldBorder.Action.SET_SIZE));
         }

         @Override
         public void onWarningTimeChanged(WorldBorder worldBorder3, int n) {
            ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder3, S44PacketWorldBorder.Action.SET_WARNING_TIME));
         }

         @Override
         public void onTransitionStarted(WorldBorder worldBorder4, double d3, double d4, long l) {
            ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder4, S44PacketWorldBorder.Action.LERP_SIZE));
         }

         @Override
         public void onDamageBufferChanged(WorldBorder worldBorder5, double d5) {
         }

         @Override
         public void onWarningDistanceChanged(WorldBorder worldBorder6, int n2) {
            ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder6, S44PacketWorldBorder.Action.SET_WARNING_BLOCKS));
         }

         @Override
         public void onCenterChanged(WorldBorder worldBorder7, double d6, double d7) {
            ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder7, S44PacketWorldBorder.Action.SET_CENTER));
         }
      });
   }

   public void sendMessageToTeamOrEvryPlayer(EntityPlayer entityPlayer, IChatComponent iChatComponent) {
      Team team = entityPlayer.getTeam();
      if (team == null) {
         this.sendChatMsg(iChatComponent);
      } else {
         for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
            if (entityPlayerMP.getTeam() != team) {
               entityPlayerMP.addChatMessage(iChatComponent);
            }
         }
      }
   }

   public int getMaxPlayers() {
      return this.maxPlayers;
   }

   public void sendToAllNearExcept(EntityPlayer entityPlayer, double d, double d2, double d3, double d4, int n, Packet packet) {
      for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
         if (entityPlayerMP != entityPlayer && entityPlayerMP.dimension == n) {
            double d5 = d - entityPlayerMP.posX;
            double d6 = d2 - entityPlayerMP.posY;
            double d7 = d3 - entityPlayerMP.posZ;
            if (d5 * d5 + d6 * d6 + d7 * d7 < d4 * d4) {
               entityPlayerMP.playerNetServerHandler.sendPacket(packet);
            }
         }
      }
   }

   public List<EntityPlayerMP> getPlayerList() {
      return this.playerEntityList;
   }

   public void setWhiteListEnabled(boolean flag) {
      this.whiteListEnforced = flag;
   }

   public void sendToAllNear(double d, double d2, double d3, double d4, int n, Packet packet) {
      this.sendToAllNearExcept(null, d, d2, d3, d4, n, packet);
   }

   public void removeOp(GameProfile gameProfile) {
      this.ops.removeEntry(gameProfile);
   }

   public void sendChatMsgImpl(IChatComponent iChatComponent, boolean flag) {
      this.mcServer.addChatMessage(iChatComponent);
      byte b = (byte)(flag ? 1 : 0);
      this.sendPacketToAllPlayers(new S02PacketChat(iChatComponent, b));
   }

   public void onTick() {
      if (++this.playerPingIndex > 600) {
         this.sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.UPDATE_LATENCY, this.playerEntityList));
         this.playerPingIndex = 0;
      }
   }

   public void sendPacketToAllPlayers(Packet packet) {
      for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
         entityPlayerMP.playerNetServerHandler.sendPacket(packet);
      }
   }

   public int getViewDistance() {
      return this.viewDistance;
   }

   public UserListWhitelist getWhitelistedPlayers() {
      return this.whiteListedPlayers;
   }

   public BanList getBannedIPs() {
      return this.bannedIPs;
   }

   public void setViewDistance(int n) {
      this.viewDistance = n;
      if (this.mcServer.worldServers != null) {
         for (WorldServer worldServer : this.mcServer.worldServers) {
            if (worldServer != null) {
               worldServer.getPlayerManager().setPlayerViewRadius(n);
            }
         }
      }
   }

   public String getPlayerListString(boolean flag) {
      String string = "";
      ArrayList arrayList = Lists.newArrayList(this.playerEntityList);

      for (int i = 0; i < arrayList.size(); i++) {
         if (i > 0) {
            string = string + ", ";
         }

         string = string + ((EntityPlayerMP)arrayList.get(i)).getName();
         if (flag) {
            string = string + " (" + ((EntityPlayerMP)arrayList.get(i)).getUUID().toString() + ")";
         }
      }

      return string;
   }

   public void writePlayerData(EntityPlayerMP entityPlayerMP) {
      this.playerNBTManagerObj.writePlayerData(entityPlayerMP);
      StatisticsFile statisticsFile = (StatisticsFile)this.playerStatFiles.get(entityPlayerMP.getUUID());
      if (statisticsFile != null) {
         statisticsFile.saveStatFile();
      }
   }

   public boolean canJoin(GameProfile gameProfile) {
      return !this.whiteListEnforced || this.ops.hasEntry(gameProfile) || this.whiteListedPlayers.hasEntry(gameProfile);
   }

   public EntityPlayerMP getPlayerByUUID(UUID uuid) {
      return (EntityPlayerMP)this.uuidToPlayerMap.get(uuid);
   }

   public void preparePlayer(EntityPlayerMP entityPlayerMP, WorldServer worldServer) {
      WorldServer serverForPlayer = entityPlayerMP.getServerForPlayer();
      if (worldServer != null) {
         worldServer.getPlayerManager().removePlayer(entityPlayerMP);
      }

      serverForPlayer.getPlayerManager().addPlayer(entityPlayerMP);
      serverForPlayer.theChunkProviderServer.loadChunk((int)entityPlayerMP.posX >> 4, (int)entityPlayerMP.posZ >> 4);
   }

   public void sendPacketToAllPlayersInDimension(Packet packet, int n) {
      for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
         if (entityPlayerMP.dimension == n) {
            entityPlayerMP.playerNetServerHandler.sendPacket(packet);
         }
      }
   }

   public void removeAllPlayers() {
      for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
         entityPlayerMP.playerNetServerHandler.kickPlayerFromServer("Server closed");
      }
   }

   public void playerLoggedOut(EntityPlayerMP entityPlayerMP) {
      entityPlayerMP.triggerAchievement(StatList.leaveGameStat);
      this.writePlayerData(entityPlayerMP);
      WorldServer serverForPlayer = entityPlayerMP.getServerForPlayer();
      if (entityPlayerMP.ridingEntity != null) {
         serverForPlayer.removePlayerEntityDangerously(entityPlayerMP.ridingEntity);
         logger.debug("removing player mount");
      }

      serverForPlayer.removeEntity(entityPlayerMP);
      serverForPlayer.getPlayerManager().removePlayer(entityPlayerMP);
      this.playerEntityList.remove(entityPlayerMP);
      UUID uuid = entityPlayerMP.getUUID();
      EntityPlayerMP entityPlayerMP2 = (EntityPlayerMP)this.uuidToPlayerMap.get(uuid);
      if (entityPlayerMP2 == entityPlayerMP) {
         this.uuidToPlayerMap.remove(uuid);
         this.playerStatFiles.remove(uuid);
      }

      this.sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.REMOVE_PLAYER, entityPlayerMP));
   }

   public void transferPlayerToDimension(EntityPlayerMP entityPlayerMP, int n) {
      int n2 = entityPlayerMP.dimension;
      WorldServer worldServer = this.mcServer.worldServerForDimension(entityPlayerMP.dimension);
      entityPlayerMP.dimension = n;
      WorldServer worldServer2 = this.mcServer.worldServerForDimension(entityPlayerMP.dimension);
      entityPlayerMP.playerNetServerHandler
         .sendPacket(
            new S07PacketRespawn(
               entityPlayerMP.dimension, entityPlayerMP.worldObj.getDifficulty(), entityPlayerMP.worldObj.getWorldInfo().getTerrainType(), entityPlayerMP.theItemInWorldManager.getGameType()
            )
         );
      worldServer.removePlayerEntityDangerously(entityPlayerMP);
      entityPlayerMP.isDead = false;
      this.transferEntityToWorld(entityPlayerMP, n2, worldServer, worldServer2);
      this.preparePlayer(entityPlayerMP, worldServer);
      entityPlayerMP.playerNetServerHandler.setPlayerLocation(entityPlayerMP.posX, entityPlayerMP.posY, entityPlayerMP.posZ, entityPlayerMP.rotationYaw, entityPlayerMP.rotationPitch);
      entityPlayerMP.theItemInWorldManager.setWorld(worldServer2);
      this.updateTimeAndWeatherForPlayer(entityPlayerMP, worldServer2);
      this.syncPlayerInventory(entityPlayerMP);

      for (PotionEffect potionEffect : entityPlayerMP.getActivePotionEffects()) {
         entityPlayerMP.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(entityPlayerMP.getEntityId(), potionEffect));
      }
   }

   public String[] getAllUsernames() {
      String[] stringArray = new String[this.playerEntityList.size()];

      for (int i = 0; i < this.playerEntityList.size(); i++) {
         stringArray[i] = ((EntityPlayerMP)this.playerEntityList.get(i)).getName();
      }

      return stringArray;
   }

   public String[] getWhitelistedPlayerNames() {
      return this.whiteListedPlayers.getKeys();
   }

   public void removePlayerFromWhitelist(GameProfile gameProfile) {
      this.whiteListedPlayers.removeEntry(gameProfile);
   }

   public void serverUpdateMountedMovingPlayer(EntityPlayerMP entityPlayerMP) {
      entityPlayerMP.getServerForPlayer().getPlayerManager().updateMountedMovingPlayer(entityPlayerMP);
   }

   public void setGameType(WorldSettings.GameType gameType) {
      this.gameType = gameType;
   }
}
