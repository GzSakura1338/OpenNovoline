package net.minecraft.scoreboard;

public class ScoreObjective {
   private final String name;
   private String displayName;
   private final IScoreObjectiveCriteria objectiveCriteria;
   private IScoreObjectiveCriteria.EnumRenderType renderType;
   private final Scoreboard theScoreboard;

   public void setDisplayName(String string) {
      this.displayName = string;
      this.theScoreboard.onObjectiveDisplayNameChanged(this);
   }

   public ScoreObjective(Scoreboard theScoreboard, String string, IScoreObjectiveCriteria iScoreObjectiveCriteria) {
      this.theScoreboard = theScoreboard;
      this.name = string;
      this.objectiveCriteria = iScoreObjectiveCriteria;
      this.displayName = string;
      this.renderType = iScoreObjectiveCriteria.getRenderType();
   }

   public Scoreboard getScoreboard() {
      return this.theScoreboard;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getName() {
      return this.name;
   }

   public void setRenderType(IScoreObjectiveCriteria.EnumRenderType enumRenderType) {
      this.renderType = enumRenderType;
      this.theScoreboard.onObjectiveDisplayNameChanged(this);
   }

   public IScoreObjectiveCriteria.EnumRenderType getRenderType() {
      return this.renderType;
   }

   public IScoreObjectiveCriteria getCriteria() {
      return this.objectiveCriteria;
   }
}
