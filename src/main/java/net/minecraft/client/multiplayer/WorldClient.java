package net.minecraft.client.multiplayer;

import wtf.novoline.event.PlaySoundEvent;
import wtf.novoline.event.DisconnectEvent;
import wtf.novoline.event.EventBus;
import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSoundMinecart;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EntityFirework$StarterFX;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.SaveDataMemoryStorage;
import net.minecraft.world.storage.SaveHandlerMP;
import net.minecraft.world.storage.WorldInfo;
import net.optifine.BlockPosM;
import net.optifine.DynamicLights;
import net.optifine.override.PlayerControllerOF;
import net.optifine.reflect.Reflector;

public class WorldClient extends World {
   public static boolean flag;
   private final Set entityList = Sets.newHashSet();
   private BlockPosM blockPosM;
   private ChunkProviderClient clientChunkProvider;
   private final Minecraft mc;
   private boolean playerUpdate;
   private NetHandlerPlayClient sendQueue;
   private final Set entitySpawnQueue = Sets.newHashSet();
   private final Set previousActiveChunkSet;

   public static Set entitySpawnQueueOf(WorldClient worldClient) {
      return worldClient.entitySpawnQueue;
   }

   public void removeAllEntities() {
      this.getLoadedEntityList().removeAll(this.unloadedEntityList);

      for (Entity entity : this.unloadedEntityList) {
         int n = entity.chunkCoordX;
         int n2 = entity.chunkCoordZ;
         if (entity.addedToChunk && this.isChunkLoaded(n, n2, true)) {
            this.getChunkFromChunkCoords(n, n2).removeEntity(entity);
         }
      }

      for (Entity entity2 : this.unloadedEntityList) {
         this.onEntityRemoved(entity2);
      }

      this.unloadedEntityList.clear();

      for (int i = 0; i < this.getLoadedEntityList().size(); i++) {
         Entity entity3 = (Entity)this.getLoadedEntityList().get(i);
         if (entity3.ridingEntity != null) {
            if (!entity3.ridingEntity.isDead && entity3.ridingEntity.riddenByEntity == entity3) {
               continue;
            }

            entity3.ridingEntity.riddenByEntity = null;
            entity3.ridingEntity = null;
         }

         if (entity3.isDead) {
            int n3 = entity3.chunkCoordX;
            int n4 = entity3.chunkCoordZ;
            if (entity3.addedToChunk && this.isChunkLoaded(n3, n4, true)) {
               this.getChunkFromChunkCoords(n3, n4).removeEntity(entity3);
            }

            this.getLoadedEntityList().remove(i--);
            this.onEntityRemoved(entity3);
         }
      }
   }

   public boolean isPlayerUpdate() {
      return this.playerUpdate;
   }

   @Override
   public boolean spawnEntityInWorld(Entity entity) {
      boolean flag = super.spawnEntityInWorld(entity);
      this.entityList.add(entity);
      if (!flag) {
         this.entitySpawnQueue.add(entity);
      } else if (entity instanceof EntityMinecart) {
         this.mc.getSoundHandler().playSound(new MovingSoundMinecart((EntityMinecart)entity));
      }

      return flag;
   }

   public void setWorldScoreboard(Scoreboard scoreboard) {
      this.worldScoreboard = scoreboard;
   }

   @Override
   public boolean setBlockState(BlockPos blockPos, IBlockState iBlockState, int n) {
      this.playerUpdate = this.isPlayerActing();
      boolean flag = super.setBlockState(blockPos, iBlockState, n);
      this.playerUpdate = false;
      return flag;
   }

   public static Minecraft mcOf(WorldClient worldClient) {
      return worldClient.mc;
   }

   @Override
   public int getRenderDistanceChunks() {
      return this.mc.gameSettings.renderDistanceChunks;
   }

