package net.minecraft.scoreboard;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;

public class GoalColor implements IScoreObjectiveCriteria {
   private final String goalName;

   @Override
   public String getName() {
      return this.goalName;
   }

   public GoalColor(String string, EnumChatFormatting enumChatFormatting) {
      this.goalName = string + enumChatFormatting.getFriendlyName();
      IScoreObjectiveCriteria.INSTANCES.put(this.goalName, this);
   }

   @Override
   public boolean isReadOnly() {
      return false;
   }

   @Override
   public int setScore(List<EntityPlayer> list) {
      return 0;
   }

   @Override
   public IScoreObjectiveCriteria.EnumRenderType getRenderType() {
      return IScoreObjectiveCriteria.EnumRenderType.INTEGER;
   }
}
