package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;

public class S3CPacketUpdateScore implements Packet<INetHandlerPlayClient> {
   private String name = "";
   private String objective = "";
   private S3CPacketUpdateScore.Action action;
   private int value;

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.name);
      packetBuffer.computePacketBuffer(this.action);
      packetBuffer.writeString(this.objective);
      if (this.action != S3CPacketUpdateScore.Action.REMOVE) {
         packetBuffer.computePacketBuffer(this.value);
      }
   }

   public String getObjectiveName() {
      return this.objective;
   }

   public S3CPacketUpdateScore(String name) {
      this.name = name;
      this.objective = "";
      this.value = 0;
      this.action = S3CPacketUpdateScore.Action.REMOVE;
   }

   public S3CPacketUpdateScore(Score score) {
      this.name = score.getPlayerName();
      this.objective = score.getObjective().getName();
      this.value = score.getScorePoints();
      this.action = S3CPacketUpdateScore.Action.CHANGE;
   }

   public S3CPacketUpdateScore() {
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.name = packetBuffer.readStringFromBuffer(40);
      this.action = packetBuffer.readEnumValue(S3CPacketUpdateScore.Action.class);
      this.objective = packetBuffer.readStringFromBuffer(16);
      if (this.action != S3CPacketUpdateScore.Action.REMOVE) {
         this.value = packetBuffer.readVarIntFromBuffer();
      }
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleUpdateScore(this);
   }

   public S3CPacketUpdateScore.Action getScoreAction() {
      return this.action;
   }

   public S3CPacketUpdateScore(String name, ScoreObjective scoreObjective) {
      this.name = name;
      this.objective = scoreObjective.getName();
      this.value = 0;
      this.action = S3CPacketUpdateScore.Action.REMOVE;
   }

   public int getScoreValue() {
      return this.value;
   }

   public String getPlayerName() {
      return this.name;
   }

   public static enum Action {
      CHANGE,
      REMOVE;
   }
}
