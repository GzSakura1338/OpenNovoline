package net.minecraft.world;

import wtf.novoline.event.WorldEntityAction;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.event.WorldEntityEvent;
import wtf.novoline.utils.BlockUtils;
import wtf.novoline.event.EventBus;
import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.village.VillageCollection;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldInfo;
import wtf.novoline.module.misc.Optimizations;

public abstract class World implements IBlockAccess {
   public final Profiler theProfiler;
   public boolean spawnHostileMobs;
   public final WorldProvider provider;
   private int seaLevel = 63;
   private final List<Entity> weatherEffects;
   public final int DIST_HASH_MAGIC;
   public float prevThunderingStrength;
   private final List<TileEntity> tickableTileEntities;
   private int skylightSubtracted;
   private int lastLightningBolt;
   private long cloudColour;
   public float rainingStrength;
   public MapStorage mapStorage;
   public boolean findingSpawnPoint;
   private final List<TileEntity> tileEntitiesToBeRemoved;
   public final List<Entity> unloadedEntityList;
   public Scoreboard worldScoreboard;
   private final List<Entity> loadedEntityList = Lists.<Entity>newArrayList();
   private boolean processingLoadedTiles;
   public int[] lightUpdateBlockList;
   private final Calendar theCalendar;
   public int updateLCG;
   public final boolean isRemote;
   public List<IWorldAccess> worldAccesses;
   public final ISaveHandler saveHandler;
   public float thunderingStrength;
   public final Random rand;
   public boolean scheduledUpdatesAreImmediate;
   public float prevRainingStrength;
   private final List<TileEntity> loadedTileEntityList;
   public VillageCollection villageCollectionObj;
   private final List<TileEntity> addedTileEntityList;
   private int ambientTickCountdown;
   public boolean spawnPeacefulMobs;
   private final WorldBorder worldBorder;
   private final List<EntityPlayer> playerEntities;
   public final IntHashMap<Entity> entitiesById;
   public WorldInfo worldInfo;
   public Set<ChunkCoordIntPair> activeChunkSet;
   public IChunkProvider chunkProvider;

   public int getLight(BlockPos blockPos) {
      if (blockPos.getY() < 0) {
         return 0;
      } else {
         if (blockPos.getY() >= 256) {
            blockPos = new BlockPos(blockPos.getX(), 255, blockPos.getZ());
         }

         return this.getChunkFromBlockCoords(blockPos).getLightSubtracted(blockPos, 0);
      }
   }

   public void playSoundEffect(double d, double d2, double d3, String string, float f, float f2) {
      this.worldAccesses.forEach(iWorldAccess -> iWorldAccess.playSound(string, d, d2, d3, f, f2));
   }

   public List<Entity> getWeatherEffects() {
      return this.weatherEffects;
   }

   public EnumDifficulty getDifficulty() {
      return this.getWorldInfo().getDifficulty();
   }

   public <T extends Entity> List<T> getEntitiesWithinAABB(Class<? extends T> clazz, AxisAlignedBB axisAlignedBB, Predicate<? super T> predicate) {
      int n = MathHelper.floor_double((axisAlignedBB.minX - 2.0) / 16.0);
      int n2 = MathHelper.floor_double((axisAlignedBB.maxX + 2.0) / 16.0);
      int n3 = MathHelper.floor_double((axisAlignedBB.minZ - 2.0) / 16.0);
      int n4 = MathHelper.floor_double((axisAlignedBB.maxZ + 2.0) / 16.0);
      ArrayList arrayList = Lists.newArrayList();

      for (int i = n; i <= n2; i++) {
         for (int j = n3; j <= n4; j++) {
            if (this.isChunkLoaded(i, j, true)) {
               this.getChunkFromChunkCoords(i, j).getEntitiesOfTypeWithinAAAB(clazz, axisAlignedBB, arrayList, predicate);
            }
         }
      }

      return arrayList;
   }

   public void updateBlocks() {
      this.setActivePlayerChunksAndCheckLight();
   }

   public void removeWorldAccess(IWorldAccess iWorldAccess) {
      this.worldAccesses.remove(iWorldAccess);
   }

   public <T extends Entity> T findNearestEntityWithinAABB(Class<? extends T> clazz, AxisAlignedBB axisAlignedBB, T t) {
      List list = this.getEntitiesWithinAABB(clazz, axisAlignedBB);
      Entity entity = null;
      double d = Double.MAX_VALUE;

      for (int i = 0; i < list.size(); i++) {
         Entity entity2 = (Entity)list.get(i);
         if (entity2 != t && EntitySelectors.NOT_SPECTATING.apply(entity2)) {
            double d2 = t.getDistanceSqToEntity(entity2);
            if (d2 <= d) {
               entity = entity2;
               d = d2;
            }
         }
      }

      return (T)entity;
   }

   public void setActivePlayerChunksAndCheckLight() {
      this.activeChunkSet.clear();
      this.theProfiler.startSection("buildList");

      for (int i = 0; i < this.getPlayerEntities().size(); i++) {
         EntityPlayer entityPlayer = (EntityPlayer)this.getPlayerEntities().get(i);
         int n = MathHelper.floor_double(entityPlayer.posX / 16.0);
         int n2 = MathHelper.floor_double(entityPlayer.posZ / 16.0);
         int renderDistanceChunks = this.getRenderDistanceChunks();

         for (int j = -renderDistanceChunks; j <= renderDistanceChunks; j++) {
            for (int k = -renderDistanceChunks; k <= renderDistanceChunks; k++) {
               this.activeChunkSet.add(new ChunkCoordIntPair(j + n, k + n2));
            }
         }
      }

      this.theProfiler.endSection();
      if (this.ambientTickCountdown > 0) {
         this.ambientTickCountdown--;
      }

      this.theProfiler.startSection("playerCheckLight");
      if (!Optimizations.isEnabled3() && !this.getPlayerEntities().isEmpty()) {
         int n4 = this.rand.nextInt(this.getPlayerEntities().size());
         EntityPlayer entityPlayer2 = (EntityPlayer)this.getPlayerEntities().get(n4);
         int n5 = MathHelper.floor_double(entityPlayer2.posX) + this.rand.nextInt(11) - 5;
         int n6 = MathHelper.floor_double(entityPlayer2.posY) + this.rand.nextInt(11) - 5;
         int n7 = MathHelper.floor_double(entityPlayer2.posZ) + this.rand.nextInt(11) - 5;
         this.checkLight(new BlockPos(n5, n6, n7));
      }

      this.theProfiler.endSection();
   }

   public boolean isSidePowered(BlockPos blockPos, EnumFacing enumFacing) {
      return this.getRedstonePower(blockPos, enumFacing) > 0;
   }

   public int getActualHeight() {
      return this.provider.getHasNoSky() ? 128 : 256;
   }

   public Calendar getCurrentDate() {
      if (this.getTotalWorldTime() % 600L == 0L) {
         this.theCalendar.setTimeInMillis(System.currentTimeMillis());
      }

      return this.theCalendar;
   }

   public void playMoodSoundAndCheckLight(int n, int n2, Chunk chunk) {
      this.theProfiler.endStartSection("moodSound");
      if (this.ambientTickCountdown == 0 && !this.isRemote) {
         this.updateLCG = this.updateLCG * 3 + 1013904223;
         int n3 = this.updateLCG >> 2;
         int n4 = n3 & 15;
         int n5 = n3 >> 8 & 15;
         int n6 = n3 >> 16 & 0xFF;
         BlockPos blockPos = new BlockPos(n4, n6, n5);
         Block block = chunk.getBlock(blockPos);
         n4 += n;
         n5 += n2;
         if (block.getMaterial() == Material.air && this.getLight(blockPos) <= this.rand.nextInt(8) && this.getLightFor(EnumSkyBlock.SKY, blockPos) <= 0) {
            EntityPlayer entityPlayer = this.getClosestPlayer(n4 + 0.5, n6 + 0.5, n5 + 0.5, 8.0);
            if (entityPlayer != null && entityPlayer.getDistanceSq(n4 + 0.5, n6 + 0.5, n5 + 0.5) > 4.0) {
               this.playSoundEffect(n4 + 0.5, n6 + 0.5, n5 + 0.5, "ambient.cave.cave", 0.7F, 0.8F + this.rand.nextFloat() * 0.2F);
               this.ambientTickCountdown = this.rand.nextInt(12000) + 6000;
            }
         }
      }

      this.theProfiler.endStartSection("checkLight");
      chunk.enqueueRelightChecks();
   }

