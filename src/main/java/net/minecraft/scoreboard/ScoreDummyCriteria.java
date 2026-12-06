package net.minecraft.scoreboard;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;

public class ScoreDummyCriteria implements IScoreObjectiveCriteria {
   private final String dummyName;

   @Override
   public boolean isReadOnly() {
      return false;
   }

   @Override
   public String getName() {
      return this.dummyName;
   }

   @Override
   public IScoreObjectiveCriteria.EnumRenderType getRenderType() {
      return IScoreObjectiveCriteria.EnumRenderType.INTEGER;
   }

   @Override
   public int setScore(List<EntityPlayer> list) {
      return 0;
   }

   public ScoreDummyCriteria(String string) {
      this.dummyName = string;
      IScoreObjectiveCriteria.INSTANCES.put(string, this);
   }
}
