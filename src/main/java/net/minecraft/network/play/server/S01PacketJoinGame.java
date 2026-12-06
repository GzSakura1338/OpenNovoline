package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

public class S01PacketJoinGame implements Packet<INetHandlerPlayClient> {
   private boolean reducedDebugInfo;
   private int entityId;
   private boolean hardcoreMode;
   private WorldType worldType;
   private EnumDifficulty difficulty;
   private WorldSettings.GameType gameType;
   private int maxPlayers;
   private int dimension;

   public boolean isReducedDebugInfo() {
      return this.reducedDebugInfo;
   }

   public S01PacketJoinGame() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleJoinGame(this);
   }

   public int getEntityId() {
      return this.entityId;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeInt(this.entityId);
      int id = this.gameType.getID();
      if (this.hardcoreMode) {
         id |= 8;
      }

      packetBuffer.writeByte(id);
      packetBuffer.writeByte(this.dimension);
      packetBuffer.writeByte(this.difficulty.getDifficultyId());
      packetBuffer.writeByte(this.maxPlayers);
      packetBuffer.writeString(this.worldType.getWorldTypeName());
      packetBuffer.writeBoolean(this.reducedDebugInfo);
   }

   public int getMaxPlayers() {
      return this.maxPlayers;
   }

   public int getDimension() {
      return this.dimension;
   }

   public S01PacketJoinGame(int entityId, WorldSettings.GameType gameType, boolean hardcoreMode, int dimension, EnumDifficulty difficulty, int maxPlayers, WorldType worldType, boolean reducedDebugInfo) {
      this.entityId = entityId;
      this.dimension = dimension;
      this.difficulty = difficulty;
      this.gameType = gameType;
      this.maxPlayers = maxPlayers;
      this.hardcoreMode = hardcoreMode;
      this.worldType = worldType;
      this.reducedDebugInfo = reducedDebugInfo;
   }

   public WorldSettings.GameType getGameType() {
      return this.gameType;
   }

   public EnumDifficulty getDifficulty() {
      return this.difficulty;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.entityId = packetBuffer.readInt();
      int n = packetBuffer.readUnsignedByte();
      this.hardcoreMode = (n & 8) == 8;
      n &= -9;
      this.gameType = WorldSettings.GameType.getByID(n);
      this.dimension = packetBuffer.readByte();
      this.difficulty = EnumDifficulty.getDifficultyEnum(packetBuffer.readUnsignedByte());
      this.maxPlayers = packetBuffer.readUnsignedByte();
      this.worldType = WorldType.parseWorldType(packetBuffer.readStringFromBuffer(16));
      if (this.worldType == null) {
         this.worldType = WorldType.DEFAULT;
      }

      this.reducedDebugInfo = packetBuffer.readBoolean();
   }

   public WorldType getWorldType() {
      return this.worldType;
   }

   public boolean isHardcoreMode() {
      return this.hardcoreMode;
   }
}