   public boolean isMaterialInBB(AxisAlignedBB axisAlignedBB, Material material) {
      int n = MathHelper.floor_double(axisAlignedBB.minX);
      int n2 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
      int n3 = MathHelper.floor_double(axisAlignedBB.minY);
      int n4 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
      int n5 = MathHelper.floor_double(axisAlignedBB.minZ);
      int n6 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = n; i < n2; i++) {
         for (int j = n3; j < n4; j++) {
            for (int k = n5; k < n6; k++) {
               if (this.getBlockState(mutableBlockPos.set(i, j, k)).getBlock().getMaterial() == material) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public void makeFireworks(double d, double d2, double d3, double d4, double d5, double d6, NBTTagCompound nbtTagCompound) {
   }

   public List<AxisAlignedBB> getCollisionBoxes(AxisAlignedBB axisAlignedBB) {
      ArrayList arrayList = Lists.newArrayList();
      int n = MathHelper.floor_double(axisAlignedBB.minX);
      int n2 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
      int n3 = MathHelper.floor_double(axisAlignedBB.minY);
      int n4 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
      int n5 = MathHelper.floor_double(axisAlignedBB.minZ);
      int n6 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = n; i < n2; i++) {
         for (int j = n5; j < n6; j++) {
            if (this.isBlockLoaded(mutableBlockPos.set(i, 64, j))) {
               for (int k = n3 - 1; k < n4; k++) {
                  mutableBlockPos.set(i, k, j);
                  IBlockState iBlockState;
                  if (i >= -30000000 && i < 30000000 && j >= -30000000 && j < 30000000) {
                     iBlockState = this.getBlockState(mutableBlockPos);
                  } else {
                     iBlockState = Blocks.bedrock.getDefaultState();
                  }

                  iBlockState.getBlock().addCollisionBoxesToList(this, mutableBlockPos, iBlockState, axisAlignedBB, arrayList, null);
               }
            }
         }
      }

      return arrayList;
   }

   public EntityPlayer getClosestPlayer(double d, double d2, double d3, double d4) {
      double d5 = -1.0;
      EntityPlayer entityPlayer = null;

      for (int i = 0; i < this.getPlayerEntities().size(); i++) {
         EntityPlayer entityPlayer2 = (EntityPlayer)this.getPlayerEntities().get(i);
         if (EntitySelectors.NOT_SPECTATING.apply(entityPlayer2)) {
            double d6 = entityPlayer2.getDistanceSq(d, d2, d3);
            if ((d4 < 0.0 || d6 < d4 * d4) && (d5 == -1.0 || d6 < d5)) {
               d5 = d6;
               entityPlayer = entityPlayer2;
            }
         }
      }

      return entityPlayer;
   }

   public long getTotalWorldTime() {
      return this.worldInfo.getWorldTotalTime();
   }

   public int getStrongPower(BlockPos blockPos) {
      int n = 0;
      n = Math.max(n, this.getStrongPower(blockPos.down(), EnumFacing.DOWN));
      if (n >= 15) {
         return n;
      } else {
         n = Math.max(n, this.getStrongPower(blockPos.up(), EnumFacing.UP));
         if (n >= 15) {
            return n;
         } else {
            n = Math.max(n, this.getStrongPower(blockPos.north(), EnumFacing.NORTH));
            if (n >= 15) {
               return n;
            } else {
               n = Math.max(n, this.getStrongPower(blockPos.south(), EnumFacing.SOUTH));
               if (n >= 15) {
                  return n;
               } else {
                  n = Math.max(n, this.getStrongPower(blockPos.west(), EnumFacing.WEST));
                  if (n >= 15) {
                     return n;
                  } else {
                     n = Math.max(n, this.getStrongPower(blockPos.east(), EnumFacing.EAST));
                     return n >= 15 ? n : n;
                  }
               }
            }
         }
      }
   }

   public IBlockState computeIBlockState(double d, double d2, double d3) {
      BlockPos blockPos = new BlockPos(d, d2, d3);
      if (!this.isValid(blockPos)) {
         return Blocks.air.getDefaultState();
      } else {
         Chunk chunk = this.getChunkFromBlockCoords(blockPos);
         return chunk.getBlockState(blockPos);
      }
   }

   public void calculateInitialWeather() {
      if (this.worldInfo.isRaining()) {
         this.rainingStrength = 1.0F;
         if (this.worldInfo.isThundering()) {
            this.thunderingStrength = 1.0F;
         }
      }
   }

   public int getLight(BlockPos blockPos, boolean flag) {
      if (blockPos.getX() < -30000000 || blockPos.getZ() < -30000000 || blockPos.getX() >= 30000000 || blockPos.getZ() >= 30000000) {
         return 15;
      } else if (flag && this.getBlockState(blockPos).getBlock().getUseNeighborBrightness()) {
         int n = this.getLight(blockPos.up(), false);
         int n2 = this.getLight(blockPos.east(), false);
         int n3 = this.getLight(blockPos.west(), false);
         int n4 = this.getLight(blockPos.south(), false);
         int n5 = this.getLight(blockPos.north(), false);
         if (n2 > n) {
            n = n2;
         }

         if (n3 > n) {
            n = n3;
         }

         if (n4 > n) {
            n = n4;
         }

         if (n5 > n) {
            n = n5;
         }

         return n;
      } else if (blockPos.getY() < 0) {
         return 0;
      } else {
         if (blockPos.getY() >= 256) {
            blockPos = new BlockPos(blockPos.getX(), 255, blockPos.getZ());
         }

         Chunk chunk = this.getChunkFromBlockCoords(blockPos);
         return chunk.getLightSubtracted(blockPos, this.skylightSubtracted);
      }
   }

   public int getLastLightningBolt() {
      return this.lastLightningBolt;
   }

   public boolean isThundering() {
      return this.getThunderStrength(1.0F) > 0.9;
   }

   public void updateEntities() {
      this.theProfiler.startSection("entities");
      this.theProfiler.startSection("global");

      for (int i = 0; i < this.getWeatherEffects().size(); i++) {
         Entity entity = (Entity)this.getWeatherEffects().get(i);

         try {
            entity.ticksExisted++;
            entity.onUpdate();
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Ticking entity");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Entity being ticked");
            if (entity == null) {
               crashReportCategory.addCrashSection("Entity", "~~NULL~~");
            } else {
               entity.addEntityCrashInfo(crashReportCategory);
            }

            throw new ReportedException(crashReport);
         }

         if (entity.isDead) {
            this.getWeatherEffects().remove(i--);
         }
      }

      this.theProfiler.endStartSection("remove");
      this.getLoadedEntityList().removeAll(this.unloadedEntityList);

      for (int j = 0; j < this.unloadedEntityList.size(); j++) {
         Entity entity2 = (Entity)this.unloadedEntityList.get(j);
         int n = entity2.chunkCoordX;
         int n2 = entity2.chunkCoordZ;
         if (entity2.addedToChunk && this.isChunkLoaded(n, n2, true)) {
            this.getChunkFromChunkCoords(n, n2).removeEntity(entity2);
         }
      }

      for (int k = 0; k < this.unloadedEntityList.size(); k++) {
         this.onEntityRemoved((Entity)this.unloadedEntityList.get(k));
      }

      this.unloadedEntityList.clear();
      this.theProfiler.endStartSection("regular");

      for (int l = 0; l < this.getLoadedEntityList().size(); l++) {
         Entity entity3 = (Entity)this.getLoadedEntityList().get(l);
         if (entity3.ridingEntity != null) {
            if (!entity3.ridingEntity.isDead && entity3.ridingEntity.riddenByEntity == entity3) {
               continue;
            }

            entity3.ridingEntity.riddenByEntity = null;
            entity3.ridingEntity = null;
         }

         this.theProfiler.startSection("tick");
         if (!entity3.isDead) {
            try {
               this.updateEntity(entity3);
            } catch (Throwable throwable2) {
               CrashReport crashReport2 = CrashReport.makeCrashReport(throwable2, "Ticking entity");
               CrashReportCategory crashReportCategory2 = crashReport2.makeCategory("Entity being ticked");
               entity3.addEntityCrashInfo(crashReportCategory2);
               throw new ReportedException(crashReport2);
            }
         }

         this.theProfiler.endSection();
         this.theProfiler.startSection("remove");
         if (entity3.isDead) {
            int n3 = entity3.chunkCoordX;
            int n4 = entity3.chunkCoordZ;
            if (entity3.addedToChunk && this.isChunkLoaded(n3, n4, true)) {
               this.getChunkFromChunkCoords(n3, n4).removeEntity(entity3);
            }

            this.getLoadedEntityList().remove(l--);
            this.onEntityRemoved(entity3);
         }

         this.theProfiler.endSection();
      }

      this.theProfiler.endStartSection("blockEntities");
      this.processingLoadedTiles = true;
      Iterator iterator = this.getLoadedTileEntityList().iterator();

      while (iterator.hasNext()) {
         TileEntity tileEntity = (TileEntity)iterator.next();
         if (!tileEntity.isInvalid() && tileEntity.hasWorldObj()) {
            BlockPos pos = tileEntity.getPos();
            if (this.isBlockLoaded(pos) && this.worldBorder.contains(pos)) {
               try {
                  ((ITickable)tileEntity).update();
               } catch (Throwable throwable3) {
                  CrashReport crashReport3 = CrashReport.makeCrashReport(throwable3, "Ticking block entity");
                  CrashReportCategory crashReportCategory3 = crashReport3.makeCategory("Block entity being ticked");
                  tileEntity.addInfoToCrashReport(crashReportCategory3);
                  throw new ReportedException(crashReport3);
               }
            }
         }

         if (tileEntity.isInvalid()) {
            iterator.remove();
            this.getTickableTileEntities().remove(tileEntity);
            if (this.isBlockLoaded(tileEntity.getPos())) {
               this.getChunkFromBlockCoords(tileEntity.getPos()).removeTileEntity(tileEntity.getPos());
            }
         }
      }

      this.processingLoadedTiles = false;
      if (!this.tileEntitiesToBeRemoved.isEmpty()) {
         this.getLoadedTileEntityList().removeAll(this.tileEntitiesToBeRemoved);
         this.getTickableTileEntities().removeAll(this.tileEntitiesToBeRemoved);
         this.tileEntitiesToBeRemoved.clear();
      }

      this.theProfiler.endStartSection("pendingBlockEntities");
      if (!this.addedTileEntityList.isEmpty()) {
         for (int m = 0; m < this.addedTileEntityList.size(); m++) {
            TileEntity tileEntity2 = (TileEntity)this.addedTileEntityList.get(m);
            if (!tileEntity2.isInvalid()) {
               if (!this.getTickableTileEntities().contains(tileEntity2)) {
                  this.setTileEntity(tileEntity2);
               }

               if (this.isBlockLoaded(tileEntity2.getPos())) {
                  this.getChunkFromBlockCoords(tileEntity2.getPos()).addTileEntity(tileEntity2.getPos(), tileEntity2);
               }

               this.markBlockForUpdate(tileEntity2.getPos());
            }
         }

         this.addedTileEntityList.clear();
      }

      this.theProfiler.endSection();
      this.theProfiler.endSection();
   }

   public IChunkProvider getChunkProvider() {
      return this.chunkProvider;
   }

   public World init() {
      return this;
   }

   public float getBlockDensity(Vec3d vec3d, AxisAlignedBB axisAlignedBB) {
      double d = 1.0 / ((axisAlignedBB.maxX - axisAlignedBB.minX) * 2.0 + 1.0);
      double d2 = 1.0 / ((axisAlignedBB.maxY - axisAlignedBB.minY) * 2.0 + 1.0);
      double d3 = 1.0 / ((axisAlignedBB.maxZ - axisAlignedBB.minZ) * 2.0 + 1.0);
      double d4 = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
      double d5 = (1.0 - Math.floor(1.0 / d3) * d3) / 2.0;
      if (d >= 0.0 && d2 >= 0.0 && d3 >= 0.0) {
         int n = 0;
         int n2 = 0;

         for (float f = 0.0F; f <= 1.0F; f = (float)(f + d)) {
            for (float f2 = 0.0F; f2 <= 1.0F; f2 = (float)(f2 + d2)) {
               for (float f3 = 0.0F; f3 <= 1.0F; f3 = (float)(f3 + d3)) {
                  double d6 = axisAlignedBB.minX + (axisAlignedBB.maxX - axisAlignedBB.minX) * f;
                  double d7 = axisAlignedBB.minY + (axisAlignedBB.maxY - axisAlignedBB.minY) * f2;
                  double d8 = axisAlignedBB.minZ + (axisAlignedBB.maxZ - axisAlignedBB.minZ) * f3;
                  if (this.rayTraceBlocks(new Vec3d(d6 + d4, d7, d8 + d5), vec3d) == null) {
                     n++;
                  }

                  n2++;
               }
            }
         }

         return (float)n / n2;
      } else {
         return 0.0F;
      }
   }

   public EntityPlayer getClosestPlayerToEntity(Entity entity, double d) {
      return this.getClosestPlayer(entity.posX, entity.posY, entity.posZ, d);
   }

   public boolean isFlammableWithin(AxisAlignedBB axisAlignedBB) {
      int n = MathHelper.floor_double(axisAlignedBB.minX);
      int n2 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
      int n3 = MathHelper.floor_double(axisAlignedBB.minY);
      int n4 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
      int n5 = MathHelper.floor_double(axisAlignedBB.minZ);
      int n6 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
      if (this.isAreaLoaded(n, n3, n5, n2, n4, n6, true)) {
         BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

         for (int i = n; i < n2; i++) {
            for (int j = n3; j < n4; j++) {
               for (int k = n5; k < n6; k++) {
                  Block block = this.getBlockState(mutableBlockPos.set(i, j, k)).getBlock();
                  if (block == Blocks.fire || block == Blocks.flowing_lava || block == Blocks.lava) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public BlockPos getStrongholdPos(String string, BlockPos blockPos) {
      return this.getChunkProvider().getStrongholdGen(this, string, blockPos);
   }

   public int getRedstonePower(BlockPos blockPos, EnumFacing enumFacing) {
      IBlockState iBlockState = this.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      return block.isNormalCube() ? this.getStrongPower(blockPos) : block.getWeakPower(this, blockPos, iBlockState, enumFacing);
   }

   public boolean canBlockBePlaced(Block block, BlockPos blockPos, boolean flag, EnumFacing enumFacing, Entity entity, ItemStack itemStack) {
      Block block2 = this.getBlockState(blockPos).getBlock();
      AxisAlignedBB axisAlignedBB = flag ? null : block.getCollisionBoundingBox(this, blockPos, block.getDefaultState());
      return (axisAlignedBB == null || this.checkNoEntityCollision(axisAlignedBB, entity))
         && (block2.getMaterial() == Material.circuits && block == Blocks.anvil || block2.getMaterial().isReplaceable() && block.canReplace(this, blockPos, enumFacing, itemStack));
   }

   public void addBlockEvent(BlockPos blockPos, Block block, int n, int n2) {
      block.onBlockEventReceived(this, blockPos, this.getBlockState(blockPos), n, n2);
   }

   public boolean canBlockFreezeNoWater(BlockPos blockPos) {
      return this.canBlockFreeze(blockPos, true);
   }

   public void playAuxSFXAtEntity(EntityPlayer entityPlayer, int n, BlockPos blockPos, int n2) {
      try {
         for (int i = 0; i < this.worldAccesses.size(); i++) {
            ((IWorldAccess)this.worldAccesses.get(i)).playAuxSFX(entityPlayer, n, blockPos, n2);
         }
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Playing level event");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Level event being played");
         crashReportCategory.addCrashSection("Block coordinates", CrashReportCategory.getCoordinateInfo(blockPos));
         crashReportCategory.addCrashSection("Event source", entityPlayer);
         crashReportCategory.addCrashSection("Event type", n);
         crashReportCategory.addCrashSection("Event data", n2);
         throw new ReportedException(crashReport);
      }
   }

   public boolean canBlockSeeSky(BlockPos blockPos) {
      if (blockPos.getY() >= this.getSeaLevel()) {
         return this.canSeeSky(blockPos);
      } else {
         BlockPos blockPos2 = new BlockPos(blockPos.getX(), this.getSeaLevel(), blockPos.getZ());
         if (!this.canSeeSky(blockPos2)) {
            return false;
         } else {
            for (BlockPos blockPos3 = blockPos2.down(); blockPos3.getY() > blockPos.getY(); blockPos3 = blockPos3.down()) {
               Block block = this.getBlockState(blockPos3).getBlock();
               if (block.getLightOpacity() > 0 && !block.getMaterial().isLiquid()) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   public boolean checkNoEntityCollision(AxisAlignedBB axisAlignedBB, Entity entity) {
      List list = this.getEntitiesWithinAABBExcludingEntity(null, axisAlignedBB);

      for (int i = 0; i < list.size(); i++) {
         Entity entity2 = (Entity)list.get(i);
         if (!entity2.isDead && entity2.preventEntitySpawning && entity2 != entity && (entity == null || entity.ridingEntity != entity2 && entity.riddenByEntity != entity2)) {
            return false;
         }
      }

      return true;
   }

   public BlockPos getHeight(BlockPos blockPos) {
      int n;
      if (blockPos.getX() >= -30000000 && blockPos.getZ() >= -30000000 && blockPos.getX() < 30000000 && blockPos.getZ() < 30000000) {
         if (this.isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4, true)) {
            n = this.getChunkFromChunkCoords(blockPos.getX() >> 4, blockPos.getZ() >> 4).getHeightValue(blockPos.getX() & 15, blockPos.getZ() & 15);
         } else {
            n = 0;
         }
      } else {
         n = this.getSeaLevel() + 1;
      }

      return new BlockPos(blockPos.getX(), n, blockPos.getZ());
   }

   public boolean isBlockTickPending(BlockPos blockPos, Block block) {
      return false;
   }

   public int getChunksLowestHorizon(int n, int n2) {
      if (n >= -30000000 && n2 >= -30000000 && n < 30000000 && n2 < 30000000) {
         if (!this.isChunkLoaded(n >> 4, n2 >> 4, true)) {
            return 0;
         } else {
            Chunk chunk = this.getChunkFromChunkCoords(n >> 4, n2 >> 4);
            return chunk.getLowestHeight();
         }
      } else {
         return this.getSeaLevel() + 1;
      }
   }

   public DifficultyInstance getDifficultyForLocation(BlockPos blockPos) {
      long l = 0L;
      float f = 0.0F;
      if (this.isBlockLoaded(blockPos)) {
         f = this.getCurrentMoonPhaseFactor();
         l = this.getChunkFromBlockCoords(blockPos).getInhabitedTime();
      }

      return new DifficultyInstance(this.getDifficulty(), this.getWorldTime(), l, f);
   }

   private void spawnParticle(int n, boolean flag, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).spawnParticle(n, flag, d, d2, d3, d4, d5, d6, nArray);
      }
   }

   public Chunk getChunkFromBlockCoords(BlockPos blockPos) {
      return this.getChunkFromChunkCoords(blockPos.getX() >> 4, blockPos.getZ() >> 4);
   }

   public void joinEntityInSurroundings(Entity entity) {
      int n = MathHelper.floor_double(entity.posX / 16.0);
      int n2 = MathHelper.floor_double(entity.posZ / 16.0);
      int n3 = 2;

      for (int i = n - n3; i <= n + n3; i++) {
         for (int j = n2 - n3; j <= n2 + n3; j++) {
            this.getChunkFromChunkCoords(i, j);
         }
      }

      if (!this.getLoadedEntityList().contains(entity)) {
         this.getLoadedEntityList().add(entity);
      }
   }

   public boolean canBlockFreeze(BlockPos blockPos, boolean flag) {
      BiomeGenBase biomeGenBase = this.getBiomeGenForCoords(blockPos);
      float f = biomeGenBase.getFloatTemperature(blockPos);
      if (!(f > 0.15F) && blockPos.getY() >= 0 && blockPos.getY() < 256 && this.getLightFor(EnumSkyBlock.BLOCK, blockPos) < 10) {
         IBlockState iBlockState = this.getBlockState(blockPos);
         Block block = iBlockState.getBlock();
         if ((block == Blocks.water || block == Blocks.flowing_water) && (Integer)iBlockState.getValue(BlockLiquid.LEVEL) == 0) {
            if (!flag) {
               return true;
            }

            boolean flag2 = this.isWater(blockPos.west()) && this.isWater(blockPos.east()) && this.isWater(blockPos.north()) && this.isWater(blockPos.south());
            return !flag2;
         }
      }

      return false;
   }

   public EntityPlayer getPlayerEntityByUUID(UUID uuid) {
      for (int i = 0; i < this.getPlayerEntities().size(); i++) {
         EntityPlayer entityPlayer = (EntityPlayer)this.getPlayerEntities().get(i);
         if (uuid.equals(entityPlayer.getUUID())) {
            return entityPlayer;
         }
      }

      return null;
   }

   public void updateAllPlayersSleepingFlag() {
   }

   public CrashReportCategory addWorldInfoToCrashReport(CrashReport crashReport) {
      CrashReportCategory crashReportCategory = crashReport.makeCategoryDepth("Affected level", 1);
      crashReportCategory.addCrashSection("Level name", this.worldInfo == null ? "????" : this.worldInfo.getWorldName());
      crashReportCategory.addCrashSectionCallable("All players", () -> this.getPlayerEntities().size() + " total; " + this.getPlayerEntities().toString());
      crashReportCategory.addCrashSectionCallable("Chunk stats", () -> this.chunkProvider.makeString());

      try {
         this.worldInfo.addToCrashReport(crashReportCategory);
      } catch (Throwable throwable) {
         crashReportCategory.addCrashSectionThrowable("Level Data Unobtainable", throwable);
      }

      return crashReportCategory;
   }

   public void updateComparatorOutputLevel(BlockPos blockPos, Block block) {
      for (Object object : EnumFacing.Plane.HORIZONTAL) {
         BlockPos blockPos2 = blockPos.offset((EnumFacing)object);
         if (this.isBlockLoaded(blockPos2)) {
            IBlockState iBlockState = this.getBlockState(blockPos2);
            if (Blocks.unpowered_comparator.isAssociated(iBlockState.getBlock())) {
               iBlockState.getBlock().onNeighborBlockChange(this, blockPos2, iBlockState, block);
            } else if (iBlockState.getBlock().isNormalCube()) {
               blockPos2 = blockPos2.offset((EnumFacing)object);
               iBlockState = this.getBlockState(blockPos2);
               if (Blocks.unpowered_comparator.isAssociated(iBlockState.getBlock())) {
                  iBlockState.getBlock().onNeighborBlockChange(this, blockPos2, iBlockState, block);
               }
            }
         }
      }
   }

   public BlockPos getPrecipitationHeight(BlockPos blockPos) {
      return this.getChunkFromBlockCoords(blockPos).getPrecipitationHeight(blockPos);
   }

   public void onEntityAdded(Entity entity) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).onEntityAdded(entity);
      }

      EventBus.post(new WorldEntityEvent(entity, WorldEntityAction.ADD));
   }

   public void setSkylightSubtracted(int n) {
      this.skylightSubtracted = n;
   }

   public GameRules getGameRules() {
      return this.worldInfo.getGameRulesInstance();
   }

   public void notifyBlockOfStateChange(BlockPos blockPos, Block block) {
      if (!this.isRemote) {
         IBlockState iBlockState = this.getBlockState(blockPos);

         try {
            iBlockState.getBlock().onNeighborBlockChange(this, blockPos, iBlockState, block);
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Exception while updating neighbours");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Block being updated");
            crashReportCategory.addCrashSectionCallable("Source block type", () -> {
               try {
                  return String.format("ID #%d (%s // %s)", Block.getIdFromBlock(block), block.getUnlocalizedName(), block.getClass().getCanonicalName());
               } catch (Throwable throwable2) {
                  return "ID #" + Block.getIdFromBlock(block);
               }
            });
            CrashReportCategory.addBlockInfo(crashReportCategory, blockPos, iBlockState);
            throw new ReportedException(crashReport);
         }
      }
   }

   public int getHeight() {
      return 256;
   }

   public void setLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos, int n) {
      if (this.isValid(blockPos) && this.isBlockLoaded(blockPos)) {
         Chunk chunk = this.getChunkFromBlockCoords(blockPos);
         chunk.setLightFor(enumSkyBlock, blockPos, n);
         this.notifyLightSet(blockPos);
      }
   }

   public boolean isInsideBorder(WorldBorder worldBorder, Entity entity) {
      double d = worldBorder.minX();
      double d2 = worldBorder.minZ();
      double d3 = worldBorder.maxX();
      double d4 = worldBorder.maxZ();
      if (entity.isOutsideBorder()) {
         d++;
         d2++;
         d3--;
         d4--;
      } else {
         d--;
         d2--;
         d3++;
         d4++;
      }

      return entity.posX > d && entity.posX < d3 && entity.posZ > d2 && entity.posZ < d4;
   }

   public void spawnParticle(EnumParticleTypes enumParticleTypes, boolean flag, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
      this.spawnParticle(enumParticleTypes.getParticleID(), enumParticleTypes.getShouldIgnoreRange() | flag, d, d2, d3, d4, d5, d6, nArray);
   }

   public BlockPos getTopSolidOrLiquidBlock(BlockPos blockPos) {
      Chunk chunk = this.getChunkFromBlockCoords(blockPos);
      BlockPos blockPos2 = new BlockPos(blockPos.getX(), chunk.getTopFilledSegment() + 16, blockPos.getZ());

      while (blockPos2.getY() >= 0) {
         BlockPos blockPos3 = blockPos2.down();
         Material material = chunk.getBlock(blockPos3).getMaterial();
         if (material.blocksMovement() && material != Material.leaves) {
            break;
         }

         blockPos2 = blockPos3;
      }

      return blockPos2;
   }

   public void addTileEntities(Collection<TileEntity> collection) {
      if (this.processingLoadedTiles) {
         this.addedTileEntityList.addAll(collection);
      } else {
         for (TileEntity tileEntity : collection) {
            this.getTickableTileEntities().add(tileEntity);
            if (tileEntity instanceof ITickable) {
               this.getLoadedTileEntityList().add(tileEntity);
            }
         }
      }
   }

   public boolean isBlockModifiable(EntityPlayer entityPlayer, BlockPos blockPos) {
      return true;
   }

   public void markBlocksDirtyVertical(int n, int n2, int n3, int n4) {
      if (n3 > n4) {
         int n5 = n4;
         n4 = n3;
         n3 = n5;
      }

      if (!this.provider.getHasNoSky()) {
         for (int i = n3; i <= n4; i++) {
            this.checkLightFor(EnumSkyBlock.SKY, new BlockPos(n, i, n2));
         }
      }

      this.markBlockRangeForRenderUpdate(n, n3, n2, n, n4, n2);
   }

   public void notifyNeighborsOfStateExcept(BlockPos blockPos, Block block, EnumFacing enumFacing) {
      if (enumFacing != EnumFacing.WEST) {
         this.notifyBlockOfStateChange(blockPos.west(), block);
      }

      if (enumFacing != EnumFacing.EAST) {
         this.notifyBlockOfStateChange(blockPos.east(), block);
      }

      if (enumFacing != EnumFacing.DOWN) {
         this.notifyBlockOfStateChange(blockPos.down(), block);
      }

      if (enumFacing != EnumFacing.UP) {
         this.notifyBlockOfStateChange(blockPos.up(), block);
      }

      if (enumFacing != EnumFacing.NORTH) {
         this.notifyBlockOfStateChange(blockPos.north(), block);
      }

      if (enumFacing != EnumFacing.SOUTH) {
         this.notifyBlockOfStateChange(blockPos.south(), block);
      }
   }

   public abstract int getRenderDistanceChunks();

   public int getSkylightSubtracted() {
      return this.skylightSubtracted;
   }

   public int getLightFromNeighborsFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos) {
      if (this.provider.getHasNoSky() && enumSkyBlock == EnumSkyBlock.SKY) {
         return 0;
      } else {
         if (blockPos.getY() < 0) {
            blockPos = new BlockPos(blockPos.getX(), 0, blockPos.getZ());
         }

         if (!this.isValid(blockPos)) {
            return enumSkyBlock.defaultLightValue;
         } else if (!this.isBlockLoaded(blockPos)) {
            return enumSkyBlock.defaultLightValue;
         } else if (this.getBlockState(blockPos).getBlock().getUseNeighborBrightness()) {
            int n = this.getLightFor(enumSkyBlock, blockPos.up());
            int n2 = this.getLightFor(enumSkyBlock, blockPos.east());
            int n3 = this.getLightFor(enumSkyBlock, blockPos.west());
            int n4 = this.getLightFor(enumSkyBlock, blockPos.south());
            int n5 = this.getLightFor(enumSkyBlock, blockPos.north());
            if (n2 > n) {
               n = n2;
            }

            if (n3 > n) {
               n = n3;
            }

            if (n4 > n) {
               n = n4;
            }

            if (n5 > n) {
               n = n5;
            }

            return n;
         } else {
            Chunk chunk = this.getChunkFromBlockCoords(blockPos);
            return chunk.getLightFor(enumSkyBlock, blockPos);
         }
      }
   }

