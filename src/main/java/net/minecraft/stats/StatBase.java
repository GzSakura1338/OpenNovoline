package net.minecraft.stats;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.event.HoverEvent;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IJsonSerializable;

public class StatBase {
   private static NumberFormat numberFormat = NumberFormat.getIntegerInstance(Locale.US);
   public static IStatType simpleStatType = new IStatType() {
      @Override
      public String format(int n) {
         return StatBase.createNumberFormat().format(n);
      }
   };
   private static DecimalFormat decimalFormat = new DecimalFormat("########0.00");
   public static IStatType timeStatType = new IStatType() {
      @Override
      public String format(int n) {
         double d = n / 20.0;
         double d2 = d / 60.0;
         double d3 = d2 / 60.0;
         double d4 = d3 / 24.0;
         double d5 = d4 / 365.0;
         return d5 > 0.5
            ? StatBase.createDecimalFormat().format(d5) + " y"
            : (
               d4 > 0.5
                  ? StatBase.createDecimalFormat().format(d4) + " d"
                  : (
                     d3 > 0.5
                        ? StatBase.createDecimalFormat().format(d3) + " h"
                        : (d2 > 0.5 ? StatBase.createDecimalFormat().format(d2) + " m" : d + " s")
                  )
            );
      }
   };
   public static IStatType distanceStatType = new IStatType() {
      @Override
      public String format(int n) {
         double d = n / 100.0;
         double d2 = d / 1000.0;
         return d2 > 0.5
            ? StatBase.createDecimalFormat().format(d2) + " km"
            : (d > 0.5 ? StatBase.createDecimalFormat().format(d) + " m" : n + " cm");
      }
   };
   public static IStatType damageStatType = new IStatType() {
      @Override
      public String format(int n) {
         return StatBase.createDecimalFormat().format(n * 0.1);
      }
   };
   private final IScoreObjectiveCriteria objectiveCriteria;
   private final IStatType type;
   private Class<? extends IJsonSerializable> serializableClass;
   private final IChatComponent statName;
   public final String statId;
   public boolean isIndependent;

   public StatBase initIndependentStat() {
      this.isIndependent = true;
      return this;
   }

   public IChatComponent getStatName() {
      IChatComponent iChatComponent = this.statName.createCopy();
      iChatComponent.getChatStyle().setColor(EnumChatFormatting.GRAY);
      iChatComponent.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ACHIEVEMENT, new ChatComponentText(this.statId)));
      return iChatComponent;
   }

   public boolean isAchievement() {
      return false;
   }

   public static NumberFormat createNumberFormat() {
      return numberFormat;
   }

   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         StatBase statBase = (StatBase)object;
         return this.statId.equals(statBase.statId);
      } else {
         return false;
      }
   }

   public String format(int n) {
      return this.type.format(n);
   }

   public Class<? extends IJsonSerializable> getSerializableClass() {
      return this.serializableClass;
   }

   public StatBase(String statId, IChatComponent statName) {
      this(statId, statName, simpleStatType);
   }

   public StatBase registerStat() {
      if (StatList.oneShotStats.containsKey(this.statId)) {
         throw new RuntimeException(
            "Duplicate stat id: \"" + ((StatBase)StatList.oneShotStats.get(this.statId)).statName + "\" and \"" + this.statName + "\" at id " + this.statId
         );
      } else {
         StatList.allStats.add(this);
         StatList.oneShotStats.put(this.statId, this);
         return this;
      }
   }

   public int hashCode() {
      return this.statId.hashCode();
   }

   public StatBase setSerializableClass(Class<? extends IJsonSerializable> clazz) {
      this.serializableClass = clazz;
      return this;
   }

   public static DecimalFormat createDecimalFormat() {
      return decimalFormat;
   }

   public IScoreObjectiveCriteria getCriteria() {
      return this.objectiveCriteria;
   }

   public StatBase(String statId, IChatComponent statName, IStatType hasText7) {
      this.statId = statId;
      this.statName = statName;
      this.type = hasText7;
      this.objectiveCriteria = new ObjectiveStat(this);
      IScoreObjectiveCriteria.INSTANCES.put(this.objectiveCriteria.getName(), this.objectiveCriteria);
   }

   public IChatComponent createChatComponent() {
      IChatComponent statName = this.getStatName();
      IChatComponent iChatComponent = new ChatComponentText("[").appendSibling(statName).appendText("]");
      iChatComponent.setChatStyle(statName.getChatStyle());
      return iChatComponent;
   }

   public String toString() {
      return "Stat{id="
         + this.statId
         + ", nameId="
         + this.statName
         + ", awardLocallyOnly="
         + this.isIndependent
         + ", formatter="
         + this.type
         + ", objectiveCriteria="
         + this.objectiveCriteria
         + '}';
   }
}