   public void playSoundAtPos(BlockPos blockPos, String string, float f, float f2, boolean flag) {
      this.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, string, f, f2, flag);
   }

   @Override
   public int getCombinedLight(BlockPos blockPos, int n) {
      int n2 = super.getCombinedLight(blockPos, n);
      if (Config.isDynamicLights()) {
         n2 = DynamicLights.getCombinedLight(blockPos, n2);
      }

      return n2;
   }

   @Override
   public IChunkProvider createChunkProvider() {
      this.clientChunkProvider = new ChunkProviderClient(this);
      return this.clientChunkProvider;
   }

   @Override
   public CrashReportCategory addWorldInfoToCrashReport(CrashReport crashReport) {
      CrashReportCategory crashReportCategory = super.addWorldInfoToCrashReport(crashReport);
      crashReportCategory.addCrashSectionCallable("Forced entities", new Callable<String>() {
         public String call() {
            return WorldClient.entityListOf(WorldClient.this).size() + " total; " + WorldClient.entityListOf(WorldClient.this).toString();
         }
      });
      crashReportCategory.addCrashSectionCallable("Retry entities", new Callable<String>() {
         public String call() {
            return WorldClient.entitySpawnQueueOf(WorldClient.this).size() + " total; " + WorldClient.entitySpawnQueueOf(WorldClient.this).toString();
         }
      });
      crashReportCategory.addCrashSectionCallable("Server brand", new Callable<String>() {
         public String call() {
            return WorldClient.mcOf(WorldClient.this).thePlayer.getClientBrand();
         }
      });
      crashReportCategory.addCrashSectionCallable(
         "Server type",
         new Callable<String>() {
            public String call() {
               return WorldClient.mcOf(WorldClient.this).getIntegratedServer() == null
                  ? "Non-integrated multiplayer server"
                  : "Integrated singleplayer server";
            }
         }
      );
      return crashReportCategory;
   }

   @Override
   public void updateBlocks() {
      super.updateBlocks();
      this.previousActiveChunkSet.retainAll(this.activeChunkSet);
      if (this.previousActiveChunkSet.size() == this.activeChunkSet.size()) {
         this.previousActiveChunkSet.clear();
      }

      int n = 0;

      for (ChunkCoordIntPair chunkCoordIntPair : this.activeChunkSet) {
         if (!this.previousActiveChunkSet.contains(chunkCoordIntPair)) {
            int n2 = chunkCoordIntPair.chunkXPos * 16;
            int n3 = chunkCoordIntPair.chunkZPos * 16;
            this.theProfiler.startSection("getChunk");
            Chunk chunk = this.getChunkFromChunkCoords(chunkCoordIntPair.chunkXPos, chunkCoordIntPair.chunkZPos);
            this.playMoodSoundAndCheckLight(n2, n3, chunk);
            this.theProfiler.endSection();
            this.previousActiveChunkSet.add(chunkCoordIntPair);
            if (++n >= 10) {
               return;
            }
         }
      }
   }

   @Override
   public void removeEntity(Entity entity) {
      super.removeEntity(entity);
      this.entityList.remove(entity);
   }

   public WorldClient(NetHandlerPlayClient netHandlerPlayClient, WorldSettings worldSettings, int n, EnumDifficulty enumDifficulty, Profiler theProfiler) {
      super(new SaveHandlerMP(), new WorldInfo(worldSettings, "MpServer"), WorldProvider.getProviderForDimension(n), theProfiler, true);
      this.mc = Minecraft.getMinecraft();
      this.previousActiveChunkSet = Sets.newHashSet();
      this.blockPosM = new BlockPosM(0, 0, 0, 3);
      this.playerUpdate = false;
      this.sendQueue = netHandlerPlayClient;
      this.getWorldInfo().setDifficulty(enumDifficulty);
      this.provider.registerWorld(this);
      this.setSpawnPoint(new BlockPos(8, 64, 8));
      this.chunkProvider = this.createChunkProvider();
      this.mapStorage = new SaveDataMemoryStorage();
      this.calculateInitialSkylight();
      this.calculateInitialWeather();
      Reflector.checkReflectorConstructor(Reflector.reflectorConstructor14, this);
      if (this.mc.playerController != null && this.mc.playerController.getClass() == PlayerControllerMP.class) {
         this.mc.playerController = new PlayerControllerOF(this.mc, netHandlerPlayClient);
      }
   }

   public void addEntityToWorld(int n, Entity entity) {
      Entity entity2 = this.getEntityByID(n);
      if (entity2 != null) {
         this.removeEntity(entity2);
      }

      this.entityList.add(entity);
      entity.setEntityId(n);
      if (!this.spawnEntityInWorld(entity)) {
         this.entitySpawnQueue.add(entity);
      }

      this.entitiesById.addKey(n, entity);
   }

   public static Set entityListOf(WorldClient worldClient) {
      return worldClient.entityList;
   }

   @Override
   public void tick() {
      super.tick();
      this.setTotalWorldTime(this.getTotalWorldTime() + 1L);
      if (this.getGameRules().getBoolean("doDaylightCycle")) {
         this.setWorldTime(this.getWorldTime() + 1L);
      }

      this.theProfiler.startSection("reEntryProcessing");

      for (int i = 0; i < 10 && !this.entitySpawnQueue.isEmpty(); i++) {
         Entity entity = (Entity)this.entitySpawnQueue.iterator().next();
         this.entitySpawnQueue.remove(entity);
         if (!this.getLoadedEntityList().contains(entity)) {
            this.spawnEntityInWorld(entity);
         }
      }

      this.theProfiler.endStartSection("chunkCache");
      this.clientChunkProvider.unloadQueuedChunks();
      this.theProfiler.endStartSection("blocks");
      this.updateBlocks();
      this.theProfiler.endSection();
   }

   private boolean isPlayerActing() {
      if (this.mc.playerController instanceof PlayerControllerOF) {
         PlayerControllerOF playerControllerOF = (PlayerControllerOF)this.mc.playerController;
         return playerControllerOF.isActing();
      } else {
         return false;
      }
   }

   @Override
   public void updateWeather() {
   }

   @Override
   public void setWorldTime(long l) {
      if (l < 0L) {
         l = -l;
         this.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
      } else {
         this.getGameRules().setOrCreateGameRule("doDaylightCycle", "true");
      }

      super.setWorldTime(l);
   }

   public void doPreChunk(int n, int n2, boolean flag) {
      if (flag) {
         this.clientChunkProvider.loadChunk(n, n2);
      } else {
         this.clientChunkProvider.unloadChunk(n, n2);
      }

      if (!flag) {
         this.markBlockRangeForRenderUpdate(n * 16, 0, n2 * 16, n * 16 + 15, 256, n2 * 16 + 15);
      }
   }

   @Override
   public void onEntityRemoved(Entity entity) {
      super.onEntityRemoved(entity);
      if (this.entityList.contains(entity)) {
         if (entity.isEntityAlive()) {
            this.entitySpawnQueue.add(entity);
         } else {
            this.entityList.remove(entity);
         }
      }
   }

   @Override
   public void makeFireworks(double d, double d2, double d3, double d4, double d5, double d6, NBTTagCompound nbtTagCompound) {
      this.mc.effectRenderer.addEffect(new EntityFirework$StarterFX(this, d, d2, d3, d4, d5, d6, this.mc.effectRenderer, nbtTagCompound));
   }

   public void doVoidFogParticles(int n, int n2, int n3) {
      int n4 = 16;
      Random random = new Random();
      ItemStack heldItem = this.mc.thePlayer.getHeldItem();
      boolean flag = this.mc.playerController.getCurrentGameType() == WorldSettings.GameType.CREATIVE
         && heldItem != null
         && Block.getBlockFromItem(heldItem.getItem()) == Blocks.barrier;
      BlockPosM blockPosM = this.blockPosM;

      for (int i = 0; i < 1000; i++) {
         int n5 = n + this.rand.nextInt(n4) - this.rand.nextInt(n4);
         int n6 = n2 + this.rand.nextInt(n4) - this.rand.nextInt(n4);
         int n7 = n3 + this.rand.nextInt(n4) - this.rand.nextInt(n4);
         blockPosM.setXyz(n5, n6, n7);
         IBlockState iBlockState = this.getBlockState(blockPosM);
         iBlockState.getBlock().randomDisplayTick(this, blockPosM, iBlockState, random);
         if (flag && iBlockState.getBlock() == Blocks.barrier) {
            this.spawnParticle(EnumParticleTypes.BARRIER, n5 + 0.5F, n6 + 0.5F, n7 + 0.5F, 0.0, 0.0, 0.0);
         }
      }
   }

   public void handleBlockPos(BlockPos blockPos, IBlockState iBlockState) {
      int n = blockPos.getX();
      int n2 = blockPos.getY();
      int n3 = blockPos.getZ();
      this.invalidateBlockReceiveRegion(n, n2, n3, n, n2, n3);
      super.setBlockState(blockPos, iBlockState, 3);
   }

   public void setNumber(int n) {
      Entity entity = this.entitiesById.removeObject(n);
      if (entity != null) {
         this.entityList.remove(entity);
         this.removeEntity(entity);
      }
   }

   public void invalidateBlockReceiveRegion(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   @Override
   public void onEntityAdded(Entity entity) {
      super.onEntityAdded(entity);
      this.entitySpawnQueue.remove(entity);
   }

   @Override
   public void playSound(double d, double d2, double d3, String string, float f, float f2, boolean flag) {
      PlaySoundEvent playSoundEvent = new PlaySoundEvent(string);
      EventBus.post(playSoundEvent);
      if (!playSoundEvent.isCancelled()) {
         double d4 = this.mc.getRenderViewEntity().getDistanceSq(d, d2, d3);
         PositionedSoundRecord positionedSoundRecord = new PositionedSoundRecord(new ResourceLocation(string), f, f2, (float)d, (float)d2, (float)d3);
         if (flag && d4 > 100.0) {
            double d5 = Math.sqrt(d4) / 40.0;
            this.mc.getSoundHandler().playDelayedSound(positionedSoundRecord, (int)(d5 * 20.0));
         } else {
            this.mc.getSoundHandler().playSound(positionedSoundRecord);
         }
      }
   }

   @Override
   public Entity getEntityByID(int n) {
      return (Entity)(n == this.mc.thePlayer.getEntityId() ? this.mc.thePlayer : super.getEntityByID(n));
   }

   @Override
   public void sendQuittingDisconnectingPacket() {
      this.sendQueue.getNetworkManager().closeChannel(new ChatComponentText("Quitting"));
      EventBus.post(new DisconnectEvent());
   }
}