   public abstract IChunkProvider createChunkProvider();

   public void setTotalWorldTime(long l) {
      this.worldInfo.setWorldTotalTime(l);
   }

   public boolean isBlockFullCube(BlockPos blockPos) {
      IBlockState iBlockState = this.getBlockState(blockPos);
      AxisAlignedBB axisAlignedBB = iBlockState.getBlock().getCollisionBoundingBox(this, blockPos, iBlockState);
      return axisAlignedBB != null && axisAlignedBB.getAverageEdgeLength() >= 1.0;
   }

   public void setSpawnPoint(BlockPos blockPos) {
      this.worldInfo.setSpawn(blockPos);
   }

   public boolean isAreaLoaded(BlockPos blockPos, int n) {
      return this.isAreaLoaded(blockPos, n, true);
   }

   public boolean isRaining() {
      return this.getRainStrength(1.0F) > 0.2;
   }

   public Block computeBlock(double d, double d2, double d3) {
      return this.computeBlock((int)d, (int)d2, (int)d3);
   }

   public void markTileEntityForRemoval(TileEntity tileEntity) {
      this.tileEntitiesToBeRemoved.add(tileEntity);
   }

   public boolean isAreaLoaded(BlockPos blockPos, int n, boolean flag) {
      return this.isAreaLoaded(blockPos.getX() - n, blockPos.getY() - n, blockPos.getZ() - n, blockPos.getX() + n, blockPos.getY() + n, blockPos.getZ() + n, flag);
   }

