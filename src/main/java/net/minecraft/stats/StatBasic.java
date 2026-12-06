package net.minecraft.stats;

import net.minecraft.util.IChatComponent;

public class StatBasic extends StatBase {
   public StatBasic(String statId, IChatComponent statName, IStatType hasText7) {
      super(statId, statName, hasText7);
   }

   public StatBasic(String statId, IChatComponent statName) {
      super(statId, statName);
   }

   @Override
   public StatBase registerStat() {
      super.registerStat();
      StatList.generalStats.add(this);
      return this;
   }
}
