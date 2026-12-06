package wtf.novoline.gui.dashboard;

public enum ConfigSortMode {
   MOST_RECENT("Most Recent"),
   AVERAGE_BAN_TIME("AVG Playtime"),
   SELF_ONLY("Self Only"),
   ALL("All");

   private final String text;

   public String getText() {
      return this.text;
   }

   private ConfigSortMode(String text) {
      this.text = text;
   }
}