   public WorldChunkManager getWorldChunkManager() {
      return this.provider.getWorldChunkManager();
   }

   public void setState(boolean flag) {
   }

   public boolean isFindingSpawnPoint() {
      return this.findingSpawnPoint;
   }

   public void playSound(double d, double d2, double d3, String string, float f, float f2, boolean flag) {
   }

   public long getWorldTime() {
      return this.worldInfo.getWorldTime();
   }

   public void markChunkDirty(BlockPos blockPos, TileEntity tileEntity) {
      if (this.isBlockLoaded(blockPos)) {
         this.getChunkFromBlockCoords(blockPos).setChunkModified();
      }
   }

   public int getSeaLevel() {
      return this.seaLevel;
   }

   public void removeEntity(Entity entity) {
      if (entity.riddenByEntity != null) {
         entity.riddenByEntity.mountEntity(null);
      }

      if (entity.ridingEntity != null) {
         entity.mountEntity(null);
      }

      entity.setDead();
      if (entity instanceof EntityPlayer) {
         this.getPlayerEntities().remove(entity);
         this.updateAllPlayersSleepingFlag();
         this.onEntityRemoved(entity);
      }
   }

   public boolean isBlockinHighHumidity(BlockPos blockPos) {
      BiomeGenBase biomeGenBase = this.getBiomeGenForCoords(blockPos);
      return biomeGenBase.isHighHumidity();
   }

