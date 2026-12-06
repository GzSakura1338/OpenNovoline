package wtf.novoline.bends;

public class BendsBooleanSetting extends BendsSetting {
   public boolean defaultValue;
   public boolean value;

   public void setValue(boolean flag) {
      this.value = flag;
   }

   public BendsBooleanSetting withDefault(boolean flag) {
      this.value = flag;
      this.defaultValue = flag;
      return this;
   }

   public BendsBooleanSetting() {
   }

   public BendsBooleanSetting(String id, String displayName) {
      super(id, displayName);
   }
}
