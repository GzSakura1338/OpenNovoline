package net.minecraft.scoreboard;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import net.minecraft.util.EnumChatFormatting;

public class ScorePlayerTeam extends Team {
   private final Set<String> membershipSet = Sets.<String>newHashSet();
   private boolean allowFriendlyFire;
   private boolean canSeeFriendlyInvisibles;
   private String colorSuffix;
   private final Scoreboard theScoreboard;
   private Team.EnumVisible deathMessageVisibility;
   private Team.EnumVisible nameTagVisibility;
   private EnumChatFormatting chatFormat;
   private String teamNameSPT;
   private String namePrefixSPT = "";
   private final String registeredName;

   @Override
   public boolean getSeeFriendlyInvisiblesEnabled() {
      return this.canSeeFriendlyInvisibles;
   }

   public void setNamePrefix(String string) {
      if (string == null) {
         throw new IllegalArgumentException("Prefix cannot be null");
      } else {
         this.namePrefixSPT = string;
         this.theScoreboard.sendTeamUpdate(this);
      }
   }

   public void setSeeFriendlyInvisiblesEnabled(boolean flag) {
      this.canSeeFriendlyInvisibles = flag;
      this.theScoreboard.sendTeamUpdate(this);
   }

   public void setNameTagVisibility(Team.EnumVisible enumVisible) {
      this.nameTagVisibility = enumVisible;
      this.theScoreboard.sendTeamUpdate(this);
   }

   public String getColorPrefix() {
      return this.namePrefixSPT;
   }

   @Override
   public Team.EnumVisible getNameTagVisibility() {
      return this.nameTagVisibility;
   }

   public void setFriendlyFlags(int n) {
      this.setAllowFriendlyFire((n & 1) > 0);
      this.setSeeFriendlyInvisiblesEnabled((n & 2) > 0);
   }

   public void setNameSuffix(String string) {
      this.colorSuffix = string;
      this.theScoreboard.sendTeamUpdate(this);
   }

   @Override
   public String getRegisteredName() {
      return this.registeredName;
   }

   @Override
   public Collection<String> getMembershipCollection() {
      return this.membershipSet;
   }

   public void setChatFormat(EnumChatFormatting enumChatFormatting) {
      this.chatFormat = enumChatFormatting;
   }

   public void setTeamName(String string) {
      if (string == null) {
         throw new IllegalArgumentException("Name cannot be null");
      } else {
         this.teamNameSPT = string;
         this.theScoreboard.sendTeamUpdate(this);
      }
   }

   public ScorePlayerTeam(Scoreboard theScoreboard, String string) {
      this.colorSuffix = "";
      this.allowFriendlyFire = true;
      this.canSeeFriendlyInvisibles = true;
      this.nameTagVisibility = Team.EnumVisible.ALWAYS;
      this.deathMessageVisibility = Team.EnumVisible.ALWAYS;
      this.chatFormat = EnumChatFormatting.RESET;
      this.theScoreboard = theScoreboard;
      this.registeredName = string;
      this.teamNameSPT = string;
   }

   public void setAllowFriendlyFire(boolean flag) {
      this.allowFriendlyFire = flag;
      this.theScoreboard.sendTeamUpdate(this);
   }

   public EnumChatFormatting getChatFormat() {
      return this.chatFormat;
   }

   @Override
   public boolean getAllowFriendlyFire() {
      return this.allowFriendlyFire;
   }

   public int getFriendlyFlags() {
      int n = 0;
      if (this.getAllowFriendlyFire()) {
         n |= 1;
      }

      if (this.getSeeFriendlyInvisiblesEnabled()) {
         n |= 2;
      }

      return n;
   }

   @Override
   public String formatString(String string) {
      return this.getColorPrefix() + string + this.getColorSuffix();
   }

   @Override
   public Team.EnumVisible getDeathMessageVisibility() {
      return this.deathMessageVisibility;
   }

   public String getColorSuffix() {
      return this.colorSuffix;
   }

   public String getTeamName() {
      return this.teamNameSPT;
   }

   public void setDeathMessageVisibility(Team.EnumVisible enumVisible) {
      this.deathMessageVisibility = enumVisible;
      this.theScoreboard.sendTeamUpdate(this);
   }

   public static String formatPlayerName(Team team, String string) {
      return team == null ? string : team.formatString(string);
   }
}
