package net.minecraft.scoreboard;

import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;

public class Score {
   public static final Comparator<Score> scoreComparator = new Comparator<Score>() {
      public int compare(Score score, Score score2) {
         return score.getScorePoints() > score2.getScorePoints()
            ? 1
            : (score.getScorePoints() < score2.getScorePoints() ? -1 : score2.getPlayerName().compareToIgnoreCase(score.getPlayerName()));
      }
   };
   private int scorePoints;
   private final ScoreObjective theScoreObjective;
   private final Scoreboard theScoreboard;
   private boolean locked;
   private boolean forceUpdate;
   private final String scorePlayerName;

   public Scoreboard getScoreScoreboard() {
      return this.theScoreboard;
   }

   public ScoreObjective getObjective() {
      return this.theScoreObjective;
   }

   public String getPlayerName() {
      return this.scorePlayerName;
   }

   public void increseScore(int n) {
      if (this.theScoreObjective.getCriteria().isReadOnly()) {
         throw new IllegalStateException("Cannot modify read-only score");
      } else {
         this.setScorePoints(this.getScorePoints() + n);
      }
   }

   public Score(Scoreboard theScoreboard, ScoreObjective theScoreObjective, String scorePlayerName) {
      this.theScoreboard = theScoreboard;
      this.theScoreObjective = theScoreObjective;
      this.scorePlayerName = scorePlayerName;
      this.forceUpdate = true;
   }

   public boolean isLocked() {
      return this.locked;
   }

   public void setLocked(boolean flag) {
      this.locked = flag;
   }

   public void setScoreFromPlayers(List<EntityPlayer> list) {
      this.setScorePoints(this.theScoreObjective.getCriteria().setScore(list));
   }

   public void incrementScore() {
      if (this.theScoreObjective.getCriteria().isReadOnly()) {
         throw new IllegalStateException("Cannot modify read-only score");
      } else {
         this.increseScore(1);
      }
   }

   public int getScorePoints() {
      return this.scorePoints;
   }

   public void decreaseScore(int n) {
      if (this.theScoreObjective.getCriteria().isReadOnly()) {
         throw new IllegalStateException("Cannot modify read-only score");
      } else {
         this.setScorePoints(this.getScorePoints() - n);
      }
   }

   public void setScorePoints(int n) {
      int n2 = this.scorePoints;
      this.scorePoints = n;
      if (n2 != n || this.forceUpdate) {
         this.forceUpdate = false;
         this.getScoreScoreboard().onScoreUpdated(this);
      }
   }
}
