package net.minecraft.server.management;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.network.play.server.S22PacketMultiBlockChange;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PlayerManager {
   private static final Logger pmLogger = LogManager.getLogger();
   private final int[][] xzDirectionsConst;
   private final WorldServer theWorldServer;
   private long previousTotalWorldTime;
   private final LongHashMap playerInstances;
   private final List<EntityPlayerMP> players = Lists.<EntityPlayerMP>newArrayList();
   private final List<PlayerManager.PlayerInstance> playerInstanceList;
   private int playerViewRadius;
   private final List<PlayerManager.PlayerInstance> playerInstancesToUpdate;

   public static List playerInstancesToUpdateOf(PlayerManager playerManager) {
      return playerManager.playerInstancesToUpdate;
   }

   public static WorldServer theWorldServerOf(PlayerManager playerManager) {
      return playerManager.theWorldServer;
   }

   public static List playerInstanceListOf(PlayerManager playerManager) {
      return playerManager.playerInstanceList;
   }

   public void updateMountedMovingPlayer(EntityPlayerMP entityPlayerMP) {
      int n = (int)entityPlayerMP.posX >> 4;
      int n2 = (int)entityPlayerMP.posZ >> 4;
      double d = entityPlayerMP.managedPosX - entityPlayerMP.posX;
      double d2 = entityPlayerMP.managedPosZ - entityPlayerMP.posZ;
      double d3 = d * d + d2 * d2;
      if (d3 >= 64.0) {
         int n3 = (int)entityPlayerMP.managedPosX >> 4;
         int n4 = (int)entityPlayerMP.managedPosZ >> 4;
         int n5 = this.playerViewRadius;
         int n6 = n - n3;
         int n7 = n2 - n4;
         if (n6 != 0 || n7 != 0) {
            for (int i = n - n5; i <= n + n5; i++) {
               for (int j = n2 - n5; j <= n2 + n5; j++) {
                  if (!this.overlaps(i, j, n3, n4, n5)) {
                     this.getPlayerInstance(i, j, true).addPlayer(entityPlayerMP);
                  }

                  if (!this.overlaps(i - n6, j - n7, n, n2, n5)) {
                     PlayerManager.PlayerInstance playerInstance = this.getPlayerInstance(i - n6, j - n7, false);
                     if (playerInstance != null) {
                        playerInstance.removePlayer(entityPlayerMP);
                     }
                  }
               }
            }

            this.filterChunkLoadQueue(entityPlayerMP);
            entityPlayerMP.managedPosX = entityPlayerMP.posX;
            entityPlayerMP.managedPosZ = entityPlayerMP.posZ;
         }
      }
   }

   public void updatePlayerInstances() {
      long totalWorldTime = this.theWorldServer.getTotalWorldTime();
      if (totalWorldTime - this.previousTotalWorldTime > 8000L) {
         this.previousTotalWorldTime = totalWorldTime;

         for (PlayerManager.PlayerInstance playerInstance : this.playerInstanceList) {
            playerInstance.onUpdate();
            playerInstance.processChunk();
         }
      } else {
         for (PlayerManager.PlayerInstance playerInstance2 : this.playerInstancesToUpdate) {
            playerInstance2.onUpdate();
         }
      }

      this.playerInstancesToUpdate.clear();
      if (this.players.isEmpty()) {
         WorldProvider worldProvider = this.theWorldServer.provider;
         if (!worldProvider.canRespawnHere()) {
            this.theWorldServer.theChunkProviderServer.unloadAllChunks();
         }
      }
   }

   public boolean hasPlayerInstance(int n, int n2) {
      long l = n + 2147483647L | n2 + 2147483647L << 32;
      return this.playerInstances.getValueByKey(l) != null;
   }

   private PlayerManager.PlayerInstance getPlayerInstance(int n, int n2, boolean flag) {
      long l = n + 2147483647L | n2 + 2147483647L << 32;
      PlayerManager.PlayerInstance playerInstance = (PlayerManager.PlayerInstance)this.playerInstances.getValueByKey(l);
      if (playerInstance == null && flag) {
         playerInstance = new PlayerManager.PlayerInstance(n, n2);
         this.playerInstances.add(l, playerInstance);
         this.playerInstanceList.add(playerInstance);
      }

      return playerInstance;
   }

   public void filterChunkLoadQueue(EntityPlayerMP entityPlayerMP) {
      ArrayList arrayList = Lists.newArrayList(entityPlayerMP.loadedChunks);
      int n = 0;
      int n2 = this.playerViewRadius;
      int n3 = (int)entityPlayerMP.posX >> 4;
      int n4 = (int)entityPlayerMP.posZ >> 4;
      int n5 = 0;
      int n6 = 0;
      ChunkCoordIntPair chunkCoordIntPair = this.getPlayerInstance(n3, n4, true).chunkCoords;
      entityPlayerMP.loadedChunks.clear();
      if (arrayList.contains(chunkCoordIntPair)) {
         entityPlayerMP.loadedChunks.add(chunkCoordIntPair);
      }

      for (int i = 1; i <= n2 * 2; i++) {
         for (int j = 0; j < 2; j++) {
            int[] nArray = this.xzDirectionsConst[n++ % 4];

            for (int k = 0; k < i; k++) {
               n5 += nArray[0];
               n6 += nArray[1];
               chunkCoordIntPair = this.getPlayerInstance(n3 + n5, n4 + n6, true).chunkCoords;
               if (arrayList.contains(chunkCoordIntPair)) {
                  entityPlayerMP.loadedChunks.add(chunkCoordIntPair);
               }
            }
         }
      }

      n %= 4;

      for (int l = 0; l < n2 * 2; l++) {
         n5 += this.xzDirectionsConst[n][0];
         n6 += this.xzDirectionsConst[n][1];
         chunkCoordIntPair = this.getPlayerInstance(n3 + n5, n4 + n6, true).chunkCoords;
         if (arrayList.contains(chunkCoordIntPair)) {
            entityPlayerMP.loadedChunks.add(chunkCoordIntPair);
         }
      }
   }

   public WorldServer getWorldServer() {
      return this.theWorldServer;
   }

   public void addPlayer(EntityPlayerMP entityPlayerMP) {
      int n = (int)entityPlayerMP.posX >> 4;
      int n2 = (int)entityPlayerMP.posZ >> 4;
      entityPlayerMP.managedPosX = entityPlayerMP.posX;
      entityPlayerMP.managedPosZ = entityPlayerMP.posZ;

      for (int i = n - this.playerViewRadius; i <= n + this.playerViewRadius; i++) {
         for (int j = n2 - this.playerViewRadius; j <= n2 + this.playerViewRadius; j++) {
            this.getPlayerInstance(i, j, true).addPlayer(entityPlayerMP);
         }
      }

      this.players.add(entityPlayerMP);
      this.filterChunkLoadQueue(entityPlayerMP);
   }

   private boolean overlaps(int n, int n2, int n3, int n4, int n5) {
      int n6 = n - n3;
      int n7 = n2 - n4;
      return n6 >= -n5 && n6 <= n5 && n7 >= -n5 && n7 <= n5;
   }

   public static Logger getPmLogger() {
      return pmLogger;
   }

   public void removePlayer(EntityPlayerMP entityPlayerMP) {
      int n = (int)entityPlayerMP.managedPosX >> 4;
      int n2 = (int)entityPlayerMP.managedPosZ >> 4;

      for (int i = n - this.playerViewRadius; i <= n + this.playerViewRadius; i++) {
         for (int j = n2 - this.playerViewRadius; j <= n2 + this.playerViewRadius; j++) {
            PlayerManager.PlayerInstance playerInstance = this.getPlayerInstance(i, j, false);
            if (playerInstance != null) {
               playerInstance.removePlayer(entityPlayerMP);
            }
         }
      }

      this.players.remove(entityPlayerMP);
   }

   public static LongHashMap playerInstancesOf(PlayerManager playerManager) {
      return playerManager.playerInstances;
   }

   public void markBlockForUpdate(BlockPos blockPos) {
      int n = blockPos.getX() >> 4;
      int n2 = blockPos.getZ() >> 4;
      PlayerManager.PlayerInstance playerInstance = this.getPlayerInstance(n, n2, false);
      if (playerInstance != null) {
         playerInstance.flagChunkForUpdate(blockPos.getX() & 15, blockPos.getY(), blockPos.getZ() & 15);
      }
   }

   public boolean isPlayerWatchingChunk(EntityPlayerMP entityPlayerMP, int n, int n2) {
      PlayerManager.PlayerInstance playerInstance = this.getPlayerInstance(n, n2, false);
      return playerInstance != null && playerInstance.playersWatchingChunk.contains(entityPlayerMP) && !entityPlayerMP.loadedChunks.contains(playerInstance.chunkCoords);
   }

   public void setPlayerViewRadius(int n) {
      n = MathHelper.clamp_int(n, 3, 32);
      if (n != this.playerViewRadius) {
         int n2 = n - this.playerViewRadius;

         for (EntityPlayerMP entityPlayerMP : Lists.newArrayList(this.players)) {
            int n3 = (int)entityPlayerMP.posX >> 4;
            int n4 = (int)entityPlayerMP.posZ >> 4;
            if (n2 > 0) {
               for (int i = n3 - n; i <= n3 + n; i++) {
                  for (int j = n4 - n; j <= n4 + n; j++) {
                     PlayerManager.PlayerInstance playerInstance = this.getPlayerInstance(i, j, true);
                     if (!playerInstance.playersWatchingChunk.contains(entityPlayerMP)) {
                        playerInstance.addPlayer(entityPlayerMP);
                     }
                  }
               }
            } else {
               for (int k = n3 - this.playerViewRadius; k <= n3 + this.playerViewRadius; k++) {
                  for (int l = n4 - this.playerViewRadius; l <= n4 + this.playerViewRadius; l++) {
                     if (!this.overlaps(k, l, n3, n4, n)) {
                        this.getPlayerInstance(k, l, true).removePlayer(entityPlayerMP);
                     }
                  }
               }
            }
         }

         this.playerViewRadius = n;
      }
   }

   public PlayerManager(WorldServer worldServer) {
      this.playerInstances = new LongHashMap();
      this.playerInstancesToUpdate = Lists.<PlayerManager.PlayerInstance>newArrayList();
      this.playerInstanceList = Lists.<PlayerManager.PlayerInstance>newArrayList();
      this.xzDirectionsConst = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
      this.theWorldServer = worldServer;
      this.setPlayerViewRadius(worldServer.getMinecraftServer().getConfigurationManager().getViewDistance());
   }

   public class PlayerInstance {
      private int numBlocksToUpdate;
      private final short[] locationOfBlockChange;
      private long previousWorldTime;
      private final List<EntityPlayerMP> playersWatchingChunk = Lists.<EntityPlayerMP>newArrayList();
      private int flagsYAreasToUpdate;
      private final ChunkCoordIntPair chunkCoords;

      public void onUpdate() {
         if (this.numBlocksToUpdate != 0) {
            if (this.numBlocksToUpdate == 1) {
               int n = (this.locationOfBlockChange[0] >> 12 & 15) + this.chunkCoords.chunkXPos * 16;
               int n2 = this.locationOfBlockChange[0] & 255;
               int n3 = (this.locationOfBlockChange[0] >> 8 & 15) + this.chunkCoords.chunkZPos * 16;
               BlockPos blockPos = new BlockPos(n, n2, n3);
               this.sendToAllPlayersWatchingChunk(new S23PacketBlockChange(PlayerManager.theWorldServerOf(PlayerManager.this), blockPos));
               if (PlayerManager.theWorldServerOf(PlayerManager.this).getBlockState(blockPos).getBlock().hasTileEntity()) {
                  this.sendTileToAllPlayersWatchingChunk(PlayerManager.theWorldServerOf(PlayerManager.this).getTileEntity(blockPos));
               }
            } else if (this.numBlocksToUpdate != 64) {
               this.sendToAllPlayersWatchingChunk(
                  new S22PacketMultiBlockChange(
                     this.numBlocksToUpdate,
                     this.locationOfBlockChange,
                     PlayerManager.theWorldServerOf(PlayerManager.this).getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos)
                  )
               );

               for (int i = 0; i < this.numBlocksToUpdate; i++) {
                  int n4 = (this.locationOfBlockChange[i] >> 12 & 15) + this.chunkCoords.chunkXPos * 16;
                  int n5 = this.locationOfBlockChange[i] & 255;
                  int n6 = (this.locationOfBlockChange[i] >> 8 & 15) + this.chunkCoords.chunkZPos * 16;
                  BlockPos blockPos2 = new BlockPos(n4, n5, n6);
                  if (PlayerManager.theWorldServerOf(PlayerManager.this).getBlockState(blockPos2).getBlock().hasTileEntity()) {
                     this.sendTileToAllPlayersWatchingChunk(PlayerManager.theWorldServerOf(PlayerManager.this).getTileEntity(blockPos2));
                  }
               }
            } else {
               int n7 = this.chunkCoords.chunkXPos * 16;
               int n8 = this.chunkCoords.chunkZPos * 16;
               this.sendToAllPlayersWatchingChunk(
                  new S21PacketChunkData(
                     PlayerManager.theWorldServerOf(PlayerManager.this).getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos),
                     false,
                     this.flagsYAreasToUpdate
                  )
               );

               for (int j = 0; j < 16; j++) {
                  if ((this.flagsYAreasToUpdate & 1 << j) != 0) {
                     int n9 = j << 4;

                     for (TileEntity tileEntity : PlayerManager.theWorldServerOf(PlayerManager.this)
                        .getTileEntitiesIn(n7, n9, n8, n7 + 16, n9 + 16, n8 + 16)) {
                        this.sendTileToAllPlayersWatchingChunk(tileEntity);
                     }
                  }
               }
            }

            this.numBlocksToUpdate = 0;
            this.flagsYAreasToUpdate = 0;
         }
      }

      public PlayerInstance(int n, int n2) {
         this.locationOfBlockChange = new short[64];
         this.chunkCoords = new ChunkCoordIntPair(n, n2);
         PlayerManager.this.getWorldServer().theChunkProviderServer.loadChunk(n, n2);
      }

      private void increaseInhabitedTime(Chunk chunk) {
         chunk.setInhabitedTime(chunk.getInhabitedTime() + PlayerManager.theWorldServerOf(PlayerManager.this).getTotalWorldTime() - this.previousWorldTime);
         this.previousWorldTime = PlayerManager.theWorldServerOf(PlayerManager.this).getTotalWorldTime();
      }

      private void sendTileToAllPlayersWatchingChunk(TileEntity tileEntity) {
         if (tileEntity != null) {
            Packet descriptionPacket = tileEntity.getDescriptionPacket();
            if (descriptionPacket != null) {
               this.sendToAllPlayersWatchingChunk(descriptionPacket);
            }
         }
      }

      public void sendToAllPlayersWatchingChunk(Packet packet) {
         for (EntityPlayerMP entityPlayerMP : this.playersWatchingChunk) {
            if (!entityPlayerMP.loadedChunks.contains(this.chunkCoords)) {
               entityPlayerMP.playerNetServerHandler.sendPacket(packet);
            }
         }
      }

      public void flagChunkForUpdate(int n, int n2, int n3) {
         if (this.numBlocksToUpdate == 0) {
            PlayerManager.playerInstancesToUpdateOf(PlayerManager.this).add(this);
         }

         this.flagsYAreasToUpdate |= 1 << (n2 >> 4);
         if (this.numBlocksToUpdate < 64) {
            short s = (short)(n << 12 | n3 << 8 | n2);

            for (int i = 0; i < this.numBlocksToUpdate; i++) {
               if (this.locationOfBlockChange[i] == s) {
                  return;
               }
            }

            this.locationOfBlockChange[this.numBlocksToUpdate++] = s;
         }
      }

      public void processChunk() {
         this.increaseInhabitedTime(
            PlayerManager.theWorldServerOf(PlayerManager.this).getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos)
         );
      }

      public void removePlayer(EntityPlayerMP entityPlayerMP) {
         if (this.playersWatchingChunk.contains(entityPlayerMP)) {
            Chunk chunk = PlayerManager.theWorldServerOf(PlayerManager.this).getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos);
            if (chunk.isPopulated()) {
               entityPlayerMP.playerNetServerHandler.sendPacket(new S21PacketChunkData(chunk, true, 0));
            }

            this.playersWatchingChunk.remove(entityPlayerMP);
            entityPlayerMP.loadedChunks.remove(this.chunkCoords);
            if (this.playersWatchingChunk.isEmpty()) {
               long l = this.chunkCoords.chunkXPos + 2147483647L | this.chunkCoords.chunkZPos + 2147483647L << 32;
               this.increaseInhabitedTime(chunk);
               PlayerManager.playerInstancesOf(PlayerManager.this).remove(l);
               PlayerManager.playerInstanceListOf(PlayerManager.this).remove(this);
               if (this.numBlocksToUpdate > 0) {
                  PlayerManager.playerInstancesToUpdateOf(PlayerManager.this).remove(this);
               }

               PlayerManager.this.getWorldServer().theChunkProviderServer.dropChunk(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos);
            }
         }
      }

      public void addPlayer(EntityPlayerMP entityPlayerMP) {
         if (this.playersWatchingChunk.contains(entityPlayerMP)) {
            PlayerManager.getPmLogger()
               .debug("Failed to add player. {} already is in chunk {}, {}", entityPlayerMP, this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos);
         } else {
            if (this.playersWatchingChunk.isEmpty()) {
               this.previousWorldTime = PlayerManager.theWorldServerOf(PlayerManager.this).getTotalWorldTime();
            }

            this.playersWatchingChunk.add(entityPlayerMP);
            entityPlayerMP.loadedChunks.add(this.chunkCoords);
         }
      }
   }
}
