package net.minecraft.util;

import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.StringUtils;

public class ChatComponentScore extends ChatComponentStyle {
   private final String objective;
   private final String name;
   private String value = "";

   public String getName() {
      return this.name;
   }

   public void setValue(String string) {
      this.value = string;
   }

   public ChatComponentScore createCopy() {
      ChatComponentScore chatComponentScore = new ChatComponentScore(this.name, this.objective);
      chatComponentScore.setValue(this.value);
      chatComponentScore.setChatStyle(this.getChatStyle().createShallowCopy());

      for (IChatComponent iChatComponent : this.getSiblings()) {
         chatComponentScore.appendSibling(iChatComponent.createCopy());
      }

      return chatComponentScore;
   }

   public String getObjective() {
      return this.objective;
   }

   @Override
   public String toString() {
      return "ScoreComponent{name='"
         + this.name
         + '\''
         + "objective='"
         + this.objective
         + '\''
         + ", siblings="
         + this.siblings
         + ", style="
         + this.getChatStyle()
         + '}';
   }

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (!(object instanceof ChatComponentScore)) {
         return false;
      } else {
         ChatComponentScore chatComponentScore = (ChatComponentScore)object;
         return this.name.equals(chatComponentScore.name) && this.objective.equals(chatComponentScore.objective) && super.equals(object);
      }
   }

   public ChatComponentScore(String name, String objective) {
      this.name = name;
      this.objective = objective;
   }

   @Override
   public String getUnformattedTextForChat() {
      MinecraftServer server = MinecraftServer.getServer();
      if (server != null && server.isAnvilFileSet() && StringUtils.isEmpty(this.value)) {
         Scoreboard scoreboard = server.worldServerForDimension(0).getScoreboard();
         ScoreObjective scoreObjective = scoreboard.getObjective(this.objective);
         if (scoreboard.entityHasObjective(this.name, scoreObjective)) {
            Score score = scoreboard.getValueFromObjective(this.name, scoreObjective);
            this.setValue(String.format("%d", score.getScorePoints()));
         } else {
            this.value = "";
         }
      }

      return this.value;
   }
}
