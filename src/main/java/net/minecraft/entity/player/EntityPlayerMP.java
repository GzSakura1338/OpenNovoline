package net.minecraft.entity.player;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ContainerHorseInventory;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryMerchant;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMapBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S06PacketUpdateHealth;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.network.play.server.S13PacketDestroyEntities;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.network.play.server.S26PacketMapChunkBulk;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S31PacketWindowProperty;
import net.minecraft.network.play.server.S36PacketSignEditorOpen;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.network.play.server.S42PacketCombatEvent;
import net.minecraft.network.play.server.S43PacketCamera;
import net.minecraft.network.play.server.S48PacketResourcePackSend;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.server.management.UserListOpsEntry;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.JsonSerializableSet;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.IInteractionObject;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class EntityPlayerMP extends EntityPlayer implements ICrafting {
   private String translator = "en_US";
   public final ItemInWorldManager theItemInWorldManager;
   public double managedPosX;
   private final List<Integer> destroyedItemsNetCache;
   public final MinecraftServer mcServer;
   public boolean playerConqueredTheEnd;
   private boolean wasHungry;
   private int respawnInvulnerabilityTicks;
   private final StatisticsFile statsFile;
   private int currentWindowId;
   private int lastExperience;
   public int ping;
   public final List<ChunkCoordIntPair> loadedChunks = Lists.<ChunkCoordIntPair>newLinkedList();
   private Entity spectatingEntity;
   public double managedPosZ;
   private float lastHealth;
   private EntityPlayer.EnumChatVisibility chatVisibility;
   private int lastFoodLevel;
   public boolean isChangingQuantityOnly;
   private boolean chatColours;
   private long playerLastActiveTime;
   public NetHandlerPlayServer playerNetServerHandler;
   private float combinedHealth;

   @Override
   public void onFinishedPotionEffect(PotionEffect potionEffect) {
      super.onFinishedPotionEffect(potionEffect);
      this.playerNetServerHandler.sendPacket(new S1EPacketRemoveEntityEffect(this.getEntityId(), potionEffect));
   }

   @Override
   public void addExperienceLevel(int n) {
      super.addExperienceLevel(n);
      this.lastExperience = -1;
   }

   @Override
   public void displayGUIBook(ItemStack itemStack) {
      Item item = itemStack.getItem();
      if (item == Items.written_book) {
         this.playerNetServerHandler.sendPacket(new S3FPacketCustomPayload("MC|BOpen", new PacketBuffer(Unpooled.buffer())));
      }
   }

   @Override
   public boolean canAttackPlayer(EntityPlayer entityPlayer) {
      return this.canPlayersAttack() && super.canAttackPlayer(entityPlayer);
   }

   public void setPlayerHealthUpdated() {
      this.lastHealth = -1.0E8F;
   }

   public void markPlayerActive() {
      this.playerLastActiveTime = System.currentTimeMillis();
   }

   @Override
   public void addChatMessage(IChatComponent iChatComponent) {
      this.playerNetServerHandler.sendPacket(new S02PacketChat(iChatComponent));
   }

   public StatisticsFile getStatFile() {
      return this.statsFile;
   }

   @Override
   public void updateCraftingInventory(Container container, List<ItemStack> list) {
      this.playerNetServerHandler.sendPacket(new S30PacketWindowItems(container.windowId, list));
      this.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(-1, -1, this.inventory.getItemStack()));
   }

   public IChatComponent getTabListDisplayName() {
      return null;
   }

   public Entity getSpectatingEntity() {
      return (Entity)(this.spectatingEntity == null ? this : this.spectatingEntity);
   }

   public long getLastActiveTime() {
      return this.playerLastActiveTime;
   }

   @Override
   public void displayGUIChest(IInventory iInventory) {
      if (this.openContainer != this.inventoryContainer) {
         this.closeScreen();
      }

      if (iInventory instanceof ILockableContainer) {
         ILockableContainer iLockableContainer = (ILockableContainer)iInventory;
         if (iLockableContainer.isLocked() && !this.canOpen(iLockableContainer.getLockCode()) && !this.isSpectator()) {
            this.playerNetServerHandler.sendPacket(new S02PacketChat(new ChatComponentTranslation("container.isLocked", iInventory.getDisplayName()), (byte)2));
            this.playerNetServerHandler.sendPacket(new S29PacketSoundEffect("random.door_close", this.posX, this.posY, this.posZ, 1.0F, 1.0F));
            return;
         }
      }

      this.getNextWindowId();
      if (iInventory instanceof IInteractionObject) {
         this.playerNetServerHandler
            .sendPacket(new S2DPacketOpenWindow(this.currentWindowId, ((IInteractionObject)iInventory).getGuiID(), iInventory.getDisplayName(), iInventory.getSizeInventory()));
         this.openContainer = ((IInteractionObject)iInventory).createContainer(this.inventory, this);
      } else {
         this.playerNetServerHandler
            .sendPacket(new S2DPacketOpenWindow(this.currentWindowId, "minecraft:container", iInventory.getDisplayName(), iInventory.getSizeInventory()));
         this.openContainer = new ContainerChest(this.inventory, iInventory, this);
      }

      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void onUpdate() {
      this.theItemInWorldManager.updateBlockRemoving();
      this.respawnInvulnerabilityTicks--;
      if (this.hurtResistantTime > 0) {
         this.hurtResistantTime--;
      }

      this.openContainer.detectAndSendChanges();
      if (!this.worldObj.isRemote && !this.openContainer.canInteractWith(this)) {
         this.closeScreen();
         this.openContainer = this.inventoryContainer;
      }

      while (!this.destroyedItemsNetCache.isEmpty()) {
         int n = Math.min(this.destroyedItemsNetCache.size(), Integer.MAX_VALUE);
         int[] nArray = new int[n];
         Iterator iterator = this.destroyedItemsNetCache.iterator();
         int n2 = 0;

         while (iterator.hasNext() && n2 < n) {
            nArray[n2++] = (Integer)iterator.next();
            iterator.remove();
         }

         this.playerNetServerHandler.sendPacket(new S13PacketDestroyEntities(nArray));
      }

      if (!this.loadedChunks.isEmpty()) {
         ArrayList arrayList = Lists.newArrayList();
         Iterator iterator2 = this.loadedChunks.iterator();
         ArrayList arrayList2 = Lists.newArrayList();

         while (iterator2.hasNext() && arrayList.size() < 10) {
            ChunkCoordIntPair chunkCoordIntPair = (ChunkCoordIntPair)iterator2.next();
            if (chunkCoordIntPair != null) {
               if (this.worldObj.isBlockLoaded(new BlockPos(chunkCoordIntPair.chunkXPos << 4, 0, chunkCoordIntPair.chunkZPos << 4))) {
                  Chunk chunk = this.worldObj.getChunkFromChunkCoords(chunkCoordIntPair.chunkXPos, chunkCoordIntPair.chunkZPos);
                  if (chunk.isPopulated()) {
                     arrayList.add(chunk);
                     arrayList2.addAll(
                        ((WorldServer)this.worldObj)
                           .getTileEntitiesIn(chunkCoordIntPair.chunkXPos * 16, 0, chunkCoordIntPair.chunkZPos * 16, chunkCoordIntPair.chunkXPos * 16 + 16, 256, chunkCoordIntPair.chunkZPos * 16 + 16)
                     );
                     iterator2.remove();
                  }
               }
            } else {
               iterator2.remove();
            }
         }

         if (!arrayList.isEmpty()) {
            if (arrayList.size() == 1) {
               this.playerNetServerHandler.sendPacket(new S21PacketChunkData((Chunk)arrayList.get(0), true, 65535));
            } else {
               this.playerNetServerHandler.sendPacket(new S26PacketMapChunkBulk(arrayList));
            }

            for (TileEntity tileEntity : (Iterable<TileEntity>) (arrayList2)) {
               this.sendTileEntityUpdate(tileEntity);
            }

            for (Chunk chunk2 : (Iterable<Chunk>) (arrayList)) {
               this.getServerForPlayer().getEntityTracker().sendLeashedEntitiesInChunk(this, chunk2);
            }
         }
      }

      Entity spectatingEntity = this.getSpectatingEntity();
      if (spectatingEntity != this) {
         if (!spectatingEntity.isEntityAlive()) {
            this.setSpectatingEntity(this);
         } else {
            this.setPositionAndRotation(spectatingEntity.posX, spectatingEntity.posY, spectatingEntity.posZ, spectatingEntity.rotationYaw, spectatingEntity.rotationPitch);
            this.mcServer.getConfigurationManager().serverUpdateMountedMovingPlayer(this);
            if (this.isSneaking()) {
               this.setSpectatingEntity(this);
            }
         }
      }
   }

   @Override
   public void onNewPotionEffect(PotionEffect potionEffect) {
      super.onNewPotionEffect(potionEffect);
      this.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.getEntityId(), potionEffect));
   }

   public void mountEntityAndWakeUp() {
      if (this.riddenByEntity != null) {
         this.riddenByEntity.mountEntity(this);
      }

      if (this.sleeping) {
         this.wakeUpPlayer(true, false, false);
      }
   }

   @Override
   public void trackStat(StatBase statBase) {
      if (statBase != null) {
         this.statsFile.unlockAchievement(this, statBase, 0);

         for (ScoreObjective scoreObjective : this.getWorldScoreboard().getObjectivesFromCriteria(statBase.getCriteria())) {
            this.getWorldScoreboard().getValueFromObjective(this.getName(), scoreObjective).setScorePoints(0);
         }

         if (this.statsFile.hasAchievementDataChanged()) {
            this.statsFile.sendStats(this);
         }
      }
   }

   @Override
   public boolean canCommandSenderUseCommand(int n, String string) {
      if ("seed".equals(string) && !this.mcServer.isDedicatedServer()) {
         return true;
      } else if (!"tell".equals(string) && !"help".equals(string) && !"me".equals(string) && !"trigger".equals(string)) {
         if (this.mcServer.getConfigurationManager().canSendCommands(this.getGameProfile())) {
            UserListOpsEntry userListOpsEntry = this.mcServer.getConfigurationManager().getOppedPlayers().getEntry(this.getGameProfile());
            return userListOpsEntry != null ? userListOpsEntry.getPermissionLevel() >= n : this.mcServer.getOpPermissionLevel() >= n;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   private void getNextWindowId() {
      this.currentWindowId = this.currentWindowId % 100 + 1;
   }

   public void setSpectatingEntity(Entity entity) {
      Entity spectatingEntity = this.getSpectatingEntity();
      this.spectatingEntity = (Entity)(entity == null ? this : entity);
      if (spectatingEntity != this.spectatingEntity) {
         this.playerNetServerHandler.sendPacket(new S43PacketCamera(this.spectatingEntity));
         this.setPositionAndUpdate(this.spectatingEntity.posX, this.spectatingEntity.posY, this.spectatingEntity.posZ);
      }
   }

   public EntityPlayer.EnumChatVisibility getChatVisibility() {
      return this.chatVisibility;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbtTagCompound) {
      super.readEntityFromNBT(nbtTagCompound);
      if (nbtTagCompound.hasKey("playerGameType", 99)) {
         if (MinecraftServer.getServer().getForceGamemode()) {
            this.theItemInWorldManager.setGameType(MinecraftServer.getServer().getGameType());
         } else {
            this.theItemInWorldManager.setGameType(WorldSettings.GameType.getByID(nbtTagCompound.getInteger("playerGameType")));
         }
      }
   }

   @Override
   public void displayGui(IInteractionObject iInteractionObject) {
      this.getNextWindowId();
      this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, iInteractionObject.getGuiID(), iInteractionObject.getDisplayName()));
      this.openContainer = iInteractionObject.createContainer(this.inventory, this);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   public void removeEntity(Entity entity) {
      if (entity instanceof EntityPlayer) {
         this.playerNetServerHandler.sendPacket(new S13PacketDestroyEntities(entity.getEntityId()));
      } else {
         this.destroyedItemsNetCache.add(entity.getEntityId());
      }
   }

   @Override
   public void attackTargetEntityWithCurrentItem(Entity entity) {
      if (this.theItemInWorldManager.getGameType() == WorldSettings.GameType.SPECTATOR) {
         this.setSpectatingEntity(entity);
      } else {
         super.attackTargetEntityWithCurrentItem(entity);
      }
   }

   @Override
   public BlockPos getPosition() {
      return new BlockPos(this.posX, this.posY + 0.5, this.posZ);
   }

   @Override
   public void mountEntity(Entity entity) {
      Entity entity2 = this.ridingEntity;
      super.mountEntity(entity);
      if (entity != entity2) {
         this.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, this, this.ridingEntity));
         this.playerNetServerHandler.setPlayerLocation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
      }
   }

   public void sendContainerToPlayer(Container container) {
      this.updateCraftingInventory(container, container.getInventory());
   }

   @Override
   public void clonePlayer(EntityPlayer entityPlayer, boolean flag) {
      super.clonePlayer(entityPlayer, flag);
      this.lastExperience = -1;
      this.lastHealth = -1.0F;
      this.lastFoodLevel = -1;
      this.destroyedItemsNetCache.addAll(((EntityPlayerMP)entityPlayer).destroyedItemsNetCache);
   }

   @Override
   public void sendAllWindowProperties(Container container, IInventory iInventory) {
      for (int i = 0; i < iInventory.getFieldCount(); i++) {
         this.playerNetServerHandler.sendPacket(new S31PacketWindowProperty(container.windowId, i, iInventory.getField(i)));
      }
   }

   public void addChatComponentMessage2(IChatComponent iChatComponent) {
      this.playerNetServerHandler.sendPacket(new S02PacketChat(iChatComponent));
   }

   public void handleFalling(double d, boolean flag) {
      int n = MathHelper.floor_double(this.posX);
      int n2 = MathHelper.floor_double(this.posY - 0.2F);
      int n3 = MathHelper.floor_double(this.posZ);
      BlockPos blockPos = new BlockPos(n, n2, n3);
      Block block = this.worldObj.getBlockState(blockPos).getBlock();
      if (block.getMaterial() == Material.air) {
         Block block2 = this.worldObj.getBlockState(blockPos.down()).getBlock();
         if (block2 instanceof BlockFence || block2 instanceof BlockWall || block2 instanceof BlockFenceGate) {
            blockPos = blockPos.down();
            block = this.worldObj.getBlockState(blockPos).getBlock();
         }
      }

      super.updateFallState(d, flag, block, blockPos);
   }

   @Override
   public void onItemPickup(Entity entity, int n) {
      super.onItemPickup(entity, n);
      this.openContainer.detectAndSendChanges();
   }

   @Override
   public void sendSlotContents(Container container, int n, ItemStack itemStack) {
      if (!(container.getSlot(n) instanceof SlotCrafting) && !this.isChangingQuantityOnly) {
         this.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(container.windowId, n, itemStack));
      }
   }

   @Override
   public void onItemUseFinish() {
      this.playerNetServerHandler.sendPacket(new S19PacketEntityStatus(this, (byte)9));
      super.onItemUseFinish();
   }

   @Override
   public void wakeUpPlayer(boolean flag3, boolean flag4, boolean flag) {
      if (this.isPlayerSleeping()) {
         this.getServerForPlayer().getEntityTracker().sendToAllTrackingEntityAndSelf(this, new S0BPacketAnimation(this, 2));
      }

      super.wakeUpPlayer(flag3, flag4, flag);
      if (this.playerNetServerHandler != null) {
         this.playerNetServerHandler.setPlayerLocation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbtTagCompound) {
      super.writeEntityToNBT(nbtTagCompound);
      nbtTagCompound.setInteger("playerGameType", this.theItemInWorldManager.getGameType().getID());
   }

   @Override
   public void onDeath(DamageSource damageSource) {
      if (this.worldObj.getGameRules().getBoolean("showDeathMessages")) {
         Team team = this.getTeam();
         if (team == null || team.getDeathMessageVisibility() == Team.EnumVisible.ALWAYS) {
            this.mcServer.getConfigurationManager().sendChatMsg(this.getCombatTracker().getDeathMessage());
         } else if (team.getDeathMessageVisibility() == Team.EnumVisible.HIDE_FOR_OTHER_TEAMS) {
            this.mcServer.getConfigurationManager().sendMessageToAllTeamMembers(this, this.getCombatTracker().getDeathMessage());
         } else if (team.getDeathMessageVisibility() == Team.EnumVisible.HIDE_FOR_OWN_TEAM) {
            this.mcServer.getConfigurationManager().sendMessageToTeamOrEvryPlayer(this, this.getCombatTracker().getDeathMessage());
         }
      }

      if (!this.worldObj.getGameRules().getBoolean("keepInventory")) {
         this.inventory.dropAllItems();
      }

      for (ScoreObjective scoreObjective : this.worldObj.getScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.deathCount)) {
         Score score = this.getWorldScoreboard().getValueFromObjective(this.getName(), scoreObjective);
         score.incrementScore();
      }

      EntityLivingBase attackingEntity = this.getAttackingEntity();
      if (attackingEntity != null) {
         EntityList.EntityEggInfo entityEggInfo = (EntityList.EntityEggInfo)EntityList.entityEggs.get(EntityList.getEntityID(attackingEntity));
         if (entityEggInfo != null) {
            this.triggerAchievement(entityEggInfo.entityKilledByStat);
         }

         attackingEntity.addToPlayerScore(this, this.scoreValue);
      }

      this.triggerAchievement(StatList.deathsStat);
      this.trackStat(StatList.timeSinceDeathStat);
      this.getCombatTracker().reset();
   }

   @Override
   public void updateFallState(double d, boolean flag, Block block, BlockPos blockPos) {
   }

   @Override
   public EntityPlayer.EnumStatus trySleep(BlockPos blockPos) {
      EntityPlayer.EnumStatus enumStatus = super.trySleep(blockPos);
      if (enumStatus == EntityPlayer.EnumStatus.OK) {
         S0APacketUseBed s0APacketUseBed = new S0APacketUseBed(this, blockPos);
         this.getServerForPlayer().getEntityTracker().sendToAllTrackingEntity(this, s0APacketUseBed);
         this.playerNetServerHandler.setPlayerLocation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
         this.playerNetServerHandler.sendPacket(s0APacketUseBed);
      }

      return enumStatus;
   }

   @Override
   public void setItemInUse(ItemStack itemStack, int n) {
      super.setItemInUse(itemStack, n);
      if (itemStack != null && itemStack.getItem() != null && itemStack.getItem().getItemUseAction(itemStack) == EnumAction.EAT) {
         this.getServerForPlayer().getEntityTracker().sendToAllTrackingEntityAndSelf(this, new S0BPacketAnimation(this, 3));
      }
   }

   @Override
   public void sendEndCombat() {
      super.sendEndCombat();
      this.playerNetServerHandler.sendPacket(new S42PacketCombatEvent(this.getCombatTracker(), S42PacketCombatEvent.Event.END_COMBAT));
   }

   public EntityPlayerMP(MinecraftServer minecraftServer, WorldServer worldServer, GameProfile gameProfile, ItemInWorldManager itemInWorldManager) {
      super(worldServer, gameProfile);
      this.destroyedItemsNetCache = Lists.<Integer>newLinkedList();
      this.combinedHealth = Float.MIN_VALUE;
      this.lastHealth = -1.0E8F;
      this.lastFoodLevel = -99999999;
      this.wasHungry = true;
      this.lastExperience = -99999999;
      this.respawnInvulnerabilityTicks = 60;
      this.chatColours = true;
      this.playerLastActiveTime = System.currentTimeMillis();
      this.spectatingEntity = null;
      itemInWorldManager.thisPlayerMP = this;
      this.theItemInWorldManager = itemInWorldManager;
      BlockPos spawnPoint = worldServer.getSpawnPoint();
      if (!worldServer.provider.getHasNoSky() && worldServer.getWorldInfo().getGameType() != WorldSettings.GameType.ADVENTURE) {
         int n = Math.max(5, minecraftServer.getSpawnProtectionSize() - 6);
         int n2 = MathHelper.floor_double(worldServer.getWorldBorder().getClosestDistance(spawnPoint.getX(), spawnPoint.getZ()));
         if (n2 < n) {
            n = n2;
         }

         if (n2 <= 1) {
            n = 1;
         }

         spawnPoint = worldServer.getTopSolidOrLiquidBlock(spawnPoint.add(this.rand.nextInt(n * 2) - n, 0, this.rand.nextInt(n * 2) - n));
      }

      this.mcServer = minecraftServer;
      this.statsFile = minecraftServer.getConfigurationManager().getPlayerStatsFile(this);
      this.stepHeight = 0.0F;
      this.moveToBlockPosAndAngles(spawnPoint, 0.0F, 0.0F);

      while (!worldServer.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty() && this.posY < 255.0) {
         this.setPosition(this.posX, this.posY + 1.0, this.posZ);
      }
   }

   public String getPlayerIP() {
      String string = this.playerNetServerHandler.netManager.getRemoteAddress().toString();
      string = string.substring(string.indexOf("/") + 1);
      return string.substring(0, string.indexOf(":"));
   }

   private boolean canPlayersAttack() {
      return this.mcServer.isPVPEnabled();
   }

   public void updateHeldItem() {
      if (!this.isChangingQuantityOnly) {
         this.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(-1, -1, this.inventory.getItemStack()));
      }
   }

   @Override
   public void travelToDimension(int n) {
      if (this.dimension == 1 && n == 1) {
         this.triggerAchievement(AchievementList.theEnd2);
         this.worldObj.removeEntity(this);
         this.playerConqueredTheEnd = true;
         this.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(4, 0.0F));
      } else {
         if (this.dimension == 0 && n == 1) {
            this.triggerAchievement(AchievementList.theEnd);
            BlockPos spawnCoordinate = this.mcServer.worldServerForDimension(n).getSpawnCoordinate();
            if (spawnCoordinate != null) {
               this.playerNetServerHandler.setPlayerLocation(spawnCoordinate.getX(), spawnCoordinate.getY(), spawnCoordinate.getZ(), 0.0F, 0.0F);
            }

            n = 1;
         } else {
            this.triggerAchievement(AchievementList.portal);
         }

         this.mcServer.getConfigurationManager().transferPlayerToDimension(this, n);
         this.lastExperience = -1;
         this.lastHealth = -1.0F;
         this.lastFoodLevel = -1;
      }
   }

   @Override
   public void onChangedPotionEffect(PotionEffect potionEffect, boolean flag) {
      super.onChangedPotionEffect(potionEffect, flag);
      this.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.getEntityId(), potionEffect));
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      if (this.isEntityInvulnerable(damageSource)) {
         return false;
      } else {
         boolean flag = this.mcServer.isDedicatedServer() && this.canPlayersAttack() && "fall".equals(damageSource.damageType);
         if (!flag && this.respawnInvulnerabilityTicks > 0 && damageSource != DamageSource.outOfWorld) {
            return false;
         } else {
            if (damageSource instanceof EntityDamageSource) {
               Entity entity = damageSource.getEntity();
               if (entity instanceof EntityPlayer && !this.canAttackPlayer((EntityPlayer)entity)) {
                  return false;
               }

               if (entity instanceof EntityArrow) {
                  EntityArrow entityArrow = (EntityArrow)entity;
                  if (entityArrow.shootingEntity instanceof EntityPlayer && !this.canAttackPlayer((EntityPlayer)entityArrow.shootingEntity)) {
                     return false;
                  }
               }
            }

            return super.attackEntityFrom(damageSource, f);
         }
      }
   }

   public void handleClientSettings(C15PacketClientSettings c15PacketClientSettings) {
      this.translator = c15PacketClientSettings.getLang();
      this.chatVisibility = c15PacketClientSettings.getChatVisibility();
      this.chatColours = c15PacketClientSettings.isColorsEnabled();
      this.getDataWatcher().updateObject(10, (byte)c15PacketClientSettings.getModelPartFlags());
   }

   @Override
   public void sendPlayerAbilities() {
      if (this.playerNetServerHandler != null) {
         this.playerNetServerHandler.sendPacket(new S39PacketPlayerAbilities(this.capabilities));
         this.updatePotionMetadata();
      }
   }

   @Override
   public boolean isSpectatedByPlayer(EntityPlayerMP entityPlayerMP) {
      return entityPlayerMP.isSpectator() ? this.getSpectatingEntity() == this : !this.isSpectator() && super.isSpectatedByPlayer(entityPlayerMP);
   }

   @Override
   public void onEnchantmentCritical(Entity entity) {
      this.getServerForPlayer().getEntityTracker().sendToAllTrackingEntityAndSelf(this, new S0BPacketAnimation(entity, 5));
   }

   @Override
   public void displayGUIHorse(EntityHorse entityHorse, IInventory iInventory) {
      if (this.openContainer != this.inventoryContainer) {
         this.closeScreen();
      }

      this.getNextWindowId();
      this.playerNetServerHandler
         .sendPacket(new S2DPacketOpenWindow(this.currentWindowId, "EntityHorse", iInventory.getDisplayName(), iInventory.getSizeInventory(), entityHorse.getEntityId()));
      this.openContainer = new ContainerHorseInventory(this.inventory, iInventory, entityHorse, this);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void setGameType(WorldSettings.GameType gameType) {
      this.theItemInWorldManager.setGameType(gameType);
      this.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(3, gameType.getID()));
      if (gameType == WorldSettings.GameType.SPECTATOR) {
         this.mountEntity(null);
      } else {
         this.setSpectatingEntity(this);
      }

      this.sendPlayerAbilities();
      this.markPotionsDirty();
   }

   @Override
   public void sendEnterCombat() {
      super.sendEnterCombat();
      this.playerNetServerHandler.sendPacket(new S42PacketCombatEvent(this.getCombatTracker(), S42PacketCombatEvent.Event.ENTER_COMBAT));
   }

   public void loadResourcePack(String string, String string2) {
      this.playerNetServerHandler.sendPacket(new S48PacketResourcePackSend(string, string2));
   }

   @Override
   public void setPositionAndUpdate(double d, double d2, double d3) {
      this.playerNetServerHandler.setPlayerLocation(d, d2, d3, this.rotationYaw, this.rotationPitch);
   }

   public void addSelfToInternalCraftingInventory() {
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void removeExperienceLevel(int n) {
      super.removeExperienceLevel(n);
      this.lastExperience = -1;
   }

   public WorldServer getServerForPlayer() {
      return (WorldServer)this.worldObj;
   }

   @Override
   public void closeScreen() {
      this.playerNetServerHandler.sendPacket(new S2EPacketCloseWindow(this.openContainer.windowId));
      this.closeContainer();
   }

   @Override
   public void displayVillagerTradeGui(IMerchant iMerchant) {
      this.getNextWindowId();
      this.openContainer = new ContainerMerchant(this.inventory, iMerchant, this.worldObj);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
      InventoryMerchant merchantInventory = ((ContainerMerchant)this.openContainer).getMerchantInventory();
      IChatComponent displayName = iMerchant.getDisplayName();
      this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, "minecraft:villager", displayName, merchantInventory.getSizeInventory()));
      MerchantRecipeList merchantRecipeList = iMerchant.getRecipes(this);
      if (merchantRecipeList != null) {
         PacketBuffer packetBuffer = new PacketBuffer(Unpooled.buffer());
         packetBuffer.writeInt(this.currentWindowId);
         merchantRecipeList.writeToBuf(packetBuffer);
         this.playerNetServerHandler.sendPacket(new S3FPacketCustomPayload("MC|TrList", packetBuffer));
      }
   }

   @Override
   public void onCriticalHit(Entity entity) {
      this.getServerForPlayer().getEntityTracker().sendToAllTrackingEntityAndSelf(this, new S0BPacketAnimation(entity, 4));
   }

   @Override
   public void openEditSign(TileEntitySign tileEntitySign) {
      tileEntitySign.setPlayer(this);
      this.playerNetServerHandler.sendPacket(new S36PacketSignEditorOpen(tileEntitySign.getPos()));
   }

   public void closeContainer() {
      this.openContainer.onContainerClosed(this);
      this.openContainer = this.inventoryContainer;
   }

   @Override
   public boolean isSpectator() {
      return this.theItemInWorldManager.getGameType() == WorldSettings.GameType.SPECTATOR;
   }

   public void updateBiomesExplored() {
      BiomeGenBase biomeGenBase = this.worldObj.getBiomeGenForCoords(new BlockPos(MathHelper.floor_double(this.posX), 0, MathHelper.floor_double(this.posZ)));
      String string = biomeGenBase.biomeName;
      JsonSerializableSet jsonSerializableSet = this.getStatFile().getProgress(AchievementList.exploreAllBiomes);
      if (jsonSerializableSet == null) {
         jsonSerializableSet = this.getStatFile().setProgress(AchievementList.exploreAllBiomes, new JsonSerializableSet());
      }

      jsonSerializableSet.add(string);
      if (this.getStatFile().canUnlockAchievement(AchievementList.exploreAllBiomes) && jsonSerializableSet.size() >= BiomeGenBase.explorationBiomesList.size()) {
         HashSet<BiomeGenBase> hashSet = Sets.newHashSet(BiomeGenBase.explorationBiomesList);

         for (String string2 : jsonSerializableSet) {
            hashSet.removeIf(biomeGenBase2 -> biomeGenBase2.biomeName.equals(string2));
            if (hashSet.isEmpty()) {
               break;
            }
         }

         if (hashSet.isEmpty()) {
            this.triggerAchievement(AchievementList.exploreAllBiomes);
         }
      }
   }

   @Override
   public void updatePotionMetadata() {
      if (this.isSpectator()) {
         this.resetPotionEffectMetadata();
         this.setInvisible(true);
      } else {
         super.updatePotionMetadata();
      }

      this.getServerForPlayer().getEntityTracker().updateVisibility(this);
   }

   public void setEntityActionState(float f, float f2, boolean flag, boolean flag4) {
      if (this.ridingEntity != null) {
         if (f >= -1.0F && f <= 1.0F) {
            this.moveStrafing = f;
         }

         if (f2 >= -1.0F && f2 <= 1.0F) {
            this.moveForward = f2;
         }

         this.isJumping2 = flag;
         this.setSneaking(flag4);
      }
   }

   public void onUpdateEntity() {
      try {
         super.onUpdate();

         for (int i = 0; i < this.inventory.getSizeInventory(); i++) {
            ItemStack itemStack = this.inventory.getStackInSlot(i);
            if (itemStack != null && itemStack.getItem().isMap()) {
               Packet packet = ((ItemMapBase)itemStack.getItem()).createMapDataPacket(itemStack, this.worldObj, this);
               if (packet != null) {
                  this.playerNetServerHandler.sendPacket(packet);
               }
            }
         }

         if (this.getHealth() != this.lastHealth
            || this.lastFoodLevel != this.foodStats.getFoodLevel()
            || this.foodStats.getSaturationLevel() == 0.0F != this.wasHungry) {
            this.playerNetServerHandler
               .sendPacket(new S06PacketUpdateHealth(this.getHealth(), this.foodStats.getFoodLevel(), this.foodStats.getSaturationLevel()));
            this.lastHealth = this.getHealth();
            this.lastFoodLevel = this.foodStats.getFoodLevel();
            this.wasHungry = this.foodStats.getSaturationLevel() == 0.0F;
         }

         if (this.getHealth() + this.getAbsorptionAmount() != this.combinedHealth) {
            this.combinedHealth = this.getHealth() + this.getAbsorptionAmount();

            for (ScoreObjective scoreObjective : this.getWorldScoreboard().getObjectivesFromCriteria(IScoreObjectiveCriteria.health)) {
               this.getWorldScoreboard().getValueFromObjective(this.getName(), scoreObjective).setScoreFromPlayers(Collections.singletonList(this));
            }
         }

         if (this.experienceTotal != this.lastExperience) {
            this.lastExperience = this.experienceTotal;
            this.playerNetServerHandler.sendPacket(new S1FPacketSetExperience(this.experience, this.experienceTotal, this.experienceLevel));
         }

         if (this.ticksExisted % 20 * 5 == 0 && !this.getStatFile().hasAchievementUnlocked(AchievementList.exploreAllBiomes)) {
            this.updateBiomesExplored();
         }
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Ticking player");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Player being ticked");
         this.addEntityCrashInfo(crashReportCategory);
         throw new ReportedException(crashReport);
      }
   }

   @Override
   public void sendProgressBarUpdate(Container container, int n, int n2) {
      this.playerNetServerHandler.sendPacket(new S31PacketWindowProperty(container.windowId, n, n2));
   }

   @Override
   public void addStat(StatBase statBase, int n) {
      if (statBase != null) {
         this.statsFile.increaseStat(this, statBase, n);

         for (ScoreObjective scoreObjective : this.getWorldScoreboard().getObjectivesFromCriteria(statBase.getCriteria())) {
            this.getWorldScoreboard().getValueFromObjective(this.getName(), scoreObjective).increseScore(n);
         }

         if (this.statsFile.hasAchievementDataChanged()) {
            this.statsFile.sendStats(this);
         }
      }
   }

   private void sendTileEntityUpdate(TileEntity tileEntity) {
      if (tileEntity != null) {
         Packet descriptionPacket = tileEntity.getDescriptionPacket();
         if (descriptionPacket != null) {
            this.playerNetServerHandler.sendPacket(descriptionPacket);
         }
      }
   }
}
