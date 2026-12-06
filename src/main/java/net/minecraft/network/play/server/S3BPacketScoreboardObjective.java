package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;

public class S3BPacketScoreboardObjective implements Packet<INetHandlerPlayClient> {
   private IScoreObjectiveCriteria.EnumRenderType type;
   private String objectiveValue;
   private String objectiveName;
   private int mode;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleScoreboardObjective(this);
   }

   public IScoreObjectiveCriteria.EnumRenderType getType() {
      return this.type;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.objectiveName);
      packetBuffer.writeByte(this.mode);
      if (this.mode == 0 || this.mode == 2) {
         packetBuffer.writeString(this.objectiveValue);
         packetBuffer.writeString(this.type.getName());
      }
   }

   public S3BPacketScoreboardObjective(ScoreObjective scoreObjective, int mode) {
      this.objectiveName = scoreObjective.getName();
      this.objectiveValue = scoreObjective.getDisplayName();
      this.type = scoreObjective.getCriteria().getRenderType();
      this.mode = mode;
   }

   public S3BPacketScoreboardObjective() {
   }

   public String getObjectiveName() {
      return this.objectiveName;
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.objectiveName = packetBuffer.readStringFromBuffer(16);
      this.mode = packetBuffer.readByte();
      if (this.mode == 0 || this.mode == 2) {
         this.objectiveValue = packetBuffer.readStringFromBuffer(32);
         this.type = IScoreObjectiveCriteria.EnumRenderType.getType(packetBuffer.readStringFromBuffer(16));
      }
   }

   public String getObjectiveValue() {
      return this.objectiveValue;
   }

   public int getMode() {
      return this.mode;
   }
}
