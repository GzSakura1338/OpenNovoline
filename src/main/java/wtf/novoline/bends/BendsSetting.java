package wtf.novoline.bends;

public abstract class BendsSetting {
   public static BendsSetting[] SETTINGS = new BendsSetting[]{
      new BendsBooleanSetting("swordTrail", "Sword Trail").withDefault(true), new BendsBooleanSetting("thirdSwordAttack", "Spin Attack").withDefault(true)
   };
   public String displayName;
   public String id;

   public boolean isEnabled() {
      return ((BendsBooleanSetting)this).value;
   }

   public static BendsSetting get(String string) {
      for (int i = 0; i < SETTINGS.length; i++) {
         if (SETTINGS[i].id.equalsIgnoreCase(string)) {
            return SETTINGS[i];
         }
      }

      return null;
   }

   public BendsSetting(String id, String displayName) {
      this.id = id;
      this.displayName = displayName;
   }

   public BendsSetting() {
      this.id = "NULL";
      this.displayName = "NULL";
   }
}
