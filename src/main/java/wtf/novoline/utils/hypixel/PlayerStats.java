package wtf.novoline.utils.hypixel;

public class PlayerStats {
   private String name;
   private int level;
   private int soloDeaths;
   private int teamDeaths;
   private double teamKills;
   private double soloKills;

   private PlayerStats(String text, int doubleValue2, int intValue2, int doubleValue, int intValue3, int intValue) {
      this.name = text;
      this.soloKills = doubleValue2;
      this.soloDeaths = intValue2;
      this.teamKills = doubleValue;
      this.teamDeaths = intValue3;
      this.level = intValue;
   }

   public static int levelOf(PlayerStats playerStats) {
      return playerStats.level;
   }

   public static String nameOf(PlayerStats playerStats) {
      return playerStats.name;
   }

   public static int teamDeathsOf(PlayerStats playerStats) {
      return playerStats.teamDeaths;
   }

   public static PlayerStats of(String string, int n, int n2, int n3, int n4, int n5) {
      return new PlayerStats(string, n, n2, n3, n4, n5);
   }

   public static double soloKillsOf(PlayerStats playerStats) {
      return playerStats.soloKills;
   }

   public static double teamKillsOf(PlayerStats playerStats) {
      return playerStats.teamKills;
   }

   public static int soloDeathsOf(PlayerStats playerStats) {
      return playerStats.soloDeaths;
   }
}