   public void notifyLightSet(BlockPos blockPos) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).notifyLightSet(blockPos);
      }
   }

   public List<TileEntity> getTickableTileEntities() {
      return this.tickableTileEntities;
   }

   public float getStarBrightness(float f) {
      float f2 = this.getCelestialAngle(f);
      float f3 = 1.0F - (MathHelper.cos(f2 * (float) Math.PI * 2.0F) * 2.0F + 0.25F);
      f3 = MathHelper.clamp_float(f3, 0.0F, 1.0F);
      return f3 * f3 * 0.5F;
   }

   public void setTileEntity(BlockPos blockPos, TileEntity tileEntity) {
      if (tileEntity != null && !tileEntity.isInvalid()) {
         if (this.processingLoadedTiles) {
            tileEntity.setPos(blockPos);
            Iterator iterator = this.addedTileEntityList.iterator();

            while (iterator.hasNext()) {
               TileEntity tileEntity2 = (TileEntity)iterator.next();
               if (tileEntity2.getPos().equals(blockPos)) {
                  tileEntity2.invalidate();
                  iterator.remove();
               }
            }

            this.addedTileEntityList.add(tileEntity);
         } else {
            this.setTileEntity(tileEntity);
            this.getChunkFromBlockCoords(blockPos).addTileEntity(blockPos, tileEntity);
         }
      }
   }

   public void tick() {
      this.updateWeather();
   }

   public void handleEntity(Entity entity, double d, double d2, double d3, float f, boolean flag, boolean flag2) {
      Explosion explosion = new Explosion(this, entity, d, d2, d3, f, flag, flag2);
      explosion.doExplosionA();
      explosion.doExplosionB(true);
   }

   public List<Entity> getLoadedEntityList() {
      return this.loadedEntityList;
   }

   public void checkSessionLock() throws MinecraftException {
      this.saveHandler.checkSessionLock();
   }

   public boolean checkNoEntityCollision(AxisAlignedBB axisAlignedBB) {
      return this.checkNoEntityCollision(axisAlignedBB, null);
   }

   public void updateWeather() {
      if (!this.provider.getHasNoSky() && !this.isRemote) {
         int cleanWeatherTime = this.worldInfo.getCleanWeatherTime();
         if (cleanWeatherTime > 0) {
            this.worldInfo.setCleanWeatherTime(--cleanWeatherTime);
            this.worldInfo.setThunderTime(this.worldInfo.isThundering() ? 1 : 2);
            this.worldInfo.setRainTime(this.worldInfo.isRaining() ? 1 : 2);
         }

         int thunderTime = this.worldInfo.getThunderTime();
         if (thunderTime <= 0) {
            if (this.worldInfo.isThundering()) {
               this.worldInfo.setThunderTime(this.rand.nextInt(12000) + 3600);
            } else {
               this.worldInfo.setThunderTime(this.rand.nextInt(168000) + 12000);
            }
         } else {
            this.worldInfo.setThunderTime(--thunderTime);
            if (thunderTime <= 0) {
               this.worldInfo.setThundering(!this.worldInfo.isThundering());
            }
         }

         this.prevThunderingStrength = this.thunderingStrength;
         if (this.worldInfo.isThundering()) {
            this.thunderingStrength = (float)(this.thunderingStrength + 0.01);
         } else {
            this.thunderingStrength = (float)(this.thunderingStrength - 0.01);
         }

         this.thunderingStrength = MathHelper.clamp_float(this.thunderingStrength, 0.0F, 1.0F);
         int rainTime = this.worldInfo.getRainTime();
         if (rainTime <= 0) {
            if (this.worldInfo.isRaining()) {
               this.worldInfo.setRainTime(this.rand.nextInt(12000) + 12000);
            } else {
               this.worldInfo.setRainTime(this.rand.nextInt(168000) + 12000);
            }
         } else {
            this.worldInfo.setRainTime(--rainTime);
            if (rainTime <= 0) {
               this.worldInfo.setRaining(!this.worldInfo.isRaining());
            }
         }

         this.prevRainingStrength = this.rainingStrength;
         if (this.worldInfo.isRaining()) {
            this.rainingStrength = (float)(this.rainingStrength + 0.01);
         } else {
            this.rainingStrength = (float)(this.rainingStrength - 0.01);
         }

         this.rainingStrength = MathHelper.clamp_float(this.rainingStrength, 0.0F, 1.0F);
      }
   }

   public EntityPlayer computeEntityPlayer(String string) {
      for (int i = 0; i < this.getPlayerEntities().size(); i++) {
         EntityPlayer entityPlayer = (EntityPlayer)this.getPlayerEntities().get(i);
         if (string.equalsIgnoreCase(entityPlayer.getName())) {
            return entityPlayer;
         }
      }

      return null;
   }

   public void setThunderStrength(float f) {
      this.prevThunderingStrength = f;
      this.thunderingStrength = f;
   }

   public Block getGroundAboveSeaLevel(BlockPos blockPos) {
      BlockPos blockPos2 = new BlockPos(blockPos.getX(), this.getSeaLevel(), blockPos.getZ());

      while (!this.isAirBlock(blockPos2.up())) {
         blockPos2 = blockPos2.up();
      }

      return this.getBlockState(blockPos2).getBlock();
   }

   public void updateBlockTick(BlockPos blockPos, Block block, int n, int n2) {
   }

   public VillageCollection getVillageCollection() {
      return this.villageCollectionObj;
   }

   public boolean isAABBInMaterial(AxisAlignedBB axisAlignedBB, Material material) {
      int n = MathHelper.floor_double(axisAlignedBB.minX);
      int n2 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
      int n3 = MathHelper.floor_double(axisAlignedBB.minY);
      int n4 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
      int n5 = MathHelper.floor_double(axisAlignedBB.minZ);
      int n6 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = n; i < n2; i++) {
         for (int j = n3; j < n4; j++) {
            for (int k = n5; k < n6; k++) {
               IBlockState iBlockState = this.getBlockState(mutableBlockPos.set(i, j, k));
               Block block = iBlockState.getBlock();
               if (block.getMaterial() == material) {
                  int n7 = (Integer)iBlockState.getValue(BlockLiquid.LEVEL);
                  double d = j + 1;
                  if (n7 < 8) {
                     d = j + 1 - n7 / 8.0;
                  }

                  if (d >= axisAlignedBB.minY) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public List<NextTickListEntry> getPendingBlockUpdates(Chunk chunk, boolean flag) {
      return null;
   }

   public boolean isBlockLoaded(BlockPos blockPos) {
      return this.isBlockLoaded(blockPos, true);
   }

   private boolean isValid(BlockPos blockPos) {
      return blockPos.getX() >= -30000000 && blockPos.getZ() >= -30000000 && blockPos.getX() < 30000000 && blockPos.getZ() < 30000000 && blockPos.getY() >= 0 && blockPos.getY() < 256;
   }

   public void forceBlockUpdateTick(Block block, BlockPos blockPos, Random random) {
      this.scheduledUpdatesAreImmediate = true;
      block.updateTick(this, blockPos, this.getBlockState(blockPos), random);
      this.scheduledUpdatesAreImmediate = false;
   }

   public float getSunBrightness(float f) {
      float f2 = this.getCelestialAngle(f);
      float f3 = 1.0F - (MathHelper.cos(f2 * (float) Math.PI * 2.0F) * 2.0F + 0.2F);
      f3 = MathHelper.clamp_float(f3, 0.0F, 1.0F);
      f3 = 1.0F - f3;
      f3 = (float)(f3 * (1.0 - this.getRainStrength(f) * 5.0F / 16.0));
      f3 = (float)(f3 * (1.0 - this.getThunderStrength(f) * 5.0F / 16.0));
      return f3 * 0.8F + 0.2F;
   }

   public MovingObjectPosition rayTraceBlocks(Vec3d vec3d, Vec3d vec3d2, boolean flag, boolean flag2, boolean flag3) {
      if (Double.isNaN(vec3d.doubleValue) || Double.isNaN(vec3d.doubleValue3) || Double.isNaN(vec3d.doubleValue2)) {
         return null;
      } else if (!Double.isNaN(vec3d2.doubleValue) && !Double.isNaN(vec3d2.doubleValue3) && !Double.isNaN(vec3d2.doubleValue2)) {
         int n = MathHelper.floor_double(vec3d2.doubleValue);
         int n2 = MathHelper.floor_double(vec3d2.doubleValue3);
         int n3 = MathHelper.floor_double(vec3d2.doubleValue2);
         int n4 = MathHelper.floor_double(vec3d.doubleValue);
         int n5 = MathHelper.floor_double(vec3d.doubleValue3);
         int n6 = MathHelper.floor_double(vec3d.doubleValue2);
         BlockPos blockPos = new BlockPos(n4, n5, n6);
         IBlockState iBlockState = this.getBlockState(blockPos);
         Block block = iBlockState.getBlock();
         if ((!flag2 || block.getCollisionBoundingBox(this, blockPos, iBlockState) != null) && block.canCollideCheck(iBlockState, flag)) {
            MovingObjectPosition movingObjectPosition = block.collisionRayTrace(this, blockPos, vec3d, vec3d2);
            if (movingObjectPosition != null) {
               return movingObjectPosition;
            }
         }

         MovingObjectPosition movingObjectPosition2 = null;
         int n7 = 200;

         while (n7-- >= 0) {
            if (Double.isNaN(vec3d.doubleValue) || Double.isNaN(vec3d.doubleValue3) || Double.isNaN(vec3d.doubleValue2)) {
               return null;
            }

            if (n4 == n && n5 == n2 && n6 == n3) {
               return flag3 ? movingObjectPosition2 : null;
            }

            boolean flag4 = true;
            boolean flag5 = true;
            boolean flag6 = true;
            double d = 999.0;
            double d2 = 999.0;
            double d3 = 999.0;
            if (n > n4) {
               d = n4 + 1.0;
            } else if (n < n4) {
               d = n4 + 0.0;
            } else {
               flag4 = false;
            }

            if (n2 > n5) {
               d2 = n5 + 1.0;
            } else if (n2 < n5) {
               d2 = n5 + 0.0;
            } else {
               flag5 = false;
            }

            if (n3 > n6) {
               d3 = n6 + 1.0;
            } else if (n3 < n6) {
               d3 = n6 + 0.0;
            } else {
               flag6 = false;
            }

            double d4 = 999.0;
            double d5 = 999.0;
            double d6 = 999.0;
            double d7 = vec3d2.doubleValue - vec3d.doubleValue;
            double d8 = vec3d2.doubleValue3 - vec3d.doubleValue3;
            double d9 = vec3d2.doubleValue2 - vec3d.doubleValue2;
            if (flag4) {
               d4 = (d - vec3d.doubleValue) / d7;
            }

            if (flag5) {
               d5 = (d2 - vec3d.doubleValue3) / d8;
            }

            if (flag6) {
               d6 = (d3 - vec3d.doubleValue2) / d9;
            }

            if (d4 == -0.0) {
               d4 = -1.0E-4;
            }

            if (d5 == -0.0) {
               d5 = -1.0E-4;
            }

            if (d6 == -0.0) {
               d6 = -1.0E-4;
            }

            EnumFacing enumFacing;
            if (d4 < d5 && d4 < d6) {
               enumFacing = n > n4 ? EnumFacing.WEST : EnumFacing.EAST;
               vec3d = new Vec3d(d, vec3d.doubleValue3 + d8 * d4, vec3d.doubleValue2 + d9 * d4);
            } else if (d5 < d6) {
               enumFacing = n2 > n5 ? EnumFacing.DOWN : EnumFacing.UP;
               vec3d = new Vec3d(vec3d.doubleValue + d7 * d5, d2, vec3d.doubleValue2 + d9 * d5);
            } else {
               enumFacing = n3 > n6 ? EnumFacing.NORTH : EnumFacing.SOUTH;
               vec3d = new Vec3d(vec3d.doubleValue + d7 * d6, vec3d.doubleValue3 + d8 * d6, d3);
            }

            n4 = MathHelper.floor_double(vec3d.doubleValue) - (enumFacing == EnumFacing.EAST ? 1 : 0);
            n5 = MathHelper.floor_double(vec3d.doubleValue3) - (enumFacing == EnumFacing.UP ? 1 : 0);
            n6 = MathHelper.floor_double(vec3d.doubleValue2) - (enumFacing == EnumFacing.SOUTH ? 1 : 0);
            blockPos = new BlockPos(n4, n5, n6);
            IBlockState iBlockState2 = this.getBlockState(blockPos);
            Block block2 = iBlockState2.getBlock();
            if (!flag2 || block2.getCollisionBoundingBox(this, blockPos, iBlockState2) != null) {
               if (block2.canCollideCheck(iBlockState2, flag)) {
                  MovingObjectPosition movingObjectPosition3 = block2.collisionRayTrace(this, blockPos, vec3d, vec3d2);
                  if (movingObjectPosition3 != null) {
                     return movingObjectPosition3;
                  }
               } else {
                  movingObjectPosition2 = new MovingObjectPosition(MovingObjectPosition.MovingObjectType.MISS, vec3d, enumFacing, blockPos);
               }
            }
         }

         return flag3 ? movingObjectPosition2 : null;
      } else {
         return null;
      }
   }

   public void markBlockRangeForRenderUpdate(BlockPos blockPos, BlockPos blockPos2) {
      this.markBlockRangeForRenderUpdate(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
   }

   public boolean isSpawnChunk(int n, int n2) {
      BlockPos spawnPoint = this.getSpawnPoint();
      int n3 = n * 16 + 8 - spawnPoint.getX();
      int n4 = n2 * 16 + 8 - spawnPoint.getZ();
      int n5 = 128;
      return n3 >= -n5 && n3 <= n5 && n4 >= -n5 && n4 <= n5;
   }

   private boolean isAreaLoaded(int n, int n2, int n3, int n4, int n5, int n6, boolean flag) {
      if (n5 >= 0 && n2 < 256) {
         n >>= 4;
         n3 >>= 4;
         n4 >>= 4;
         n6 >>= 4;

         for (int i = n; i <= n4; i++) {
            for (int j = n3; j <= n6; j++) {
               if (!this.isChunkLoaded(i, j, flag)) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public List<AxisAlignedBB> getCollidingBoundingBoxes(Entity entity, AxisAlignedBB axisAlignedBB) {
      ArrayList arrayList = Lists.newArrayList();
      int n = MathHelper.floor_double(axisAlignedBB.minX);
      int n2 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
      int n3 = MathHelper.floor_double(axisAlignedBB.minY);
      int n4 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
      int n5 = MathHelper.floor_double(axisAlignedBB.minZ);
      int n6 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
      WorldBorder worldBorder = this.getWorldBorder();
      boolean outsideBorder = entity.isOutsideBorder();
      boolean flag = this.isInsideBorder(worldBorder, entity);
      IBlockState defaultState = Blocks.stone.getDefaultState();
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = n; i < n2; i++) {
         for (int j = n5; j < n6; j++) {
            if (this.isBlockLoaded(mutableBlockPos.set(i, 64, j))) {
               for (int k = n3 - 1; k < n4; k++) {
                  mutableBlockPos.set(i, k, j);
                  if (outsideBorder && flag) {
                     entity.setOutsideBorder(false);
                  } else if (!outsideBorder && !flag) {
                     entity.setOutsideBorder(true);
                  }

                  IBlockState iBlockState = defaultState;
                  if (worldBorder.contains(mutableBlockPos) || !flag) {
                     iBlockState = this.getBlockState(mutableBlockPos);
                  }

                  iBlockState.getBlock().addCollisionBoxesToList(this, mutableBlockPos, iBlockState, axisAlignedBB, arrayList, entity);
               }
            }
         }
      }

      double d = 0.25;
      List list = this.getEntitiesWithinAABBExcludingEntity(entity, axisAlignedBB.expand(d, d, d));

      for (int l = 0; l < list.size(); l++) {
         if (entity.riddenByEntity != list && entity.ridingEntity != list) {
            AxisAlignedBB collisionBoundingBox = ((Entity)list.get(l)).getCollisionBoundingBox();
            if (collisionBoundingBox != null && collisionBoundingBox.intersectsWith(axisAlignedBB)) {
               arrayList.add(collisionBoundingBox);
            }

            collisionBoundingBox = entity.getCollisionBox((Entity)list.get(l));
            if (collisionBoundingBox != null && collisionBoundingBox.intersectsWith(axisAlignedBB)) {
               arrayList.add(collisionBoundingBox);
            }
         }
      }

      return arrayList;
   }

   public int getUniqueDataId(String string) {
      return this.mapStorage.getUniqueDataId(string);
   }

   public void updateEntity(Entity entity) {
      this.updateEntityWithOptionalForce(entity, true);
   }

   public List<NextTickListEntry> getPendingBlockUpdates(StructureBoundingBox structureBoundingBox, boolean flag) {
      return null;
   }

   public boolean isChunkLoaded(int n, int n2, boolean flag) {
      return this.chunkProvider.chunkExists(n, n2) && (flag || !this.chunkProvider.provideChunk(n, n2).isEmpty());
   }

   public WorldBorder getWorldBorder() {
      return this.worldBorder;
   }

   public boolean handleMaterialAcceleration(AxisAlignedBB axisAlignedBB, Material material, Entity entity) {
      int n = MathHelper.floor_double(axisAlignedBB.minX);
      int n2 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
      int n3 = MathHelper.floor_double(axisAlignedBB.minY);
      int n4 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
      int n5 = MathHelper.floor_double(axisAlignedBB.minZ);
      int n6 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
      if (!this.isAreaLoaded(n, n3, n5, n2, n4, n6, true)) {
         return false;
      } else {
         boolean flag = false;
         Vec3d vec3d = new Vec3d(0.0, 0.0, 0.0);
         BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

         for (int i = n; i < n2; i++) {
            for (int j = n3; j < n4; j++) {
               for (int k = n5; k < n6; k++) {
                  mutableBlockPos.set(i, j, k);
                  IBlockState iBlockState = this.getBlockState(mutableBlockPos);
                  Block block = iBlockState.getBlock();
                  if (block.getMaterial() == material) {
                     double d = j + 1 - BlockLiquid.getLiquidHeightPercent((Integer)iBlockState.getValue(BlockLiquid.LEVEL));
                     if (n4 >= d) {
                        flag = true;
                        vec3d = block.modifyAcceleration(this, mutableBlockPos, entity, vec3d);
                     }
                  }
               }
            }
         }

         if (vec3d.getAmount4() > 0.0 && entity.isPushedByWater()) {
            vec3d = vec3d.getVec3d();
            double d2 = 0.014;
            entity.motionX = entity.motionX + vec3d.doubleValue * d2;
            entity.motionY = entity.motionY + vec3d.doubleValue3 * d2;
            entity.motionZ = entity.motionZ + vec3d.doubleValue2 * d2;
         }

         return flag;
      }
   }

   public void notifyNeighborsOfStateChange(BlockPos blockPos, Block block) {
      this.notifyBlockOfStateChange(blockPos.west(), block);
      this.notifyBlockOfStateChange(blockPos.east(), block);
      this.notifyBlockOfStateChange(blockPos.down(), block);
      this.notifyBlockOfStateChange(blockPos.up(), block);
      this.notifyBlockOfStateChange(blockPos.north(), block);
      this.notifyBlockOfStateChange(blockPos.south(), block);
   }

   public boolean isBlockNormalCube(BlockPos blockPos, boolean flag) {
      if (!this.isValid(blockPos)) {
         return flag;
      } else {
         Chunk chunk = this.chunkProvider.provideChunk(blockPos);
         if (chunk.isEmpty()) {
            return flag;
         } else {
            Block block = this.getBlockState(blockPos).getBlock();
            return block.getMaterial().isOpaque() && block.isFullCube();
         }
      }
   }

   public void sendBlockBreakProgress(int n, BlockPos blockPos, int n2) {
      for (IWorldAccess iWorldAccess : this.worldAccesses) {
         iWorldAccess.sendBlockBreakProgress(n, blockPos, n2);
      }
   }

   public float getThunderStrength(float f) {
      return (this.prevThunderingStrength + (this.thunderingStrength - this.prevThunderingStrength) * f) * this.getRainStrength(f);
   }

   public boolean isAnyLiquid(AxisAlignedBB axisAlignedBB) {
      int n = MathHelper.floor_double(axisAlignedBB.minX);
      int n2 = MathHelper.floor_double(axisAlignedBB.maxX);
      int n3 = MathHelper.floor_double(axisAlignedBB.minY);
      int n4 = MathHelper.floor_double(axisAlignedBB.maxY);
      int n5 = MathHelper.floor_double(axisAlignedBB.minZ);
      int n6 = MathHelper.floor_double(axisAlignedBB.maxZ);
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = n; i <= n2; i++) {
         for (int j = n3; j <= n4; j++) {
            for (int k = n5; k <= n6; k++) {
               Block block = this.getBlockState(mutableBlockPos.set(i, j, k)).getBlock();
               if (block.getMaterial().isLiquid()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public List<Entity> getEntitiesInAABBexcluding(Entity entity, AxisAlignedBB axisAlignedBB, Predicate<? super Entity> predicate) {
      ArrayList arrayList = Lists.newArrayList();
      int n = MathHelper.floor_double((axisAlignedBB.minX - 2.0) / 16.0);
      int n2 = MathHelper.floor_double((axisAlignedBB.maxX + 2.0) / 16.0);
      int n3 = MathHelper.floor_double((axisAlignedBB.minZ - 2.0) / 16.0);
      int n4 = MathHelper.floor_double((axisAlignedBB.maxZ + 2.0) / 16.0);

      for (int i = n; i <= n2; i++) {
         for (int j = n3; j <= n4; j++) {
            if (this.isChunkLoaded(i, j, true)) {
               this.getChunkFromChunkCoords(i, j).getEntitiesWithinAABBForEntity(entity, axisAlignedBB, arrayList, predicate);
            }
         }
      }

      return arrayList;
   }

   public boolean isAreaLoaded(BlockPos blockPos, BlockPos blockPos2) {
      return this.isAreaLoaded(blockPos, blockPos2, true);
   }

   @Override
   public boolean extendedLevelsInChunkCache() {
      return false;
   }

   public boolean canSeeSky(BlockPos blockPos) {
      return this.getChunkFromBlockCoords(blockPos).canSeeSky(blockPos);
   }

   public boolean checkBlockCollision(AxisAlignedBB axisAlignedBB) {
      int n = MathHelper.floor_double(axisAlignedBB.minX);
      int n2 = MathHelper.floor_double(axisAlignedBB.maxX);
      int n3 = MathHelper.floor_double(axisAlignedBB.minY);
      int n4 = MathHelper.floor_double(axisAlignedBB.maxY);
      int n5 = MathHelper.floor_double(axisAlignedBB.minZ);
      int n6 = MathHelper.floor_double(axisAlignedBB.maxZ);
      BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

      for (int i = n; i <= n2; i++) {
         for (int j = n3; j <= n4; j++) {
            for (int k = n5; k <= n6; k++) {
               Block block = this.getBlockState(mutableBlockPos.set(i, j, k)).getBlock();
               if (block.getMaterial() != Material.air) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public String getDebugLoadedEntities() {
      return "All: " + this.getLoadedEntityList().size();
   }

   public void setInitialSpawnLocation() {
      this.setSpawnPoint(new BlockPos(8, 64, 8));
   }

   public boolean isAnyPlayerWithinRangeAt(double d, double d2, double d3, double d4) {
      for (int i = 0; i < this.getPlayerEntities().size(); i++) {
         EntityPlayer entityPlayer = (EntityPlayer)this.getPlayerEntities().get(i);
         if (EntitySelectors.NOT_SPECTATING.apply(entityPlayer)) {
            double d5 = entityPlayer.getDistanceSq(d, d2, d3);
            if (d4 < 0.0 || d5 < d4 * d4) {
               return true;
            }
         }
      }

      return false;
   }

   public int getLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos) {
      if (blockPos.getY() < 0) {
         blockPos = new BlockPos(blockPos.getX(), 0, blockPos.getZ());
      }

      if (!this.isValid(blockPos)) {
         return enumSkyBlock.defaultLightValue;
      } else if (!this.isBlockLoaded(blockPos)) {
         return enumSkyBlock.defaultLightValue;
      } else {
         Chunk chunk = this.getChunkFromBlockCoords(blockPos);
         return chunk.getLightFor(enumSkyBlock, blockPos);
      }
   }

   public float getCelestialAngleRadians(float f) {
      float f2 = this.getCelestialAngle(f);
      return f2 * (float) Math.PI * 2.0F;
   }

   public void spawnParticle(EnumParticleTypes enumParticleTypes, double d, double d2, double d3, double d4, double d5, double d6, int... nArray) {
      this.spawnParticle(enumParticleTypes.getParticleID(), enumParticleTypes.getShouldIgnoreRange(), d, d2, d3, d4, d5, d6, nArray);
   }

   public Chunk getChunkFromChunkCoords(int n, int n2) {
      return this.chunkProvider.provideChunk(n, n2);
   }

   public boolean setBlockState(BlockPos blockPos, IBlockState iBlockState) {
      return this.setBlockState(blockPos, iBlockState, 3);
   }

   public boolean isBlockPowered(BlockPos blockPos) {
      return this.getRedstonePower(blockPos.down(), EnumFacing.DOWN) > 0
         || this.getRedstonePower(blockPos.up(), EnumFacing.UP) > 0
         || this.getRedstonePower(blockPos.north(), EnumFacing.NORTH) > 0
         || this.getRedstonePower(blockPos.south(), EnumFacing.SOUTH) > 0
         || this.getRedstonePower(blockPos.west(), EnumFacing.WEST) > 0
         || this.getRedstonePower(blockPos.east(), EnumFacing.EAST) > 0;
   }

   public WorldSavedData loadItemData(Class<? extends WorldSavedData> clazz, String string) {
      return this.mapStorage.loadData(clazz, string);
   }

   public void playBroadcastSound(int n, BlockPos blockPos, int n2) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).broadcastSound(n, blockPos, n2);
      }
   }

   public static boolean doesBlockHaveSolidTopSurface(IBlockAccess iBlockAccess, BlockPos blockPos) {
      IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      return block.getMaterial().isOpaque() && block.isFullCube()
         || (
            block instanceof BlockStairs
               ? iBlockState.getValue(BlockStairs.HALF) == BlockStairs.EnumHalf.TOP
               : (
                  block instanceof BlockSlab
                     ? iBlockState.getValue(BlockSlab.HALF) == BlockSlab.EnumBlockHalf.TOP
                     : block instanceof BlockHopper || block instanceof BlockSnow && (Integer)iBlockState.getValue(BlockSnow.LAYERS) == 7
               )
         );
   }

   public void loadEntities(Collection<Entity> collection) {
      this.getLoadedEntityList().addAll(collection);

      for (Entity entity : collection) {
         this.onEntityAdded(entity);
      }
   }

   public void markBlockRangeForRenderUpdate(int n, int n2, int n3, int n4, int n5, int n6) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).markBlockRangeForRenderUpdate(n, n2, n3, n4, n5, n6);
      }
   }

   public void calculateInitialSkylight() {
      int n = this.calculateSkylightSubtracted(1.0F);
      if (n != this.skylightSubtracted) {
         this.skylightSubtracted = n;
      }
   }

   public String getProviderName() {
      return this.chunkProvider.makeString();
   }

   public float getRainStrength(float f) {
      return this.prevRainingStrength + (this.rainingStrength - this.prevRainingStrength) * f;
   }

   public void setAllowedSpawnTypes(boolean flag, boolean flag2) {
      this.spawnHostileMobs = flag;
      this.spawnPeacefulMobs = flag2;
   }

   public boolean canSnowAt(BlockPos blockPos, boolean flag) {
      BiomeGenBase biomeGenBase = this.getBiomeGenForCoords(blockPos);
      float f = biomeGenBase.getFloatTemperature(blockPos);
      if (f > 0.15F) {
         return false;
      } else if (!flag) {
         return true;
      } else if (blockPos.getY() >= 0 && blockPos.getY() < 256 && this.getLightFor(EnumSkyBlock.BLOCK, blockPos) < 10) {
         Block block = this.getBlockState(blockPos).getBlock();
         return block.getMaterial() == Material.air && Blocks.snow_layer.canPlaceBlockAt(this, blockPos);
      } else {
         return false;
      }
   }

   public boolean canBlockFreezeWater(BlockPos blockPos) {
      return this.canBlockFreeze(blockPos, false);
   }

   public float getLightBrightness(BlockPos blockPos) {
      return this.provider.getLightBrightnessTable()[this.getLightFromNeighbors(blockPos)];
   }

   private int getRawLight(BlockPos blockPos, EnumSkyBlock enumSkyBlock) {
      if (enumSkyBlock == EnumSkyBlock.SKY && this.canSeeSky(blockPos)) {
         return 15;
      } else {
         Block block = this.getBlockState(blockPos).getBlock();
         int n = enumSkyBlock == EnumSkyBlock.SKY ? 0 : block.getLightValue();
         int lightOpacity = block.getLightOpacity();
         if (lightOpacity >= 15 && block.getLightValue() > 0) {
            lightOpacity = 1;
         }

         if (lightOpacity < 1) {
            lightOpacity = 1;
         }

         if (lightOpacity >= 15) {
            return 0;
         } else if (n >= 14) {
            return n;
         } else {
            for (EnumFacing enumFacing : EnumFacing.values()) {
               BlockPos blockPos2 = blockPos.offset(enumFacing);
               int n3 = this.getLightFor(enumSkyBlock, blockPos2) - lightOpacity;
               if (n3 > n) {
                  n = n3;
               }

               if (n >= 14) {
                  return n;
               }
            }

            return n;
         }
      }
   }

   public void markBlockForUpdate(BlockPos blockPos) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).markBlockForUpdate(blockPos);
      }
   }

   public MovingObjectPosition rayTraceBlocks(Vec3d vec3d, Vec3d vec3d2, boolean flag) {
      return this.rayTraceBlocks(vec3d, vec3d2, flag, false, false);
   }

   public void setLastLightningBolt(int n) {
      this.lastLightningBolt = n;
   }

   public void scheduleUpdate(BlockPos blockPos, Block block, int n) {
   }

   public void onEntityRemoved(Entity entity) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).onEntityRemoved(entity);
      }

      EventBus.post(new WorldEntityEvent(entity, WorldEntityAction.REMOVE));
   }

   public void playAuxSFX(int n, BlockPos blockPos, int n2) {
      this.playAuxSFXAtEntity(null, n, blockPos, n2);
   }

   public void initialize(WorldSettings worldSettings) {
      this.worldInfo.setServerInitialized(true);
   }

   public float getCelestialAngle(float f) {
      return this.provider.calculateCelestialAngle(this.worldInfo.getWorldTime(), f);
   }

   public void setTileEntity(TileEntity tileEntity) {
      boolean flag = this.getTickableTileEntities().add(tileEntity);
      if (flag && tileEntity instanceof ITickable) {
         this.getLoadedTileEntityList().add(tileEntity);
      }
   }

   public Vec3d getSkyColor(Entity entity, float f) {
      float f2 = this.getCelestialAngle(f);
      float f3 = MathHelper.cos(f2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
      f3 = MathHelper.clamp_float(f3, 0.0F, 1.0F);
      int n = MathHelper.floor_double(entity.posX);
      int n2 = MathHelper.floor_double(entity.posY);
      int n3 = MathHelper.floor_double(entity.posZ);
      BlockPos blockPos = new BlockPos(n, n2, n3);
      BiomeGenBase biomeGenBase = this.getBiomeGenForCoords(blockPos);
      float f4 = biomeGenBase.getFloatTemperature(blockPos);
      int n4 = biomeGenBase.getSkyColorByTemp(f4);
      float f5 = (n4 >> 16 & 0xFF) / 255.0F;
      float f6 = (n4 >> 8 & 0xFF) / 255.0F;
      float f7 = (n4 & 0xFF) / 255.0F;
      f5 *= f3;
      f6 *= f3;
      f7 *= f3;
      float f8 = this.getRainStrength(f);
      if (f8 > 0.0F) {
         float f9 = (f5 * 0.3F + f6 * 0.59F + f7 * 0.11F) * 0.6F;
         float f10 = 1.0F - f8 * 0.75F;
         f5 = f5 * f10 + f9 * (1.0F - f10);
         f6 = f6 * f10 + f9 * (1.0F - f10);
         f7 = f7 * f10 + f9 * (1.0F - f10);
      }

      float f11 = this.getThunderStrength(f);
      if (f11 > 0.0F) {
         float f12 = (f5 * 0.3F + f6 * 0.59F + f7 * 0.11F) * 0.2F;
         float f13 = 1.0F - f11 * 0.75F;
         f5 = f5 * f13 + f12 * (1.0F - f13);
         f6 = f6 * f13 + f12 * (1.0F - f13);
         f7 = f7 * f13 + f12 * (1.0F - f13);
      }

      if (this.lastLightningBolt > 0) {
         float f14 = this.lastLightningBolt - f;
         if (f14 > 1.0F) {
            f14 = 1.0F;
         }

         f14 *= 0.45F;
         f5 = f5 * (1.0F - f14) + 0.8F * f14;
         f6 = f6 * (1.0F - f14) + 0.8F * f14;
         f7 = f7 * (1.0F - f14) + f14;
      }

      return new Vec3d(f5, f6, f7);
   }

   public int isBlockIndirectlyGettingPowered(BlockPos blockPos) {
      int n = 0;

      for (EnumFacing enumFacing : EnumFacing.values()) {
         int n2 = this.getRedstonePower(blockPos.offset(enumFacing), enumFacing);
         if (n2 >= 15) {
            return 15;
         }

         if (n2 > n) {
            n = n2;
         }
      }

      return n;
   }

   public int calculateSkylightSubtracted(float f) {
      float f2 = this.getCelestialAngle(f);
      float f3 = 1.0F - (MathHelper.cos(f2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F);
      f3 = MathHelper.clamp_float(f3, 0.0F, 1.0F);
      f3 = 1.0F - f3;
      f3 = (float)(f3 * (1.0 - this.getRainStrength(f) * 5.0F / 16.0));
      f3 = (float)(f3 * (1.0 - this.getThunderStrength(f) * 5.0F / 16.0));
      f3 = 1.0F - f3;
      return (int)(f3 * 11.0F);
   }

   public void playSoundToNearExcept(EntityPlayer entityPlayer, String string, float f, float f2) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).playSoundToNearExcept(entityPlayer, string, entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ, f, f2);
      }
   }

   public List<Entity> getEntitiesWithinAABBExcludingEntity(Entity entity, AxisAlignedBB axisAlignedBB) {
      return this.getEntitiesInAABBexcluding(entity, axisAlignedBB, EntitySelectors.NOT_SPECTATING);
   }

   public int countEntities(Class<?> clazz) {
      int n = 0;

      for (Entity entity : this.getLoadedEntityList()) {
         if ((!(entity instanceof EntityLiving) || !((EntityLiving)entity).isNoDespawnRequired()) && clazz.isAssignableFrom(entity.getClass())) {
            n++;
         }
      }

      return n;
   }

   private boolean isWater(BlockPos blockPos) {
      return this.getBlockState(blockPos).getBlock().getMaterial() == Material.water;
   }

   public void updateEntityWithOptionalForce(Entity entity, boolean flag) {
      int n = MathHelper.floor_double(entity.posX);
      int n2 = MathHelper.floor_double(entity.posZ);
      int n3 = 32;
      if (!flag || this.isAreaLoaded(n - n3, 0, n2 - n3, n + n3, 0, n2 + n3, true)) {
         entity.lastTickPosX = entity.posX;
         entity.lastTickPosY = entity.posY;
         entity.lastTickPosZ = entity.posZ;
         entity.prevRotationYaw = entity.rotationYaw;
         entity.prevRotationPitch = entity.rotationPitch;
         if (flag && entity.addedToChunk) {
            entity.ticksExisted++;
            if (entity.ridingEntity != null) {
               entity.updateRidden();
            } else {
               entity.onUpdate();
            }
         }

         this.theProfiler.startSection("chunkCheck");
         if (Double.isNaN(entity.posX) || Double.isInfinite(entity.posX)) {
            entity.posX = entity.lastTickPosX;
         }

         if (Double.isNaN(entity.posY) || Double.isInfinite(entity.posY)) {
            entity.posY = entity.lastTickPosY;
         }

         if (Double.isNaN(entity.posZ) || Double.isInfinite(entity.posZ)) {
            entity.posZ = entity.lastTickPosZ;
         }

         if (Double.isNaN(entity.rotationPitch) || Double.isInfinite(entity.rotationPitch)) {
            entity.rotationPitch = entity.prevRotationPitch;
         }

         if (Double.isNaN(entity.rotationYaw) || Double.isInfinite(entity.rotationYaw)) {
            entity.rotationYaw = entity.prevRotationYaw;
         }

         int n4 = MathHelper.floor_double(entity.posX / 16.0);
         int n5 = MathHelper.floor_double(entity.posY / 16.0);
         int n6 = MathHelper.floor_double(entity.posZ / 16.0);
         if (!entity.addedToChunk || entity.chunkCoordX != n4 || entity.chunkCoordY != n5 || entity.chunkCoordZ != n6) {
            if (entity.addedToChunk && this.isChunkLoaded(entity.chunkCoordX, entity.chunkCoordZ, true)) {
               this.getChunkFromChunkCoords(entity.chunkCoordX, entity.chunkCoordZ).removeEntityAtIndex(entity, entity.chunkCoordY);
            }

            if (this.isChunkLoaded(n4, n6, true)) {
               entity.addedToChunk = true;
               this.getChunkFromChunkCoords(n4, n6).addEntity(entity);
            } else {
               entity.addedToChunk = false;
            }
         }

         this.theProfiler.endSection();
         if (flag && entity.addedToChunk && entity.riddenByEntity != null) {
            if (!entity.riddenByEntity.isDead && entity.riddenByEntity.ridingEntity == entity) {
               this.updateEntity(entity.riddenByEntity);
            } else {
               entity.riddenByEntity.ridingEntity = null;
               entity.riddenByEntity = null;
            }
         }
      }
   }

   public void addWorldAccess(IWorldAccess iWorldAccess) {
      this.worldAccesses.add(iWorldAccess);
   }

   @Override
   public WorldType getWorldType() {
      return this.worldInfo.getTerrainType();
   }

   public boolean extinguishFire(EntityPlayer entityPlayer, BlockPos blockPos, EnumFacing enumFacing) {
      blockPos = blockPos.offset(enumFacing);
      if (this.getBlockState(blockPos).getBlock() == Blocks.fire) {
         this.playAuxSFXAtEntity(entityPlayer, 1004, blockPos, 0);
         this.setBlockToAir(blockPos);
         return true;
      } else {
         return false;
      }
   }

   public Block computeBlock(int n, int n2, int n3) {
      if (n >= -30000000 && n3 >= -30000000 && n < 30000000 && n3 < 30000000 && n2 >= 0 && n2 < 256) {
         Chunk chunk = null;

         try {
            chunk = this.getChunkFromChunkCoords(n >> 4, n3 >> 4);
            return chunk.getBlock0(n & 15, n2, n3 & 15);
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Exception getting block type in world");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Requested block coordinates");
            crashReportCategory.addCrashSection("Found chunk", chunk == null);
            throw new ReportedException(crashReport);
         }
      } else {
         return Blocks.air;
      }
   }

   public int getLightFromNeighbors(BlockPos blockPos) {
      return this.getLight(blockPos, true);
   }

   public float getCurrentMoonPhaseFactor() {
      return WorldProvider.moonPhaseFactors[this.provider.getMoonPhase(this.worldInfo.getWorldTime())];
   }

   public void playSoundAtEntity(Entity entity, String string, float f, float f2) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).playSound(string, entity.posX, entity.posY, entity.posZ, f, f2);
      }
   }

   public void scheduleBlockUpdate(BlockPos blockPos, Block block, int n, int n2) {
   }

   public void sendQuittingDisconnectingPacket() {
   }

   public double getHorizon() {
      return this.worldInfo.getTerrainType() == WorldType.FLAT ? 0.0 : 63.0;
   }

   @Override
   public int getCombinedLight(BlockPos blockPos, int n) {
      int n2 = this.getLightFromNeighborsFor(EnumSkyBlock.SKY, blockPos);
      int n3 = this.getLightFromNeighborsFor(EnumSkyBlock.BLOCK, blockPos);
      if (n3 < n) {
         n3 = n;
      }

      return n2 << 20 | n3 << 4;
   }

   public void playRecord(BlockPos blockPos, String string) {
      for (int i = 0; i < this.worldAccesses.size(); i++) {
         ((IWorldAccess)this.worldAccesses.get(i)).playRecord(string, blockPos);
      }
   }

   public boolean setBlockToAir(BlockPos blockPos) {
      return this.setBlockState(blockPos, Blocks.air.getDefaultState(), 3);
   }

   public void setWorldTime(long l) {
      this.worldInfo.setWorldTime(l);
   }

   public Vec3d getFogColor(float f) {
      float f2 = this.getCelestialAngle(f);
      return this.provider.getFogColor(f2, f);
   }

   @Override
   public IBlockState getBlockState(BlockPos blockPos) {
      if (!this.isValid(blockPos)) {
         return Blocks.air.getDefaultState();
      } else {
         Chunk chunk = this.getChunkFromBlockCoords(blockPos);
         return chunk.getBlockState(blockPos);
      }
   }

   @Override
   public boolean isAirBlock(BlockPos blockPos) {
      return this.getBlockState(blockPos).getBlock().getMaterial() == Material.air;
   }

   public boolean checkLight(BlockPos blockPos) {
      boolean flag = false;
      if (!this.provider.getHasNoSky()) {
         flag |= this.checkLightFor(EnumSkyBlock.SKY, blockPos);
      }

      return flag | this.checkLightFor(EnumSkyBlock.BLOCK, blockPos);
   }

   @Override
   public int getStrongPower(BlockPos blockPos, EnumFacing enumFacing) {
      IBlockState iBlockState = this.getBlockState(blockPos);
      return iBlockState.getBlock().getStrongPower(this, blockPos, iBlockState, enumFacing);
   }

   public void removePlayerEntityDangerously(Entity entity) {
      entity.setDead();
      if (entity instanceof EntityPlayer) {
         this.getPlayerEntities().remove(entity);
         this.updateAllPlayersSleepingFlag();
      }

      int n = entity.chunkCoordX;
      int n2 = entity.chunkCoordZ;
      if (entity.addedToChunk && this.isChunkLoaded(n, n2, true)) {
         this.getChunkFromChunkCoords(n, n2).removeEntity(entity);
      }

      this.getLoadedEntityList().remove(entity);
      this.onEntityRemoved(entity);
   }

   public void removeTileEntity(BlockPos blockPos) {
      TileEntity tileEntity = this.getTileEntity(blockPos);
      if (tileEntity != null && this.processingLoadedTiles) {
         tileEntity.invalidate();
         this.addedTileEntityList.remove(tileEntity);
      } else {
         if (tileEntity != null) {
            this.addedTileEntityList.remove(tileEntity);
            this.getTickableTileEntities().remove(tileEntity);
            this.getLoadedTileEntityList().remove(tileEntity);
         }

         this.getChunkFromBlockCoords(blockPos).removeTileEntity(blockPos);
      }
   }

   public Random setRandomSeed(int n, int n2, int n3) {
      long l = n * 341873128712L + n2 * 132897987541L + this.getWorldInfo().getSeed() + n3;
      this.rand.setSeed(l);
      return this.rand;
   }

   public MovingObjectPosition rayTraceBlocks(Vec3d vec3d, Vec3d vec3d2) {
      return this.rayTraceBlocks(vec3d, vec3d2, false, false, false);
   }

   public BlockPos getSpawnPoint() {
      BlockPos blockPos = new BlockPos(this.worldInfo.getSpawnX(), this.worldInfo.getSpawnY(), this.worldInfo.getSpawnZ());
      if (!this.getWorldBorder().contains(blockPos)) {
         blockPos = this.getHeight(new BlockPos(this.getWorldBorder().getCenterX(), 0.0, this.getWorldBorder().getCenterZ()));
      }

      return blockPos;
   }

   public void setRainStrength(float f) {
      this.prevRainingStrength = f;
      this.rainingStrength = f;
   }

   public boolean isRainingAt(BlockPos blockPos) {
      if (!this.isRaining()) {
         return false;
      } else if (!this.canSeeSky(blockPos)) {
         return false;
      } else if (this.getPrecipitationHeight(blockPos).getY() > blockPos.getY()) {
         return false;
      } else {
         BiomeGenBase biomeGenBase = this.getBiomeGenForCoords(blockPos);
         return !biomeGenBase.getEnableSnow() && !this.canSnowAt(blockPos, false) && biomeGenBase.canRain();
      }
   }

   public void handleEntity(Entity entity, double d, double d2, double d3, float f, boolean flag) {
      this.handleEntity(entity, d, d2, d3, f, false, flag);
   }

   public EntityPlayer getPlayerEntityByName(String string) {
      for (int i = 0; i < this.getPlayerEntities().size(); i++) {
         EntityPlayer entityPlayer = (EntityPlayer)this.getPlayerEntities().get(i);
         if (string.equals(entityPlayer.getName())) {
            return entityPlayer;
         }
      }

      return null;
   }

   public int getMoonPhase() {
      return this.provider.getMoonPhase(this.worldInfo.getWorldTime());
   }

   public World(ISaveHandler saveHandler, WorldInfo worldInfo, WorldProvider worldProvider, Profiler theProfiler, boolean isRemote) {
      this.tickableTileEntities = Lists.<TileEntity>newArrayList();
      this.loadedTileEntityList = Lists.<TileEntity>newArrayList();
      this.playerEntities = Lists.<EntityPlayer>newArrayList();
      this.weatherEffects = Lists.<Entity>newArrayList();
      this.unloadedEntityList = Lists.<Entity>newArrayList();
      this.addedTileEntityList = Lists.<TileEntity>newArrayList();
      this.tileEntitiesToBeRemoved = Lists.<TileEntity>newArrayList();
      this.entitiesById = new IntHashMap<>();
      this.cloudColour = 16777215L;
      this.updateLCG = new Random().nextInt();
      this.DIST_HASH_MAGIC = 1013904223;
      this.rand = new Random();
      this.worldAccesses = Lists.<IWorldAccess>newArrayList();
      this.theCalendar = Calendar.getInstance();
      this.worldScoreboard = new Scoreboard();
      this.activeChunkSet = Sets.<ChunkCoordIntPair>newHashSet();
      this.ambientTickCountdown = this.rand.nextInt(12000);
      this.spawnHostileMobs = true;
      this.spawnPeacefulMobs = true;
      this.lightUpdateBlockList = new int[32768];
      this.saveHandler = saveHandler;
      this.theProfiler = theProfiler;
      this.worldInfo = worldInfo;
      this.provider = worldProvider;
      this.isRemote = isRemote;
      this.worldBorder = worldProvider.getWorldBorder();
   }

   @Override
   public BiomeGenBase getBiomeGenForCoords(BlockPos blockPos) {
      if (this.isBlockLoaded(blockPos)) {
         Chunk chunk = this.getChunkFromBlockCoords(blockPos);

         try {
            return chunk.getBiome(blockPos, this.provider.getWorldChunkManager());
         } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Getting biome");
            CrashReportCategory crashReportCategory = crashReport.makeCategory("Coordinates of biome request");
            crashReportCategory.addCrashSectionCallable("Location", () -> CrashReportCategory.getCoordinateInfo(blockPos));
            throw new ReportedException(crashReport);
         }
      } else {
         return this.provider.getWorldChunkManager().getBiomeGenerator(blockPos, BiomeGenBase.plains);
      }
   }

   public boolean destroyBlock(BlockPos blockPos, boolean flag) {
      return BlockUtils.destroyBlock(this, blockPos, flag);
   }

   public boolean isDaytime() {
      return this.skylightSubtracted < 4;
   }

   public void setItemData(String string, WorldSavedData worldSavedData) {
      this.mapStorage.setData(string, worldSavedData);
   }

   public MapStorage getMapStorage() {
      return this.mapStorage;
   }

   public boolean isBlockLoaded(BlockPos blockPos, boolean flag) {
      return this.isValid(blockPos) && this.isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4, flag);
   }

   public void setSeaLevel(int n) {
      this.seaLevel = n;
   }

   public boolean setBlockState(BlockPos blockPos, IBlockState iBlockState, int n) {
      if (!this.isValid(blockPos)) {
         return false;
      } else if (!this.isRemote && this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
         return false;
      } else {
         Chunk chunk = this.getChunkFromBlockCoords(blockPos);
         Block block = iBlockState.getBlock();
         IBlockState iBlockState2 = chunk.setBlockState(blockPos, iBlockState);
         if (iBlockState2 == null) {
            return false;
         } else {
            Block block2 = iBlockState2.getBlock();
            if (block.getLightOpacity() != block2.getLightOpacity() || block.getLightValue() != block2.getLightValue()) {
               this.theProfiler.startSection("checkLight");
               this.checkLight(blockPos);
               this.theProfiler.endSection();
            }

            if ((n & 2) != 0 && (!this.isRemote || (n & 4) == 0) && chunk.isPopulated()) {
               this.markBlockForUpdate(blockPos);
            }

            if (!this.isRemote && (n & 1) != 0) {
               this.notifyNeighborsRespectDebug(blockPos, iBlockState2.getBlock());
               if (block.hasComparatorInputOverride()) {
                  this.updateComparatorOutputLevel(blockPos, block);
               }
            }

            return true;
         }
      }
   }

   public <T extends Entity> List<T> getEntities(Class<? extends T> clazz, Predicate<? super T> predicate) {
      ArrayList arrayList = Lists.newArrayList();

      for (Entity entity : this.getLoadedEntityList()) {
         if (clazz.isAssignableFrom(entity.getClass()) && predicate.apply((T) entity)) {
            arrayList.add(entity);
         }
      }

      return arrayList;
   }

   public void notifyNeighborsRespectDebug(BlockPos blockPos, Block block) {
      if (this.worldInfo.getTerrainType() != WorldType.DEBUG_WORLD) {
         this.notifyNeighborsOfStateChange(blockPos, block);
      }
   }

   public boolean isAreaLoaded(BlockPos blockPos, BlockPos blockPos2, boolean flag) {
      return this.isAreaLoaded(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), flag);
   }

   public long getSeed() {
      return this.worldInfo.getSeed();
   }

   public Scoreboard getScoreboard() {
      return this.worldScoreboard;
   }

   public WorldInfo getWorldInfo() {
      return this.worldInfo;
   }

   public <T extends Entity> List<T> getPlayers(Class<? extends T> clazz, Predicate<? super T> predicate) {
      ArrayList arrayList = Lists.newArrayList();

      for (Entity entity : this.getPlayerEntities()) {
         if (clazz.isAssignableFrom(entity.getClass()) && predicate.apply((T) entity)) {
            arrayList.add(entity);
         }
      }

      return arrayList;
   }

   public Entity getEntityByID(int n) {
      return this.entitiesById.lookup(n);
   }

   public boolean addWeatherEffect(Entity entity) {
      this.getWeatherEffects().add(entity);
      return true;
   }

   public <T extends Entity> List<T> getEntitiesWithinAABB(Class<? extends T> clazz, AxisAlignedBB axisAlignedBB) {
      return this.getEntitiesWithinAABB(clazz, axisAlignedBB, EntitySelectors.NOT_SPECTATING);
   }

   public boolean isAreaLoaded(StructureBoundingBox structureBoundingBox, boolean flag) {
      return this.isAreaLoaded(structureBoundingBox.minX, structureBoundingBox.minY, structureBoundingBox.minZ, structureBoundingBox.maxX, structureBoundingBox.maxY, structureBoundingBox.maxZ, flag);
   }

   public ISaveHandler getSaveHandler() {
      return this.saveHandler;
   }

   public Vec3d getCloudColour(float f) {
      float f2 = this.getCelestialAngle(f);
      float f3 = MathHelper.cos(f2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
      f3 = MathHelper.clamp_float(f3, 0.0F, 1.0F);
      float f4 = (float)(this.cloudColour >> 16 & 255L) / 255.0F;
      float f5 = (float)(this.cloudColour >> 8 & 255L) / 255.0F;
      float f6 = (float)(this.cloudColour & 255L) / 255.0F;
      float f7 = this.getRainStrength(f);
      if (f7 > 0.0F) {
         float f8 = (f4 * 0.3F + f5 * 0.59F + f6 * 0.11F) * 0.6F;
         float f9 = 1.0F - f7 * 0.95F;
         f4 = f4 * f9 + f8 * (1.0F - f9);
         f5 = f5 * f9 + f8 * (1.0F - f9);
         f6 = f6 * f9 + f8 * (1.0F - f9);
      }

      f4 *= f3 * 0.9F + 0.1F;
      f5 *= f3 * 0.9F + 0.1F;
      f6 *= f3 * 0.85F + 0.15F;
      float f10 = this.getThunderStrength(f);
      if (f10 > 0.0F) {
         float f11 = (f4 * 0.3F + f5 * 0.59F + f6 * 0.11F) * 0.2F;
         float f12 = 1.0F - f10 * 0.95F;
         f4 = f4 * f12 + f11 * (1.0F - f12);
         f5 = f5 * f12 + f11 * (1.0F - f12);
         f6 = f6 * f12 + f11 * (1.0F - f12);
      }

      return new Vec3d(f4, f5, f6);
   }

   public void unloadEntities(Collection<Entity> collection) {
      this.unloadedEntityList.addAll(collection);
   }

   public List<TileEntity> getLoadedTileEntityList() {
      return this.loadedTileEntityList;
   }

   public List<EntityPlayer> getPlayerEntities() {
      return this.playerEntities;
   }

   public boolean checkLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos) {
      if (!this.isAreaLoaded(blockPos, 17, false)) {
         return false;
      } else {
         int n = 0;
         int n2 = 0;
         this.theProfiler.startSection("getBrightness");
         int n3 = this.getLightFor(enumSkyBlock, blockPos);
         int n4 = this.getRawLight(blockPos, enumSkyBlock);
         int n5 = blockPos.getX();
         int n6 = blockPos.getY();
         int n7 = blockPos.getZ();
         if (n4 > n3) {
            this.lightUpdateBlockList[n2++] = 133152;
         } else if (n4 < n3) {
            this.lightUpdateBlockList[n2++] = 133152 | n3 << 18;

            while (n < n2) {
               int n8 = this.lightUpdateBlockList[n++];
               int n9 = (n8 & 63) - 32 + n5;
               int n10 = (n8 >> 6 & 63) - 32 + n6;
               int n11 = (n8 >> 12 & 63) - 32 + n7;
               int n12 = n8 >> 18 & 15;
               BlockPos blockPos2 = new BlockPos(n9, n10, n11);
               int n13 = this.getLightFor(enumSkyBlock, blockPos2);
               if (n13 == n12) {
                  this.setLightFor(enumSkyBlock, blockPos2, 0);
                  if (n12 > 0) {
                     int n14 = MathHelper.abs_int(n9 - n5);
                     int n15 = MathHelper.abs_int(n10 - n6);
                     int n16 = MathHelper.abs_int(n11 - n7);
                     if (n14 + n15 + n16 < 17) {
                        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                        for (EnumFacing enumFacing : EnumFacing.values()) {
                           int n17 = n9 + enumFacing.getFrontOffsetX();
                           int n18 = n10 + enumFacing.getFrontOffsetY();
                           int n19 = n11 + enumFacing.getFrontOffsetZ();
                           mutableBlockPos.set(n17, n18, n19);
                           int n20 = Math.max(1, this.getBlockState(mutableBlockPos).getBlock().getLightOpacity());
                           n13 = this.getLightFor(enumSkyBlock, mutableBlockPos);
                           if (n13 == n12 - n20 && n2 < this.lightUpdateBlockList.length) {
                              this.lightUpdateBlockList[n2++] = n17 - n5 + 32 | n18 - n6 + 32 << 6 | n19 - n7 + 32 << 12 | n12 - n20 << 18;
                           }
                        }
                     }
                  }
               }
            }

            n = 0;
         }

         this.theProfiler.endSection();
         this.theProfiler.startSection("checkedPosition < toCheckCount");

         while (n < n2) {
            int n21 = this.lightUpdateBlockList[n++];
            int n22 = (n21 & 63) - 32 + n5;
            int n23 = (n21 >> 6 & 63) - 32 + n6;
            int n24 = (n21 >> 12 & 63) - 32 + n7;
            BlockPos blockPos3 = new BlockPos(n22, n23, n24);
            int n25 = this.getLightFor(enumSkyBlock, blockPos3);
            int n26 = this.getRawLight(blockPos3, enumSkyBlock);
            if (n26 != n25) {
               this.setLightFor(enumSkyBlock, blockPos3, n26);
               if (n26 > n25) {
                  int n27 = Math.abs(n22 - n5);
                  int n28 = Math.abs(n23 - n6);
                  int n29 = Math.abs(n24 - n7);
                  boolean flag = n2 < this.lightUpdateBlockList.length - 6;
                  if (n27 + n28 + n29 < 17 && flag) {
                     if (this.getLightFor(enumSkyBlock, blockPos3.west()) < n26) {
                        this.lightUpdateBlockList[n2++] = n22 - 1 - n5 + 32 + (n23 - n6 + 32 << 6) + (n24 - n7 + 32 << 12);
                     }

                     if (this.getLightFor(enumSkyBlock, blockPos3.east()) < n26) {
                        this.lightUpdateBlockList[n2++] = n22 + 1 - n5 + 32 + (n23 - n6 + 32 << 6) + (n24 - n7 + 32 << 12);
                     }

                     if (this.getLightFor(enumSkyBlock, blockPos3.down()) < n26) {
                        this.lightUpdateBlockList[n2++] = n22 - n5 + 32 + (n23 - 1 - n6 + 32 << 6) + (n24 - n7 + 32 << 12);
                     }

                     if (this.getLightFor(enumSkyBlock, blockPos3.up()) < n26) {
                        this.lightUpdateBlockList[n2++] = n22 - n5 + 32 + (n23 + 1 - n6 + 32 << 6) + (n24 - n7 + 32 << 12);
                     }

                     if (this.getLightFor(enumSkyBlock, blockPos3.north()) < n26) {
                        this.lightUpdateBlockList[n2++] = n22 - n5 + 32 + (n23 - n6 + 32 << 6) + (n24 - 1 - n7 + 32 << 12);
                     }

                     if (this.getLightFor(enumSkyBlock, blockPos3.south()) < n26) {
                        this.lightUpdateBlockList[n2++] = n22 - n5 + 32 + (n23 - n6 + 32 << 6) + (n24 + 1 - n7 + 32 << 12);
                     }
                  }
               }
            }
         }

         this.theProfiler.endSection();
         return true;
      }
   }

   public void setEntityState(Entity entity, byte b) {
   }

   @Override
   public TileEntity getTileEntity(BlockPos blockPos) {
      if (!this.isValid(blockPos)) {
         return null;
      } else {
         TileEntity tileEntity = null;
         if (this.processingLoadedTiles) {
            for (int i = 0; i < this.addedTileEntityList.size(); i++) {
               TileEntity tileEntity2 = (TileEntity)this.addedTileEntityList.get(i);
               if (!tileEntity2.isInvalid() && tileEntity2.getPos().equals(blockPos)) {
                  tileEntity = tileEntity2;
                  break;
               }
            }
         }

         if (tileEntity == null) {
            tileEntity = this.getChunkFromBlockCoords(blockPos).getTileEntity(blockPos, Chunk.EnumCreateEntityType.IMMEDIATE);
         }

         if (tileEntity == null) {
            for (int j = 0; j < this.addedTileEntityList.size(); j++) {
               TileEntity tileEntity3 = (TileEntity)this.addedTileEntityList.get(j);
               if (!tileEntity3.isInvalid() && tileEntity3.getPos().equals(blockPos)) {
                  tileEntity = tileEntity3;
                  break;
               }
            }
         }

         return tileEntity;
      }
   }

   public boolean spawnEntityInWorld(Entity entity) {
      int n = MathHelper.floor_double(entity.posX / 16.0);
      int n2 = MathHelper.floor_double(entity.posZ / 16.0);
      boolean flag = entity.forceSpawn;
      if (entity instanceof EntityPlayer) {
         flag = true;
      }

      if (!flag && !this.isChunkLoaded(n, n2, true)) {
         return false;
      } else {
         if (entity instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer)entity;
            this.getPlayerEntities().add(entityPlayer);
            this.updateAllPlayersSleepingFlag();
         }

         this.getChunkFromChunkCoords(n, n2).addEntity(entity);
         this.getLoadedEntityList().add(entity);
         this.onEntityAdded(entity);
         return true;
      }
   }

   public boolean isAreaLoaded(StructureBoundingBox structureBoundingBox) {
      return this.isAreaLoaded(structureBoundingBox, true);
   }
}
