package net.minecraft.client.stream;

import net.minecraft.stats.Achievement;

public class MetadataAchievement extends Metadata {
   public MetadataAchievement(Achievement achievement) {
      super("achievement");
      this.handleString("achievement_id", achievement.statId);
      this.handleString("achievement_name", achievement.getStatName().getUnformattedText());
      this.handleString("achievement_description", achievement.getDescription());
      this.setText2("Achievement '" + achievement.getStatName().getUnformattedText() + "' obtained!");
   }
}
