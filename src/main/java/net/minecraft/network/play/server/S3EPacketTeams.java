package net.minecraft.network.play.server;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team;

public class S3EPacketTeams implements Packet<INetHandlerPlayClient> {
   private String suffix;
   private int color;
   private String nameTagVisibility;
   private String name = "";
   private int friendlyFlags;
   private int action;
   private String displayName = "";
   private String prefix = "";
   private Collection<String> players;

   public String getDisplayName() {
      return this.displayName;
   }

   public Collection<String> getPlayers() {
      return this.players;
   }

   public int getFriendlyFlags() {
      return this.friendlyFlags;
   }

   public S3EPacketTeams() {
      this.suffix = "";
      this.nameTagVisibility = Team.EnumVisible.ALWAYS.field_178830_e;
      this.color = -1;
      this.players = Lists.<String>newArrayList();
   }

   public String getNameTagVisibility() {
      return this.nameTagVisibility;
   }

   public String getPrefix() {
      return this.prefix;
   }

   public String getSuffix() {
      return this.suffix;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.name);
      packetBuffer.writeByte(this.action);
      if (this.action == 0 || this.action == 2) {
         packetBuffer.writeString(this.displayName);
         packetBuffer.writeString(this.prefix);
         packetBuffer.writeString(this.suffix);
         packetBuffer.writeByte(this.friendlyFlags);
         packetBuffer.writeString(this.nameTagVisibility);
         packetBuffer.writeByte(this.color);
      }

      if (this.action == 0 || this.action == 3 || this.action == 4) {
         packetBuffer.computePacketBuffer(this.players.size());

         for (String string : this.players) {
            packetBuffer.writeString(string);
         }
      }
   }

   public String getName() {
      return this.name;
   }

   public S3EPacketTeams(ScorePlayerTeam scorePlayerTeam, Collection<String> collection, int n) {
      this.suffix = "";
      this.nameTagVisibility = Team.EnumVisible.ALWAYS.field_178830_e;
      this.color = -1;
      this.players = Lists.<String>newArrayList();
      if (n != 3 && n != 4) {
         throw new IllegalArgumentException("Method must be join or leave for player constructor");
      } else if (collection != null && !collection.isEmpty()) {
         this.action = n;
         this.name = scorePlayerTeam.getRegisteredName();
         this.players.addAll(collection);
      } else {
         throw new IllegalArgumentException("Players cannot be null/empty");
      }
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.name = packetBuffer.readStringFromBuffer(16);
      this.action = packetBuffer.readByte();
      if (this.action == 0 || this.action == 2) {
         this.displayName = packetBuffer.readStringFromBuffer(32);
         this.prefix = packetBuffer.readStringFromBuffer(16);
         this.suffix = packetBuffer.readStringFromBuffer(16);
         this.friendlyFlags = packetBuffer.readByte();
         this.nameTagVisibility = packetBuffer.readStringFromBuffer(32);
         this.color = packetBuffer.readByte();
      }

      if (this.action == 0 || this.action == 3 || this.action == 4) {
         int n = packetBuffer.readVarIntFromBuffer();

         for (int i = 0; i < n; i++) {
            this.players.add(packetBuffer.readStringFromBuffer(40));
         }
      }
   }

   public int getAction() {
      return this.action;
   }

   public int getColor() {
      return this.color;
   }

   public S3EPacketTeams(ScorePlayerTeam scorePlayerTeam, int n) {
      this.suffix = "";
      this.nameTagVisibility = Team.EnumVisible.ALWAYS.field_178830_e;
      this.color = -1;
      this.players = Lists.<String>newArrayList();
      this.name = scorePlayerTeam.getRegisteredName();
      this.action = n;
      if (n == 0 || n == 2) {
         this.displayName = scorePlayerTeam.getTeamName();
         this.prefix = scorePlayerTeam.getColorPrefix();
         this.suffix = scorePlayerTeam.getColorSuffix();
         this.friendlyFlags = scorePlayerTeam.getFriendlyFlags();
         this.nameTagVisibility = scorePlayerTeam.getNameTagVisibility().field_178830_e;
         this.color = scorePlayerTeam.getChatFormat().getColorIndex();
      }

      if (n == 0) {
         this.players.addAll(scorePlayerTeam.getMembershipCollection());
      }
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handleTeams(this);
   }
}
