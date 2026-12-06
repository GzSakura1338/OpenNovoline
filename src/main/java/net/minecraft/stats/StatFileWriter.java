package net.minecraft.stats;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IJsonSerializable;
import net.minecraft.util.TupleIntJsonSerializable;

public class StatFileWriter {
   public final Map<StatBase, TupleIntJsonSerializable> statsData = Maps.<StatBase, TupleIntJsonSerializable>newConcurrentMap();

   public <T extends IJsonSerializable> T getProgress(StatBase statBase) {
      TupleIntJsonSerializable tupleIntJsonSerializable = (TupleIntJsonSerializable)this.statsData.get(statBase);
      return tupleIntJsonSerializable != null ? tupleIntJsonSerializable.getJsonSerializableValue() : null;
   }

   public boolean hasAchievementUnlocked(Achievement achievement) {
      return this.readStat(achievement) > 0;
   }

   public void unlockAchievement(EntityPlayer entityPlayer, StatBase statBase, int n) {
      TupleIntJsonSerializable tupleIntJsonSerializable = (TupleIntJsonSerializable)this.statsData.get(statBase);
      if (tupleIntJsonSerializable == null) {
         tupleIntJsonSerializable = new TupleIntJsonSerializable();
         this.statsData.put(statBase, tupleIntJsonSerializable);
      }

      tupleIntJsonSerializable.setIntegerValue(n);
   }

   public int readStat(StatBase statBase) {
      TupleIntJsonSerializable tupleIntJsonSerializable = (TupleIntJsonSerializable)this.statsData.get(statBase);
      return tupleIntJsonSerializable == null ? 0 : tupleIntJsonSerializable.getIntegerValue();
   }

   public int getDistanceToUnlock(Achievement achievement) {
      if (this.hasAchievementUnlocked(achievement)) {
         return 0;
      } else {
         int n = 0;

         for (Achievement achievement2 = achievement.parentAchievement; achievement2 != null && !this.hasAchievementUnlocked(achievement2); n++) {
            achievement2 = achievement2.parentAchievement;
         }

         return n;
      }
   }

   public boolean canUnlockAchievement(Achievement achievement) {
      return achievement.parentAchievement == null || this.hasAchievementUnlocked(achievement.parentAchievement);
   }

   public <T extends IJsonSerializable> T setProgress(StatBase statBase, T t) {
      TupleIntJsonSerializable tupleIntJsonSerializable = (TupleIntJsonSerializable)this.statsData.get(statBase);
      if (tupleIntJsonSerializable == null) {
         tupleIntJsonSerializable = new TupleIntJsonSerializable();
         this.statsData.put(statBase, tupleIntJsonSerializable);
      }

      tupleIntJsonSerializable.setJsonSerializableValue(t);
      return (T)t;
   }

   public void increaseStat(EntityPlayer entityPlayer, StatBase statBase, int n) {
      if (!statBase.isAchievement() || this.canUnlockAchievement((Achievement)statBase)) {
         this.unlockAchievement(entityPlayer, statBase, this.readStat(statBase) + n);
      }
   }
}
