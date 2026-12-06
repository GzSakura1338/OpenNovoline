package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.EnumDifficulty;

public class S41PacketServerDifficulty implements Packet<INetHandlerPlayClient> {
   private boolean difficultyLocked;
   private EnumDifficulty difficulty;

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.difficulty = EnumDifficulty.getDifficultyEnum(packetBuffer.readUnsignedByte());
   }

   public EnumDifficulty getDifficulty() {
      return this.difficulty;
   }

   public S41PacketServerDifficulty(EnumDifficulty difficulty, boolean difficultyLocked) {
      this.difficulty = difficulty;
      this.difficultyLocked = difficultyLocked;
   }

   public S41PacketServerDifficulty() {
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleServerDifficulty(this);
   }

   public boolean isDifficultyLocked() {
      return this.difficultyLocked;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.difficulty.getDifficultyId());
   }
}
