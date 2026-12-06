package net.minecraft.scoreboard;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class ScoreHealthCriteria extends ScoreDummyCriteria {
   @Override
   public boolean isReadOnly() {
      return true;
   }

   public ScoreHealthCriteria(String string) {
      super(string);
   }

   @Override
   public IScoreObjectiveCriteria.EnumRenderType getRenderType() {
      return IScoreObjectiveCriteria.EnumRenderType.HEARTS;
   }

   @Override
   public int setScore(List<EntityPlayer> list) {
      float f = 0.0F;

      for (EntityPlayer entityPlayer : list) {
         f += entityPlayer.getHealth() + entityPlayer.getAbsorptionAmount();
      }

      if (!list.isEmpty()) {
         f /= list.size();
      }

      return MathHelper.ceiling_float_int(f);
   }
}
