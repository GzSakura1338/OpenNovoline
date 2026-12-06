package net.minecraft.scoreboard;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;

public abstract class Team {
   public abstract Team.EnumVisible getDeathMessageVisibility();

   public abstract boolean getSeeFriendlyInvisiblesEnabled();

   public abstract String getRegisteredName();

   public boolean isSameTeam(Team team) {
      return team != null && this == team;
   }

   public abstract boolean getAllowFriendlyFire();

   public abstract String formatString(String string);

   public abstract Collection<String> getMembershipCollection();

   public abstract Team.EnumVisible getNameTagVisibility();

   public static enum EnumVisible {
      ALWAYS("always", 0),
      NEVER("never", 1),
      HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
      HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

      private static Map<String, Team.EnumVisible> nameMapping = Maps.<String, Team.EnumVisible>newHashMap();
      public final int field_178827_f;
      public final String field_178830_e;

      static {
         for (Team.EnumVisible enumVisible : values()) {
            nameMapping.put(enumVisible.field_178830_e, enumVisible);
         }
      }

      public static String[] getNames() {
         return (String[])nameMapping.keySet().toArray(new String[0]);
      }

      private EnumVisible(String field_178830_e, int field_178827_f) {
         this.field_178830_e = field_178830_e;
         this.field_178827_f = field_178827_f;
      }

      public static Team.EnumVisible byInternalName(String string) {
         return (Team.EnumVisible)nameMapping.get(string);
      }
   }
}
