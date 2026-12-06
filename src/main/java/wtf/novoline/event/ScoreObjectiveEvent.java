package wtf.novoline.event;

import net.minecraft.scoreboard.ScoreObjective;

public class ScoreObjectiveEvent implements Event {
   private String playerName;
   private ScoreObjective scoreObjective;
   private int score;

   public String getPlayerName() {
      return this.playerName;
   }

   public ScoreObjectiveEvent(ScoreObjective scoreObjective, int score, String playerName) {
      this.score = score;
      this.playerName = playerName;
      this.scoreObjective = scoreObjective;
   }

   public ScoreObjective getScoreObjective() {
      return this.scoreObjective;
   }

   public int getScore() {
      return this.score;
   }
}
