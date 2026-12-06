package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.scoreboard.ScoreObjective;

public class S3DPacketDisplayScoreboard implements Packet<INetHandlerPlayClient> {
   private String scoreName;
   private int position;

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleDisplayScoreboard(this);
   }

   public String getScoreName() {
      return this.scoreName;
   }

   public S3DPacketDisplayScoreboard() {
   }

   public int getPosition() {
      return this.position;
   }

   public S3DPacketDisplayScoreboard(int position, ScoreObjective scoreObjective) {
      this.position = position;
      if (scoreObjective == null) {
         this.scoreName = "";
      } else {
         this.scoreName = scoreObjective.getName();
      }
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeByte(this.position);
      packetBuffer.writeString(this.scoreName);
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.position = packetBuffer.readByte();
      this.scoreName = packetBuffer.readStringFromBuffer(16);
   }
}
